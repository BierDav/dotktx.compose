#!/usr/bin/env bash
# As in Quay's tizen-app.yml, build a QEMU that restores the Thumb program counter correctly.
set -euo pipefail
cd "$(dirname "$0")/.."
host=artifacts/quay/client/app/tizen/artifacts/tizen-host
python3 -I "$host/eng/tizen-rootfs.py" 9.0 artifacts/sysroot gcc gcc-devel-static glibc glibc-devel libicu-devel libatomic linux-glibc-devel \
  libgcc libstdc++-devel libunwind-devel lttng-ust-devel userspace-rcu-devel zlib-devel libopenssl11 \
  libopenssl1.1-devel krb5-devel libcom_err-devel keyutils-devel tizen-release
mkdir artifacts/qemu-src
curl -sSfL https://download.qemu.org/qemu-10.2.1.tar.xz | tar -xJ -C artifacts/qemu-src --strip-components=1
cd artifacts/qemu-src
python3 -I - <<'PY'
p = "linux-user/arm/signal.c"
s = open(p).read()
a = "    cpsr_write(env, cpsr, CPSR_USER | CPSR_EXEC, CPSRWriteByInstr);\n\n    err |= !valid_user_regs(env);"
assert s.count(a) == 1
s = s.replace(a, a.replace("\n\n", "\n    env->regs[15] &= env->thumb ? ~1u : ~3u;\n\n"))
open(p, "w").write(s)
PY
./configure --target-list=arm-linux-user --static --disable-system --disable-tools --disable-docs >/dev/null
ninja -C build qemu-arm
cp build/qemu-arm ..
