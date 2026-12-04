"""Compare the two actual archive trees; exercise lookups in randomized orders."""
from pathlib import PurePosixPath
import posixpath
import random
import subprocess

BEFORE = "9f027407c422a896e5e7f0fc8178a664411995b9"
AFTER = "888c7483d33bdaa5dc367af1f56e5ff2576a59c3"
ROOT = "examples/snappy-x86-bench/results"
OLD = ROOT + "/pr3"
EDIT = (b"`../../Compare.java`", b"[Compare.java](../Compare.java)")


def git(*args):
    return subprocess.check_output(["git", *args])


def tree(rev, path):
    entries = {}
    for line in git("ls-tree", "-rz", rev + ":" + path).split(b"\0"):
        if line:
            meta, name = line.split(b"\t", 1)
            mode, kind, blob = meta.split()
            assert kind == b"blob"
            entries[name.decode()] = (mode, blob, git("cat-file", "blob", blob))
    return entries


def check():
    assert git("ls-tree", "--name-only", BEFORE + ":" + ROOT).splitlines() == [b"pr3"]
    changed = git("diff", "--no-renames", "--name-only", "-z", BEFORE, AFTER).split(b"\0")
    assert all(s.startswith((ROOT + "/").encode()) for s in changed if s)
    before, after = tree(BEFORE, OLD), tree(AFTER, ROOT)
    assert len(before) == 15 and before.keys() == after.keys()
    for name, source in before.items():
        dest = after[name]
        if name == "README.md":
            assert source[0] == dest[0] and source[2].count(EDIT[0]) == 1
            assert source[2].replace(*EDIT) == dest[2]
        else:
            assert source == dest
    paths = [posixpath.normpath(f"{parent}/{ref}") for parent, ref in
             [(OLD, "../../Compare.java"), (ROOT, "../Compare.java")]]
    assert paths[0] == paths[1]
    assert git("rev-parse", BEFORE+":"+paths[0]) == git("rev-parse", AFTER+":"+paths[1])
    assert b"pr3" not in git("ls-tree", "--name-only", AFTER+":"+ROOT).splitlines()
    # Present, missing and nested relative names; compare random byte ranges on present entries.
    r = random.Random(20261205)
    names = list(before) + ["", "missing.txt", "pr3", "pr3/README.md", "unknown/測定.csv"]
    matches = 0
    for i in range(10000):
        name = r.choice(names)
        a, b = before.get(name), after.get(name)
        assert (a is None) == (b is None)
        if a is None:
            continue
        source = a[2].replace(*EDIT) if name == "README.md" else a[2]
        lo = r.randrange(len(source)+1)
        hi = r.randrange(lo, len(source)+1)
        assert source[lo:hi] == b[2][lo:hi]
        matches += 1
    print(f"15 file names and modes matched, 14 identical blobs, 1 exact README substitution; "
          f"Compare.java blob matched; 10000 path probes ({matches} present)")


if __name__ == "__main__":
    check()
