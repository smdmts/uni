# Snappy decoding on small pages

The current revision is `fd3ade75`. On the JVM, ordinary pages with up to 4 KiB of output use the tag loop in `Snappy.scala`. For compressed payloads of at least 192 bytes that are shorter than their output, a small prefix check recognizes a possible eight-byte literal/copy pair at the start or after the first literal. Only those candidates reach the existing word-path sampler on a small page. Its result chooses the word decoder or the shared Scala loop before tag expansion begins. The initial record can contain one to four literal bytes followed by a copy. Once selected, a short dictionary can spend up to eight additional misses building its initial history. The first run of at least two pairs restores the ordinary miss budget. A shared input/output array skips the probe. Larger pages keep the JVM dispatch.

| Input | M1 Max vs #1 | M1 Max vs original #3 | x86 vs #1 | x86 vs original #3 |
| --- | ---: | ---: | ---: | ---: |
| All SF10 pages | +1.8% | −0.3% | −5.4% | −6.6% |
| SF10, output <4 KiB | +106.9% | +35.2% | +66.0% | +25.4% |
| SF10, 4 to <64 KiB | +1.8% | +1.7% | −5.9% | −4.9% |
| SF10, ≥64 KiB | +1.8% | −0.3% | −5.4% | −6.7% |
| Scala source, 1 KiB | +55.9% | +176.1% | +32.7% | +114.5% |
| Markdown, 1 KiB | +58.9% | +174.6% | +37.9% | +120.6% |
| JSON, 1 KiB | +62.4% | +182.2% | +42.2% | +136.8% |

The full six-table scan on Intel lost 5.4% against #1 despite the gain below 4 KiB. On Intel, output pages of at least 64 KiB varied from −5.6% to +1.5% against #1 across the six JVMs; the restricted-inlining run was −5.2%.

The x86-64 runner used Intel(R) Xeon(R) 6975P-C. All percentages are paired throughput changes against #1 (`e05d955b`) or the original #3 (`aefe4678`). Six fresh JVMs ran all three versions, on one stream, without snappy-java, using OpenJDK 25.0.1 and HotSpot C2. Each platform generated its own TPC-H/TPC-DS SF10 files with DuckDB 1.4.3. All three revisions produced identical bytes on all 24,630 Parquet pages and 1,792 generated blocks on each platform. Timings cover in-memory page expansion into a reusable output buffer. The timer includes dispatch, input checks and the length preamble. Here the combined times sum separate table/size groups.

| Uniformly sampled pages | Below −5% | Within ±5% | Above +5% | Median change vs #1 |
| --- | ---: | ---: | ---: | ---: |
| M1 Max, all | 25 | 542 | 201 | +0.3% |
| M1 Max, <4 KiB | 0 | 0 | 164 | +54.5% |
| M1 Max, 4 to <64 KiB | 21 | 214 | 23 | −0.3% |
| M1 Max, ≥64 KiB | 4 | 328 | 14 | +0.0% |
| x86-64, all | 356 | 227 | 185 | −4.3% |
| x86-64, <4 KiB | 1 | 26 | 137 | +40.1% |
| x86-64, 4 to <64 KiB | 135 | 106 | 17 | −5.1% |
| x86-64, ≥64 KiB | 220 | 95 | 31 | −6.6% |

The uniform sample contains 768 distinct pages per platform. Counts use each page’s median throughput ratio across JVMs. An equal vote per page weights the data differently from summing the time to decode every page.

On M1 Max, the 6 sampled short `store_sales.ss_promo_sk` dictionary pages changed by +226.6% vs #1 and +37.9% vs the original #3.

On x86-64, the 6 sampled short `store_sales.ss_promo_sk` dictionary pages changed by +123.5% vs #1 and +21.5% vs the original #3.

The pure and native entry paths now validate the supplied input slice before decoding. An overlong slice raises IndexOutOfBoundsException. The JVM codec suite passed 224 tests and Scala.js passed 11 Snappy tests. Scala Native compiled. Differential tests covered 100,000 generated valid streams, 100,000 mutations and 65,536 tag-boundary patterns. The public entry point agreed with a byte-at-a-time Lean oracle on 26,900 inputs, including 2,304 cases across 4,095, 4,096 and 4,097 bytes of output. Checks included rejection, output guards and disjoint input/output slices sharing one array. Lean checked both prefix-read bounds under the valid-slice preconditions and the 16-miss initial bound for short dictionaries before a run earns credit.

## SF10 throughput by table

MB/s are decimal uncompressed megabytes per second, computed from the median time to expand a table. Each table total combines its size groups. Row counts describe the generated Parquet inputs.

### M1 Max

| Table | Rows | Pages | #1 MB/s | Original #3 MB/s | Current MB/s | Vs #1 | Vs original #3 |
| --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| lineitem | 59,986,052 | 13,203 | 1425 | 1428 | 1425 | −0.2% | −0.3% |
| orders | 15,000,000 | 1,720 | 1430 | 1565 | 1557 | +8.8% | −0.6% |
| partsupp | 8,000,000 | 395 | 1659 | 1671 | 1660 | +0.0% | −0.5% |
| customer | 1,500,000 | 130 | 1696 | 1783 | 1781 | +4.9% | −0.3% |
| part | 2,000,000 | 255 | 1473 | 1640 | 1639 | +11.9% | −0.1% |
| store_sales | 28,800,991 | 8,927 | 2197 | 2242 | 2246 | +2.0% | +0.4% |

### x86-64

| Table | Rows | Pages | #1 MB/s | Original #3 MB/s | Current MB/s | Vs #1 | Vs original #3 |
| --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| lineitem | 59,986,052 | 13,203 | 1499 | 1493 | 1394 | −7.0% | −6.7% |
| orders | 15,000,000 | 1,720 | 1500 | 1621 | 1518 | +1.0% | −6.4% |
| partsupp | 8,000,000 | 395 | 1727 | 1740 | 1616 | −6.5% | −7.3% |
| customer | 1,500,000 | 130 | 1685 | 1769 | 1653 | −2.0% | −6.4% |
| part | 2,000,000 | 255 | 1542 | 1714 | 1598 | +3.6% | −6.8% |
| store_sales | 28,800,991 | 8,927 | 2078 | 2086 | 1966 | −5.5% | −5.8% |

## Block sizes

Each family uses 64 independently compressed slices per size. The text families use Scala source, Markdown documentation and JSON fixtures from the original #3 revision. The random family uses uniform bytes. A fixed seed selects the blocks.

### M1 Max

| Output bytes | Scala vs #1 | Markdown vs #1 | JSON vs #1 | Random vs #1 |
| ---: | ---: | ---: | ---: | ---: |
| 128 | +79.4% | +60.9% | +61.5% | +42.9% |
| 256 | +120.3% | +100.4% | +114.1% | +28.7% |
| 512 | +88.9% | +75.3% | +77.3% | +17.7% |
| 1024 | +55.9% | +58.9% | +62.4% | +7.4% |
| 4096 | +8.1% | +16.7% | +20.3% | +1.3% |
| 16384 | −0.7% | +2.5% | −1.5% | −0.7% |
| 65536 | −1.2% | +1.1% | −0.8% | +1.4% |

| 1 KiB text, ns/block | #1 | Original #3 | Current |
| --- | ---: | ---: | ---: |
| scala | 712 | 1271 | 459 |
| markdown | 718 | 1220 | 445 |
| json | 582 | 996 | 359 |

### x86-64

| Output bytes | Scala vs #1 | Markdown vs #1 | JSON vs #1 | Random vs #1 |
| ---: | ---: | ---: | ---: | ---: |
| 128 | +64.6% | +67.0% | +67.3% | +55.4% |
| 256 | +67.6% | +62.2% | +61.8% | +56.6% |
| 512 | +56.7% | +57.9% | +54.2% | +57.3% |
| 1024 | +32.7% | +37.9% | +42.2% | +46.6% |
| 4096 | −12.8% | −9.3% | +1.2% | +13.5% |
| 16384 | −0.7% | −0.2% | −0.5% | +16.1% |
| 65536 | −0.7% | −0.0% | +1.5% | −2.8% |

| 1 KiB text, ns/block | #1 | Original #3 | Current |
| --- | ---: | ---: | ---: |
| scala | 813 | 1313 | 623 |
| markdown | 803 | 1280 | 581 |
| json | 644 | 1072 | 454 |

## Reproduction

The benchmark loads the pinned production JARs with isolated class loaders and verifies native dispatch is disabled. Each of six fresh JVMs uses 60 representative warm-up rounds and two further full warm-up passes. Timed variants run in alternating positions. Sample pages, block groups and table/size groups below 64 KiB are timed for six rounds. The larger table/size groups use two rounds. Groups below 64 KiB repeat to cover at least 8 MiB per table/size sample. Within each JVM the median per-version elapsed time is divided by repetitions. Group totals sum these times before calculating the paired ratio. The summary records the median and range over the six JVMs, CPU-time ratios, and a seventh JVM that restricts decoder entry inlining. The raw CSV field named `unused` is inherited metadata and plays no role in the analysis.

Run from the repository root with the pinned JARs and SF10 files. The CI workflow contains the build and data generation steps. [Workflow](../../../.github/workflows/snappy-small-pages.yml)

```sh
python3 examples/snappy-x86-bench/small-pages/measure.py /path/to/build /path/to/candidate.jar /path/to/sf10 /path/to/results
python3 examples/snappy-x86-bench/small-pages/summary.py /path/to/results
```

The summary script also reads the compressed CSV in each platform directory. The AArch64 assembly compares regular C2 compilations of `Snappy.decodeInto` for the original and current revisions. The latter contains the comparisons with 4,096 output bytes and 192 compressed bytes. [Original assembly](apple-m1-max/original.asm) · [Current assembly](apple-m1-max/candidate.asm) · [Assembly workload](DumpLoop.java)

The verification used the previously published Lean raw-format oracle for accepted output and rejection. The additional arithmetic proof covers the added prefix reads. The archived test counts and the JVM driver identify the empirical checks. [Lean bounds proof](PrefixBounds.lean) · [Format oracle](../verification/Oracle.lean) · [Reproduction script](check.py) · [JVM replay](CheckPages.java) · [Boundary generator](boundary.py) · [Verification log](apple-m1-max/verification.txt)

[M1 raw samples](apple-m1-max/timings.csv.gz) · [x86 raw samples](x86-64/timings.csv.gz) · [x86 run and C2 logs](https://github.com/smdmts/uni/actions/runs/47646647325)
