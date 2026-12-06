# Performance

This page owns how to measure a performance change and the JVM, Native, and Scala.js costs that profiles hide. The codec direction (pure Scala first, a native library only as an opt-in) is in [the minimal-dependencies ADR](../adr/2026-12-01-minimal-dependencies.md).

## Measuring

- Compare in one process: add a variant case that runs the old path next to the new one (as `examples/parquet-bench` does), rather than timing builds of two revisions, which drift with machine load by more than a 10% change.
- Warm the JIT for about 60 rounds; 20 rounds give misleading differences of ±10%. Check the machine's load (`uptime`) before timing, alternate the variants' order, and report the median of the ratios paired within each JVM with their range.
- C2 inlines a hot method of up to 325 bytecodes (`FreqInlineSize`) in some JVMs and not others, so one JVM can show a 1.8x difference with a normal-looking median. Repeat a final benchmark in 6 or more JVMs, confirm with `-XX:CompileCommand=dontinline`, and include synthetic inputs as well as TPC data.
- Benchmark Rx and other concurrent code with several threads on unrelated objects, each built on its own thread: a single-threaded run hides contention, and objects allocated together share cache lines.
- On macOS, record hardware counters with `xcrun xctrace record --template 'CPU Counters' --launch -- <command>`. Export per-thread metrics with `xcrun xctrace export --input <trace> --xpath '//table[@schema="CounterMetricByThread"]'`.
- Check a suspected bottleneck by timing the loop with and without that operation in the same JVM.

## Profiling

- Profile a parquet-bench main under sbt by adding the agent to the setting `exampleParquetBench.jvm/run/javaOptions` (not the `exampleParquetBenchJVM` alias), with `event=cpu,...,collapsed`.
- Without hsdis, `-XX:CompileCommand=print,<class>.<method>` still prints C2 code as hex words; assemble them as `.inst` lines with clang and read them with `llvm-objdump -d`.
- On Scala.js, profile with `node --cpu-prof`; self time in an anonymous method on a typed-array prototype (such as `$ac_B`) belongs to its callers.

## Costs profiles hide

- A generic `A => Int` parameter boxes its result on every call (`Function1` is not specialized for `AnyRef` arguments); use a SAM trait.
- `LittleEndian.view` (behind `Bytes.intsLE` and the like) wraps a `ByteBuffer` on every call. Call the bulk decoders once per page, never per short run, and measure allocation (JFR `jdk.ObjectAllocationSample`) as well as time.
- When changing the [JVM Snappy loop](../uni/.jvm/src/main/java/wvlet/uni/io/codec/SnappyLoop.java), check the compiled inner loop for stack spills and safepoint polls. A call on the uncommon path can change register allocation on the common path.
- When vectorizing Snappy tag decoding, time a scalar version with the same tag grouping, copy routines, and fallback conditions to measure what SIMD contributes. Also time the existing decoder on the same pages to account for the cost of finding groups and emitting back-references in order.
- Splitting a raw Snappy stream for independent decoding requires a verified tag boundary and an output position for each piece. Every copy in a piece must refer to bytes decoded within that piece. Check these conditions even at 64 KiB output boundaries.
- For whole-row-group Parquet reads, the value buffers are reserved once per chunk, so their allocation is the cost of the output vectors; reducing it needs caller-owned output arrays.
- TPC-H and TPC-DS data is written in key order, so page-level min/max prunes nothing in them; simulate pruning with SQL before building page skipping.
