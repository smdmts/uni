# Snappy decoder and evidence-path verification

The decoder under review is `aefe4678`. The archive move is `9f027407` → `888c7483`.

| Question | Check |
|---|---|
| Do the tag masks, offsets and patched bytes have their intended values? | [Bit-vector and arithmetic proofs](SnappyWord.lean) for both literal lengths, both offset widths, all eight output bytes and all 64-bit word values. |
| Can a batch read a later lane's unwritten bytes? | `snapshot_sound` proves equivalence to forward, byte-at-a-time copying whenever all eight-byte history reads fit before the first store. It applies to any number of lanes satisfying the guard. `lane_arithmetic` checks signed 32-bit intermediate bounds. |
| Can the handoff lose a tag? | `split_exact` and `resume_exact` preserve the entire event sequence and its fold. The eighth ordinary tag remains for the general loop. `no_period_bound` proves that seven misses followed by one hit may repeat indefinitely on the word path. |
| Does the implementation agree with a separate decoder? | [Oracle.lean](Oracle.lean) parses the raw preamble and each tag, implements overlapping copies one byte at a time, and predicts the sampler choice and handoff cursor from the token list. [Replay.java](Replay.java) compares this oracle with four pinned JVM builds, includes padded and shared input slices, and checks guards. It also directly invokes the candidate's word decoder on every accepted case, including pages its sampler would bypass. |
| Did the folder move preserve the measurements? | [EvidencePath.lean](EvidencePath.lean) proves lookup preservation under a change of directory and an explicit per-file edit. [path_check.py](path_check.py) checks its preconditions on the actual Git trees, every file name, mode and blob, the one literal README edit, and the relative link's target blob. |

The proofs use Lean 4.36.0. [Check.lean](Check.lean) rejects a new axiom and dependencies outside `propext`, `Classical.choice` and `Quot.sound` in either proof module. The proofs apply to models of the optimized operations. Agreement with the JVM parser, Scala compilation, C2 and the generated machine code is tested empirically. The model assumes a valid input slice, sufficient output capacity and the history guards for a word copy.

## Reproduction

Use JDK 25.0.1 and the toolchain in `spec/lean/lean-toolchain`. The benchmark [workflow](../../../.github/workflows/snappy-verification.yml) builds main, the two previous variants and the candidate in separate checkouts. With those four JARs, the benchmark driver, core JAR and Scala library in a build directory, run from the repository root:

```sh
python3 examples/snappy-x86-bench/verification/run.py /path/to/build /path/to/work
```

The run writes the corpus, oracle answers, individual JVM logs and differential CSV to the work directory. Two fixed seeds generate 24,596 records, including repeated size preambles, changes around the 192-byte sampler threshold, copy distances that overlap, and valid pages whose tag pattern changes. The existing larger differential and boundary suites run separately.

[mutations.py](mutations.py) optionally recompiles one alteration of the pinned Scala source at a time in a temporary directory. With the Scala 3.9.0 compiler and its dependencies in `SCALA_COMPILER_CP`, use:

```sh
python3 examples/snappy-x86-bench/verification/mutations.py \
  --repo /path/to/uni --build /path/to/build --work /path/to/mutants \
  --drivers /path/to/work/classes --cases /path/to/work/cases.txt \
  --answers /path/to/work/answers.txt --compiler "$SCALA_COMPILER_CP"
```

The Apple M1 Max [verification log](m1-verification.txt) includes the seeded replay, the separate differential suite, boundary checks and the seven detected mutants. The known failed-buffer and invalid-API exception differences are observable. The directory move preserves the 14 other blobs exactly. The README changes the relative path to the same `Compare.java` blob.
