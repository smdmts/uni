# Performance

This page owns how to measure a performance change and the JVM, Native, and Scala.js costs that profiles hide. The codec direction (pure Scala first, a native library only as an opt-in) is in [the minimal-dependencies ADR](../adr/2026-12-01-minimal-dependencies.md).

## Measuring

- Compare in one process: add a variant case that runs the old path next to the new one (as `examples/parquet-bench` does), rather than timing builds of two revisions, which drift with machine load by more than a 10% change.
- Warm the JIT for about 60 rounds; 20 rounds give misleading differences of ±10%. Check the machine's load (`uptime`) before timing, and report minimums of interleaved runs.
- C2 inlines a method below 325 bytecodes in some JVMs and not others, so one JVM can show a 1.8x difference with a normal-looking median. Repeat a final benchmark in 6 or more JVMs, confirm with `-XX:CompileCommand=dontinline`, and include synthetic inputs as well as TPC data.
- Benchmark Rx and other concurrent code with several threads on unrelated objects, each built on its own thread: a single-threaded run hides contention, and objects allocated together share cache lines.
- On macOS, `asprof` has no hardware counters (`event=cycles` fails) and its CPU samples skid. Instruments has them: `xcrun xctrace record --template 'CPU Counters' --launch -- <command>`, then `xcrun xctrace export --input <trace> --xpath '//table[@schema="CounterMetricByThread"]'`. Each row gives a thread's issue slots as useful, processing-bound, delivery-bound, and discarded, in that order and in hundredths of a percent. More useful slots at the same time means more instructions ran; that tells an instruction-count limit from a stall.
- Measure hot loops also by removing pieces in the same JVM (the output moves, the stores, the memory dependence), with counters of what the loop does, before trusting a profile.

## Profiling

- Profile a parquet-bench main under sbt by adding the agent to the setting `exampleParquetBench.jvm/run/javaOptions` (not the `exampleParquetBenchJVM` alias), with `event=cpu,...,collapsed`.
- Without hsdis, `-XX:CompileCommand=print,<class>.<method>` still prints C2 code as hex words; assemble them as `.inst` lines with clang and read them with `llvm-objdump -d`.
- On Scala.js, profile with `node --cpu-prof`; self time in an anonymous method on a typed-array prototype (such as `$ac_B`) belongs to its callers.

## Costs profiles hide

- A generic `A => Int` parameter boxes its result on every call (`Function1` is not specialized for `AnyRef` arguments); use a SAM trait.
- `LittleEndian.view` (behind `Bytes.intsLE` and the like) wraps a `ByteBuffer` on every call. Call the bulk decoders once per page, never per short run, and measure allocation (JFR `jdk.ObjectAllocationSample`) as well as time.
- C2 limits serial decoders whose next step depends on the current one: the pure Snappy decoder reaches about 0.6 of snappy-java's speed on TPC-H pages and half on pages of long literals, which is why `Snappy` uses snappy-java when it is on the classpath. Interleaving independent streams pays in Huffman decoding (ZSTD), not in Snappy; profile before assuming the limit applies.
- A call anywhere in a hot loop, even on a rare path, makes C2 store the loop's values to the stack and rebuild `static final` array addresses on every iteration, since a Java call keeps no register. Inner loops on a rare path raise register pressure to the same effect. Keep rare paths in the loop and straight-line, and after every change count the loop's instructions and stack accesses in the disassembly: a variant with fewer source operations measured no faster because C2 spilled.
- In such a loop, a counted inner loop (first compute how many steps fit in the margins) drops the per-step limit checks, and C2 moves its safepoint poll out. Writing each step's output one step later, from values already in registers, also paid in `SnappyLoop`, though the core reorders on its own. Shorten the step-to-step chain even when it is not the limit: one more cycle on it cost 5%.
- The Vector API's 16-byte moves measured up to 11% slower in `SnappyLoop`: one 16-byte load needs a copy offset of 16 or more, and the copies with offsets of 8-15 that then leave the body cost that much; a shuffle that expands short offsets (`selectFrom`, one `tbl`) instead brought back stack spills and the safepoint poll.
- One Snappy page splits across threads only at the tags that start at a multiple of 64 KiB of output, and only if no copy reaches before its piece: the reference compressor (which wrote the DuckDB pages measured) compresses each 64 KiB on its own, while uni's `SnappyCompressor` doesn't. A thread that scans tag lengths alone runs at about the speed of decoding, so it can't feed the decoding threads; scanning from several points at once works, since a parse begun inside a tag meets the true parse within a few tags.
- For whole-row-group Parquet reads, the value buffers are reserved once per chunk, so their allocation is the cost of the output vectors; reducing it needs caller-owned output arrays.
- TPC-H and TPC-DS data is written in key order, so page-level min/max prunes nothing in them; simulate pruning with SQL before building page skipping.
