#!/usr/bin/env python3
"""Lets CI reuse artifacts/ from an earlier run: MSBuild compares timestamps, and a checkout touches every file.
  ci-mtime.py restore   give each tracked file whose content is unchanged since `save` its old mtime
  ci-mtime.py save      record content hash and mtime of every tracked file in artifacts/mtimes.json"""
import hashlib, json, os, subprocess, sys
M = "artifacts/mtimes.json"
files = [f for f in subprocess.check_output(["git", "ls-files", "-z"]).decode().split("\0") if os.path.isfile(f)]
def sha(f):
    with open(f, "rb") as h: return hashlib.sha256(h.read()).hexdigest()
if sys.argv[1] == "save":
    json.dump({f: [sha(f), os.stat(f).st_mtime_ns] for f in files}, open(M, "w"))
elif os.path.exists(M):
    old = json.load(open(M)); same = 0
    for f in files:
        if f in old and old[f][0] == sha(f):
            os.utime(f, ns=(old[f][1], old[f][1])); same += 1
    print(f"{same} of {len(files)} files unchanged since the cached build")
