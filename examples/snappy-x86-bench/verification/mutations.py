"""Compile one deliberate change at a time into a private copy of the candidate JAR."""
import argparse
import os
from pathlib import Path
import subprocess
from zipfile import ZipFile


CHANGES = {
    "handoff-one-tag-early": ("MaxConsecutiveMisses = 8", "MaxConsecutiveMisses = 7"),
    "forget-hit-reset": ("consecutiveMisses = 0\n          batch", "batch"),
    "use-only-one-literal-byte": ("(1L << (8 * literalBytes)) - 1", "0xffL"),
    "accept-cross-lane-history": ("val last   = op - 8", "val last   = op"),
    "advance-four-pairs-by-three": ("ip += 4 * stride", "ip += 3 * stride"),
    "misread-copy2-distance": ("(copyTag >>> 8) & 0xffff", "(copyTag >>> 8) & 0xff"),
    "weaken-sampler": ("longest >= 24", "longest >= 23"),
}


def run(args):
    src_path = "uni/.jvm/src/main/scala/wvlet/uni/io/codec/SnappyWordLoop.scala"
    src = subprocess.check_output(["git", "-C", args.repo, "show", "aefe4678:" + src_path], text=True)
    real = args.build
    for name, (old, new) in CHANGES.items():
        assert src.count(old) == 1, name
        wd = args.work / name
        wd.mkdir(parents=True, exist_ok=True)
        classes = wd / "classes"
        classes.mkdir(exist_ok=True)
        mutant = wd / "SnappyWordLoop.scala"
        mutant.write_text(src.replace(old, new))
        cp = os.pathsep.join(str(real / n) for n in ["pr3.jar", "core.jar", "scala.jar"])
        subprocess.run(["java", "-cp", args.compiler, "dotty.tools.dotc.Main", "-classpath", cp,
                        "-d", classes, mutant], check=True)
        changed = classes / "wvlet/uni/io/codec/SnappyWordLoop$.class"
        member = str(changed.relative_to(classes))
        with ZipFile(real / "pr3.jar") as original, ZipFile(wd / "pr3.jar", "w") as modified:
            assert original.read(member) != changed.read_bytes()
            for entry in original.infolist():
                modified.writestr(entry, changed.read_bytes() if entry.filename == member else original.read(entry))
        for label in ["main", "pr1", "pr2", "pr3"]:
            link = wd / label
            if not link.exists():
                link.symlink_to(wd / "pr3.jar" if label == "pr3" else real / (label + ".jar"))
        classpath = os.pathsep.join(map(str, [args.drivers, real / "driver", wd / "pr3.jar",
                                             real / "core.jar", real / "scala.jar"]))
        r = subprocess.run(["java", "-Xmx1g", "-XX:-TieredCompilation", "-Xbatch",
                            "-Dbase.jar="+str(wd / "pr3.jar"), "-cp", classpath, "Replay",
                            args.cases, args.answers], cwd=wd, text=True, capture_output=True)
        log = r.stdout + r.stderr
        (wd / "replay.log").write_text(log)
        failures = [s.partition("AssertionError: ")[2] for s in log.splitlines() if "AssertionError: row " in s]
        if r.returncode == 0 or not failures:
            raise RuntimeError(f"{name}: no property failure: {log[-700:]}")
        print(name, failures[0], flush=True)


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    for key in ["repo", "work", "build", "drivers", "cases", "answers"]:
        parser.add_argument("--"+key, required=True, type=lambda s: Path(s).resolve())
    parser.add_argument("--compiler", required=True, help="Scala 3.9.0 compiler classpath")
    run(parser.parse_args())
