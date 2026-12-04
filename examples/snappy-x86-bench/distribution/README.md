# Snappy page throughput by input

This comparison isolates the additional word decoder in the candidate (`aefe4678`) over its parent implementation (`e05d955b`). The earlier full-table scan measured +1.9% on Apple M1 Max and +1.2% on AMD EPYC 7763. In that scan the gains against main (`625ffd91`) were +18.2% and +16.1%, respectively. [Full-table results](../results/README.md)

## SF10 pages by dispatch choice

The x86-64 runner for this distribution experiment used an Intel Xeon 6975P-C.

| Machine | Pages | Pages on word path | Output bytes on word path | All groups, throughput | Word-path throughput | General-path throughput | General path, CPU-time throughput |
| --- | --- | --- | --- | --- | --- | --- | --- |
| M1 Max | 24,630 | 1,967 (8.0%) | 6.9% | +2.2% | +23.1% | +0.2% | +0.2% |
| x86-64 | 24,630 | 1,989 (8.1%) | 6.9% | +2.0% | +18.7% | +0.4% | +0.4% |

Throughput change is previous elapsed time divided by candidate elapsed time, minus one. Positive values favor the candidate. Groups are timed by column and route, then combined by summing times for one pass over the inputs. This run changes page order and cache locality relative to the original table scan. Group totals describe this run order.

## Frequency of gains and losses

| Machine | Unit and comparison | Below −5% | Within ±5% | Above +5% |
| --- | --- | --- | --- | --- |
| M1 Max | all columns | 7 | 54 | 9 |
| M1 Max | sampled pages | 283 | 426 | 59 |
| M1 Max | same decoder twice on the sampled pages | 27 | 715 | 26 |
| x86-64 | all columns | 6 | 56 | 8 |
| x86-64 | sampled pages | 373 | 334 | 61 |
| x86-64 | same decoder twice on the sampled pages | 38 | 699 | 31 |

- M1 Max had 73 word-path pages in the 768-page sample. Median per-page throughput changed by -2.9%. A loss greater than 5% recurred in at least five of six JVMs on 136 pages. The three lowest column results were `part.p_container` -13.3%, `orders.o_shippriority` -12.1%, `part.p_brand` -10.2%. The three highest were `store_sales.ss_ticket_number` +203.2%, `part.p_partkey` +172.8%, `orders.o_orderkey` +166.0%.
- x86-64 had 73 word-path pages in the 768-page sample. Median per-page throughput changed by -4.3%. A loss greater than 5% recurred in at least five of six JVMs on 232 pages. The three lowest column results were `orders.o_shippriority` -21.3%, `part.p_container` -9.2%, `part.p_brand` -8.1%. The three highest were `store_sales.ss_ticket_number` +137.7%, `part.p_partkey` +121.7%, `customer.c_custkey` +117.6%.

The sample gives every stored page equal probability. A rare expensive page and a common cheap page have equal weight in the page counts. The separate same-decoder comparison uses an independent destination buffer and the same decoder handle in both slots to estimate timing variation around the 5% cutoffs.

| Machine | Sampled page size (uncompressed) | Pages | Word path | Below −5% | Within ±5% | Above +5% | Median page |
| --- | --- | --- | --- | --- | --- | --- | --- |
| M1 Max | <4 KiB | 164 | 28 | 87 | 50 | 27 | -5.9% |
| M1 Max | 4 to <64 KiB | 258 | 13 | 134 | 109 | 15 | -5.3% |
| M1 Max | ≥64 KiB | 346 | 32 | 62 | 267 | 17 | -1.2% |
| x86-64 | <4 KiB | 164 | 28 | 134 | 3 | 27 | -9.0% |
| x86-64 | 4 to <64 KiB | 258 | 13 | 136 | 108 | 14 | -5.4% |
| x86-64 | ≥64 KiB | 346 | 32 | 103 | 223 | 20 | -0.1% |

## Block size and content

### M1 Max

| Uncompressed bytes | Scala source | Markdown | JSON | Uniform random bytes |
| --- | --- | --- | --- | --- |
| 128 | -2.9% | -5.0% | -5.0% | -11.0% |
| 256 | -23.3% | -33.0% | -20.1% | -21.1% |
| 512 | -40.8% | -40.4% | -40.3% | -17.4% |
| 1,024 | -44.7% | -45.5% | -47.1% | -12.8% |
| 4,096 | -15.6% | -15.3% | -22.6% | -9.7% |
| 16,384 | -4.3% | -4.4% | -10.2% | +12.4% |
| 65,536 | -2.1% | +0.0% | -3.3% | +3.9% |

The word path was selected for 0 of 1,792 blocks. At 1 KiB, nanoseconds per block (previous → candidate) were scala 768 → 1387, markdown 772 → 1385, json 573 → 1111.

### x86-64

| Uncompressed bytes | Scala source | Markdown | JSON | Uniform random bytes |
| --- | --- | --- | --- | --- |
| 128 | -5.7% | -6.4% | -8.3% | -9.4% |
| 256 | -19.5% | -25.8% | -17.6% | -16.4% |
| 512 | -30.4% | -31.5% | -31.1% | -16.0% |
| 1,024 | -39.2% | -39.1% | -41.8% | -11.1% |
| 4,096 | -13.0% | -12.2% | -20.2% | -8.2% |
| 16,384 | -3.9% | -3.6% | -8.9% | +30.2% |
| 65,536 | -0.9% | -1.4% | -3.7% | -3.6% |

The word path was selected for 0 of 1,792 blocks. At 1 KiB, nanoseconds per block (previous → candidate) were scala 773 → 1274, markdown 761 → 1261, json 597 → 1026.

### M1 Max controls

The same small-block experiment also used main as a baseline, and separately rebuilt the candidate with the three-line selector call removed from `SnappyLoop.run`. For the latter, recompiling the unmodified source first reproduced the sbt-built class byte for byte. Only that class differs in the diagnostic JAR.

| 1 KiB text | Candidate vs main | Candidate vs previous | Probe bypassed vs previous | Candidate vs probe bypassed |
| --- | --- | --- | --- | --- |
| scala | -38.0% | -44.7% | -3.8% | -45.4% |
| markdown | -38.0% | -45.5% | -3.1% | -46.2% |
| json | -40.9% | -47.1% | -2.7% | -45.8% |

## Scope and reproduction

Single-stream `Snappy.decompressInto`, reusable output, in-memory compressed pages, OpenJDK 25.0.1, HotSpot C2 (`-XX:-TieredCompilation -Xbatch`), no snappy-java. Both platforms generated six TPC-H/TPC-DS SF10 tables with DuckDB 1.4.3. The harness parsed Parquet, determined the route labels and verified identical output for every input outside the timers. Each timed decode includes its ordinary dispatch and probe. SQL, I/O, compression and page metadata parsing are outside the measurement.

Six fresh JVMs per workload rotated decoder order. Two timed rounds per column and route followed representative warm-up and two full passes. A fixed seed sampled 768 pages without replacement, then measured each page with reuse. A separate JVM workload compressed 64 fresh slices per size and family using Uni’s compressor. The source was the product commit’s Scala implementation, Markdown under docs and JSON test resources. The random control used fixed-seed uniformly random bytes. These fixtures cover particular block sizes and contents, and production frequencies depend on the application.

There were six rounds per sampled page or block family. Each version ran in each position equally often. The per-fork result uses the median across rounds, after correcting for repetitions, and the reported percentage is the median paired throughput change across forks. The archives include wall time, current-thread CPU time, selector counts, row counts, SHA-256 checksums and C2 compilation times. The M1 controls store per-fork median ns/block.

Build the pinned JARs and generate the six Parquet files from the repository root, then run the following commands in this directory. The summary can also be rebuilt directly from either platform’s compressed CSV. [Build script](../build.py) · [SF10 data generation](../data.py) · [CI setup](../../../.github/workflows/snappy-distribution.yml)

```sh
python3 run.py /path/to/build /path/to/data /path/to/timings
python3 analyze.py /path/to/timings/*.csv -o /path/to/summary.json
python3 controls.py /path/to/build /path/to/controls
```

The [x86 workflow run](https://github.com/smdmts/uni/actions/runs/47384821016) contains the machine identification and complete C2 logs. [Apple M1 Max timings](apple-m1-max/timings.csv.gz) and [x86-64 timings](x86-64/timings.csv.gz) are archived here with the summaries.
