#!/usr/bin/env python3
"""Writes a Kotlin file with a list of every @Test function, also inherited ones: gen-runner.py <out.kt> <function name>
<source dir or file>... From BierDav/Metrolist's port."""
import re, sys
from pathlib import Path

def strip(source):
    """Comments and string contents blanked, so that braces can be counted."""
    out, i, n = [], 0, len(source)
    while i < n:
        if source.startswith("//", i):
            j = source.find("\n", i); j = n if j < 0 else j
            out.append(" " * (j - i)); i = j
        elif source.startswith("/*", i):
            depth, j = 1, i + 2
            while depth and j < n:
                if source.startswith("/*", j): depth += 1; j += 2
                elif source.startswith("*/", j): depth -= 1; j += 2
                else: j += 1
            out.append(re.sub(r"[^\n]", " ", source[i:j])); i = j
        elif source.startswith('"""', i):
            j = source.find('"""', i + 3)
            while source.startswith('"""', j + 1): j += 1
            j += 3
            out.append(re.sub(r"[^\n]", " ", source[i:j])); i = j
        elif source[i] == '"':
            j, depth = i + 1, 0
            while j < n:
                if source[j] == "\\": j += 2; continue
                if source.startswith("${", j): depth += 1; j += 2; continue
                if depth and source[j] == "}": depth -= 1; j += 1; continue
                if not depth and source[j] == '"': break
                j += 1
            out.append(" " * (j + 1 - i)); i = j + 1
        elif source[i] == "'":
            j = i + (3 if source[i + 1] != "\\" else source.index("'", i + 3) - i + 1)
            out.append(" " * (j - i)); i = j
        elif source[i] == "`":
            j = source.index("`", i + 1) + 1
            out.append(source[i:j].replace("{", "(").replace("}", ")")); i = j
        else:
            out.append(source[i]); i += 1
    return "".join(out)

TOKEN = re.compile(r"[{}]|\bclass\s+(\w+)|@(Test|BeforeTest|AfterTest|Ignore)\b|\b(?:suspend\s+)?fun\s+(?:<[^>]*>\s*)?(`[^`]+`|\w+)\s*\(")
HEAD = re.compile(r"\s*(?:<[^>]*>)?\s*(?:(?:private\s+|internal\s+)?constructor\s*)?(?:\((?:[^()]|\([^()]*\))*\))?\s*:\s*([\w.]+)")
out, function, cases, skipped = Path(sys.argv[1]), sys.argv[2], [], []
every = {}
files = sorted(f for a in sys.argv[3:] for f in ([Path(a)] if Path(a).is_file() else Path(a).rglob("*.kt")))
for file in files:
    source = file.read_text(); code = strip(source)
    package = re.search(r"^package\s+([\w.]+)", code, re.M); package = package.group(1) if package else ""
    depth, pending, marks, current, classes = 0, None, set(), [], {}
    ignored_class = False
    for m in TOKEN.finditer(code):
        t = m.group(0)
        if t == "{":
            depth += 1
            if pending: current.append((pending, depth)); pending = None
        elif t == "}":
            if current and current[-1][1] == depth: current.pop()
            depth -= 1
        elif m.group(1):
            pending = m.group(1); ignored_class = "Ignore" in marks; marks = set()
            classes.setdefault(pending, {"path": ".".join([c[0] for c in current] + [pending]), "Test": [], "BeforeTest": [], "AfterTest": [], "ignored": ignored_class,
                "super": (h.group(1).split(".")[-1] if (h := HEAD.match(code, m.end())) else None),
                "abstract": re.search(r"\b(abstract|sealed|annotation|enum)\b[^\n;{}]*$", code[:m.start()]) is not None})
        elif m.group(2): marks.add(m.group(2))
        elif m.group(3):
            if current and depth == current[-1][1] and marks:
                info = classes[current[-1][0]]
                if "Ignore" in marks or info["ignored"]: skipped.append(f"{current[-1][0]}.{m.group(3)}")
                else:
                    for k in ("Test", "BeforeTest", "AfterTest"):
                        if k in marks: info[k].append(m.group(3))
            pending = None; marks = set()
    for name, info in classes.items(): every[name] = (package, info)
def chain(name, key):
    """What a class and those it extends have, base first, each function once."""
    found, names = [], []
    while name in every: names.append(name); name = every[name][1]["super"]
    for n in reversed(names): found += [f for f in every[n][1][key] if f not in found]
    return found
for name, (package, info) in every.items():
    if info["abstract"]: continue
    q = f"{package}.{info['path']}" if package else info["path"]
    for test in chain(name, "Test"):
        before = "".join(f"t.{b}(); " for b in chain(name, "BeforeTest"))
        call, after = f"t.{test}()", chain(name, "AfterTest")
        if after: call = "try { " + call + " } finally { " + "; ".join(f"t.{a}()" for a in reversed(after)) + " }"
        label = (name + "." + test.strip("`")).replace("\\", "\\\\").replace('"', '\\"').replace("$", "\\$")
        cases.append(f'    list.add(Case("{label}") {{ val t = {q}(); {before}{call} }})')
chunks = [cases[i:i + 200] for i in range(0, len(cases), 200)]
text = "// Generated by tests/support/runner/gen-runner.py.\npackage suite\n\n"
for i, chunk in enumerate(chunks): text += f"private fun {function}{i}(list: MutableList<Case>) {{\n" + "\n".join(chunk) + "\n}\n\n"
text += f"fun {function}(): List<Case> {{\n    val list = ArrayList<Case>()\n" + "".join(f"    {function}{i}(list)\n" for i in range(len(chunks))) + "    return list\n}\n"
out.parent.mkdir(parents=True, exist_ok=True)
if not out.exists() or out.read_text() != text: out.write_text(text)
print(f"{len(cases)} tests from {len(files)} files" + (f", ignored: {', '.join(skipped)}" if skipped else ""))
