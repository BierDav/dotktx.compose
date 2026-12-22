// Loads every type of every module in artifacts/bin and JIT-compiles every non-generic method, without running any of
// it. The runtime rejects a type or method DotKt emitted wrongly (TypeLoadException, MissingMethodException,
// InvalidProgramException); NativeAOT gives no warning for such a type and aborts when it is used.
//   dotnet run scripts/load-types.cs -- <artifacts/bin> [<Module>...]        exit 1 if a type doesn't load
// Methods that don't compile are listed and counted, but don't fail the check.
#:property PublishAot=false
#:property Nullable=enable
using System.Reflection;
using System.Runtime.CompilerServices;
using System.Runtime.Loader;

var bin = Path.GetFullPath(args[0]);
var only = args.Skip(1).ToHashSet();
var packages = Environment.GetEnvironmentVariable("NUGET_PACKAGES")
    ?? Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.UserProfile), ".nuget", "packages");

// A module's own output directory holds only its own assembly, so resolve references by name.
var modules = new SortedDictionary<string, string>(StringComparer.Ordinal);
foreach (var dir in Directory.GetDirectories(bin))
{
    var output = Path.Combine(dir, "Release", "net10.0");
    var name = Path.GetFileName(dir);
    if (!Directory.Exists(output) || !Directory.Exists(Path.Combine(bin, "..", "..", "src", name))) continue;
    foreach (var dll in Directory.GetFiles(output, "DotKtX.*.dll"))
        if (File.GetLastWriteTimeUtc(dll) is var t && (!modules.TryGetValue(Path.GetFileNameWithoutExtension(dll), out var old) || File.GetLastWriteTimeUtc(old) < t))
            modules[Path.GetFileNameWithoutExtension(dll)] = dll;
}
var libs = Directory.GetDirectories(packages, "dotkt*")
    .SelectMany(p => Directory.GetDirectories(p).OrderBy(File.GetLastWriteTimeUtc))
    .Select(v => Path.Combine(v, "lib", "net10.0")).Where(Directory.Exists)
    .SelectMany(d => Directory.GetFiles(d, "*.dll"))
    .GroupBy(Path.GetFileNameWithoutExtension).ToDictionary(g => g.Key!, g => g.Last());

var context = new AssemblyLoadContext("modules");
context.Resolving += (c, n) =>
    modules.TryGetValue(n.Name!, out var p) || libs.TryGetValue(n.Name!, out p) ? c.LoadFromAssemblyPath(p) : null;

int badTypes = 0, badMethods = 0;
Console.WriteLine("| Assembly | Types | Don't load | Methods | Don't compile |\n|---|--:|--:|--:|--:|");
var details = new List<string>();
foreach (var (name, path) in modules)
{
    if (only.Count > 0 && !only.Contains(Path.GetFileName(Path.GetFullPath(Path.Combine(path, "..", "..", ".."))))) continue;
    Type?[] types; Exception?[] errors = [];
    var assembly = context.LoadFromAssemblyPath(path);
    try { types = assembly.GetTypes(); }
    catch (ReflectionTypeLoadException e) { types = e.Types; errors = e.LoaderExceptions; }
    int tn = types.Count(t => t == null), mn = 0, me = 0;
    foreach (var m in errors.Select(e => e!.Message).Distinct().Order()) details.Add($"TYPE   {name}: {m}");
    foreach (var type in types.OfType<Type>().Where(t => !t.ContainsGenericParameters))
        foreach (var method in type.GetMembers(BindingFlags.DeclaredOnly | BindingFlags.Public | BindingFlags.NonPublic | BindingFlags.Instance | BindingFlags.Static).OfType<MethodBase>())
        {
            if (method.IsAbstract || method.ContainsGenericParameters || method.Attributes.HasFlag(MethodAttributes.PinvokeImpl)) continue;
            mn++;
            try { RuntimeHelpers.PrepareMethod(method.MethodHandle); }
            catch (Exception e) { me++; details.Add($"METHOD {name}: {type.FullName}.{method.Name}: {e.GetType().Name}: {e.Message.ReplaceLineEndings(" ")}"); }
        }
    badTypes += tn; badMethods += me;
    Console.WriteLine($"| {name} | {types.Length} | {tn} | {mn} | {me} |");
}
Console.WriteLine();
foreach (var d in details) Console.WriteLine(d);
Console.WriteLine($"{badTypes} types don't load, {badMethods} methods don't compile");
return badTypes == 0 && modules.Count > 0 ? 0 : 1;
