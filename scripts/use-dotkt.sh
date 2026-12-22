#!/usr/bin/env bash
# use-dotkt.sh <build>   switches to build <build> of the patched DotKt SDK, for now, until DotKt releases the fixes:
#                        https://github.com/BierDav/dotkt/releases/tag/ci-clr-patched-sdk (guide: eng/patched/README.md
#                        there). Commit the result. A new base version of DotKt also changes the numbers below.
# use-dotkt.sh           downloads the packages of the build that global.json names to patched-feed/. Needed before a
#                        restore, CI does it. Needs gh.
set -euo pipefail
cd "$(dirname "$0")/.."
current() { sed -n 's/.*"DotKt\.Sdk": *"[^"]*-bierdav\.\([0-9]*\)".*/\1/p' global.json; }
if [ $# -gt 0 ]; then
  [[ "$1" =~ ^[0-9]+$ ]] || { echo "not a build number: $1" >&2; exit 2; }
  python3 - "$1" <<'P'
import re, sys
n = sys.argv[1]
def edit(path, *subs):
    text = open(path).read()
    for pattern, new, count in subs:
        text, found = re.subn(pattern, new, text)
        if found != count: sys.exit(f"{path}: {pattern} found {found} times, expected {count}")
    open(path, "w").write(text)
edit("global.json", (r'("DotKt\.Sdk(?:\.Mpp)?": )"[^"]+"', rf'\g<1>"0.9.42-bierdav.{n}"', 2))
edit("Directory.Build.props", *((rf'(<DotKtX{name}Version>)[^<]*', rf'\g<1>[{version}-bierdav.{n}]', 1)
     for name, version in (("AtomicFU", "0.9.22"), ("Coroutines", "0.9.20"), ("Serialization", "0.1.1"))))
P
fi
build="$(current)"
[ -n "$build" ] || { echo "global.json does not name a patched build" >&2; exit 2; }
mkdir -p patched-feed; rm -f patched-feed/*.nupkg
gh release download ci-clr-patched-sdk -R BierDav/dotkt -D patched-feed -p "*-bierdav.$build.nupkg"
ls patched-feed
