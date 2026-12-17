## arm32-qemu-net10
```
armv7l
Microsoft.NETCore.App 10.0.16 [/usr/share/dotnet/shared/Microsoft.NETCore.App]
SMOKE cold rc=0 wallMs=3734
SMOKE warm rc=0 wallMs=3675
SMOKE PASS
BENCH mode=default rc=139 wallMs=5035
BENCH runtime=.NET 10.0.16 arch=Arm cpus=4
BENCH os=Ubuntu 24.04.5 LTS
qemu: uncaught target signal 11 (Segmentation fault) - core dumped
BENCH mode=tc0 rc=139 wallMs=4935
BENCH runtime=.NET 10.0.16 arch=Arm cpus=4
BENCH os=Ubuntu 24.04.5 LTS
qemu: uncaught target signal 11 (Segmentation fault) - core dumped
```
