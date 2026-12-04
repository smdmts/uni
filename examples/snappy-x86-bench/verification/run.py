"""Use the project-pinned Lean and a build of the four benchmark JARs."""
import argparse
import csv
import os
from pathlib import Path
import subprocess
import sys

HERE = Path(__file__).resolve().parent
PREVIOUS = HERE.parent / "results"
ROOT = HERE.parents[2]


def run(*cmd, **kwargs):
    return subprocess.run(cmd, check=True, **kwargs)


def verify(build, work):
    work.mkdir(parents=True, exist_ok=True)
    classes = work / "classes"
    classes.mkdir(exist_ok=True)
    for name in ["main", "pr1", "pr2", "pr3"]:
        jar = build / (name + ".jar")
        link = work / name
        if not link.exists():
            link.symlink_to(jar)
        assert link.resolve() == jar.resolve() and jar.is_file()
    expected = (ROOT / "spec/lean/lean-toolchain").read_text().strip().split(":v")[-1]
    assert f"version {expected}," in run("lean", "--version", capture_output=True, text=True).stdout
    for model in ["SnappyWord", "EvidencePath"]:
        run("lean", "-DwarningAsError=true", "-o", work / (model + ".olean"), model + ".lean", cwd=HERE)
    run("lean", "-DwarningAsError=true", "Check.lean", cwd=HERE, env={**os.environ, "LEAN_PATH": str(work)})
    run("lean", "-DwarningAsError=true", "-c", work / "Oracle.c", "Oracle.lean", cwd=HERE)
    run("leanc", "-O2", "-o", work / "oracle", work / "Oracle.c")
    cases, answers = work / "cases.txt", work / "answers.txt"
    with cases.open("wb") as out:
        for seed in [20261205, 481902]:
            run(sys.executable, HERE / "cases.py", "--seed", str(seed), stdout=out)
    with cases.open("rb") as source, answers.open("wb") as out:
        run(work / "oracle", stdin=source, stdout=out)
    cp = os.pathsep.join(map(str, [classes, build / "driver", build / "pr3.jar",
                                  build / "core.jar", build / "scala.jar"]))
    java = ["java", "-Xmx1g", "-XX:-TieredCompilation", "-Xbatch", "-Dbase.jar="+str(build / "pr3.jar"), "-cp", cp]
    run("javac", "-cp", cp, "-d", classes, HERE / "Replay.java",
        *[PREVIOUS / (n + ".java") for n in ["Props", "WordCheck", "WordOutputCheck", "Differential"]])
    suites = [["Replay", cases, answers], ["Props", "main", "pr1", "pr2", "pr3"],
              ["WordCheck", "main", "pr1", "pr2", "pr3"], ["WordOutputCheck", "pr1", "pr3"],
              ["Differential", "pr1", "pr3"], ["Rare"]]
    for cmd in suites:
        log = work / (cmd[0] + ".log")
        with log.open("w") as out:
            run(*java, *cmd, cwd=work, stdout=out, stderr=subprocess.STDOUT)
        print(log.read_text(), end="", flush=True)
    with (work / "properties.csv").open() as f:
        for row in csv.DictReader(f):
            assert all(int(row[key]) == 0 for key in ["status_diff", "exception_diff", "success_buffer_diff",
                                                      "guard_violation", "oracle_violation", "pre_error_prefix_violation"]), row
    run(sys.executable, HERE / "path_check.py", cwd=ROOT)


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("build", type=Path, help="directory produced by ../build.py")
    parser.add_argument("work", type=Path, help="separate directory for verification artifacts")
    args = parser.parse_args()
    verify(args.build.resolve(), args.work.resolve())
