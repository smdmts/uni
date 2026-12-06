# JVM tag loop entry experiment

This experiment moves the first input/output margin check to the caller of the JVM tag loop. It keeps the checks on later iterations inside the loop. The shared Scala decoder and the small-page dispatch are identical in the two PR builds.

PR #3 keeps the small-page revision at `fd3ade75`. Moving the first margin check improved Intel’s full scan by 3.7%, reduced the M1 Max full scan by 1.6%, and changed the AMD full scan by less than 0.1%. For AMD, the experiment also reduced throughput on 4 KiB Scala source by 11.1% and Markdown by 10.1% versus `fd3ade75`. The per-size text results below informed the decision to keep the existing loop entry.

The three isolated production class loaders run #1 (`e05d955b`), the small-page change (`fd3ade75`), and the entry experiment (`4a677063`). In these CSV files their labels are `pr1`, `original`, and `candidate`, respectively. The historical #3 at `aefe4678` was measured in the parent report.

| Machine | Output size | Pages | fd3ade75 vs #1 | Trial vs #1 | Trial vs fd3ade75 | Trial vs fd3ade75, range over 6 JVMs | Trial vs fd3ade75, restricted inlining |
| --- | --- | ---: | ---: | ---: | ---: | ---: | ---: |
| [Apple M1 Max](apple-m1-max/summary.json) | All | 24,630 | +1.8% | +0.1% | −1.6% | −2.1% to +0.8% | −1.6% |
| [Apple M1 Max](apple-m1-max/summary.json) | <4 KiB | 5,222 | +105.9% | +107.4% | +0.8% | −0.0% to +1.5% | +0.7% |
| [Apple M1 Max](apple-m1-max/summary.json) | 4 to <64 KiB | 8,125 | +2.3% | +1.2% | −1.0% | −2.0% to +1.6% | −1.8% |
| [Apple M1 Max](apple-m1-max/summary.json) | ≥64 KiB | 11,283 | +1.7% | +0.1% | −1.6% | −2.1% to +0.8% | −1.6% |
| [Intel(R) Xeon(R) 6975P-C, ubuntu-24.04](ubuntu-24.04/summary.json) | All | 24,630 | −5.5% | −2.1% | +3.7% | +3.6% to +11.4% | +3.4% |
| [Intel(R) Xeon(R) 6975P-C, ubuntu-24.04](ubuntu-24.04/summary.json) | <4 KiB | 5,222 | +67.1% | +67.2% | −0.3% | −1.0% to +0.6% | −0.2% |
| [Intel(R) Xeon(R) 6975P-C, ubuntu-24.04](ubuntu-24.04/summary.json) | 4 to <64 KiB | 8,125 | −6.2% | −3.3% | +3.0% | +2.8% to +5.5% | +2.8% |
| [Intel(R) Xeon(R) 6975P-C, ubuntu-24.04](ubuntu-24.04/summary.json) | ≥64 KiB | 11,283 | −5.5% | −2.1% | +3.7% | +3.6% to +11.5% | +3.4% |
| [AMD EPYC 7763 64-Core Processor, ubuntu-22.04](ubuntu-22.04/summary.json) | All | 24,630 | −3.4% | −3.4% | +0.0% | −0.3% to +0.1% | +0.0% |
| [AMD EPYC 7763 64-Core Processor, ubuntu-22.04](ubuntu-22.04/summary.json) | <4 KiB | 5,222 | +60.8% | +64.3% | +1.8% | −0.4% to +4.0% | −0.8% |
| [AMD EPYC 7763 64-Core Processor, ubuntu-22.04](ubuntu-22.04/summary.json) | 4 to <64 KiB | 8,125 | −3.0% | −2.7% | +0.2% | −0.7% to +0.5% | −0.1% |
| [AMD EPYC 7763 64-Core Processor, ubuntu-22.04](ubuntu-22.04/summary.json) | ≥64 KiB | 11,283 | −3.4% | −3.4% | +0.0% | −0.3% to +0.1% | +0.0% |

All times cover single-stream, in-memory Snappy page expansion into a reusable output array on HotSpot C2, OpenJDK 25.0.1 without snappy-java. Each machine generated six TPC-H/TPC-DS SF10 tables with DuckDB 1.4.3. Every variant first had to produce identical bytes for 24,630 pages and 1,792 generated blocks. Figures are paired throughput changes, calculated separately in each JVM and summarized by the median. The seventh JVM restricts inlining and is reported separately. The data directories contain raw wall and thread CPU times, including the independent individual-page sample.

The local differential run exercised 100,000 generated valid streams, 100,000 mutations and 65,536 tag-boundary patterns. Public-entry replay checked 26,900 cases against the Lean byte decoder, including 2,304 cases across the 4,096-byte dispatch boundary. [Verification log](verification.txt)

[GitHub Actions run](https://github.com/smdmts/uni/actions/runs/47648572705) · [Measurement workflow](../../../../.github/workflows/snappy-entry-control.yml) · [Harness and original small-page comparison](../README.md)

## apple-m1-max

Throughput uses decimal MB/s of expanded output. The rates use median elapsed times and the percentage columns use paired throughput ratios across forks.

| SF10 table | Rows | Pages | #1 MB/s | fd3ade75 MB/s | 4a677063 MB/s | Trial vs #1 | Trial vs fd3ade75 |
| --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| lineitem | 59,986,052 | 13,203 | 1430 | 1430 | 1406 | −1.7% | −1.5% |
| orders | 15,000,000 | 1,720 | 1438 | 1565 | 1540 | +7.0% | −1.7% |
| partsupp | 8,000,000 | 395 | 1663 | 1663 | 1626 | −2.1% | −2.0% |
| customer | 1,500,000 | 130 | 1707 | 1790 | 1726 | +1.2% | −3.1% |
| part | 2,000,000 | 255 | 1485 | 1664 | 1640 | +10.6% | −1.4% |
| store_sales | 28,800,991 | 8,927 | 2194 | 2254 | 2218 | +0.8% | −1.5% |

| Block, output bytes | #1 ns/block | fd3ade75 ns/block | 4a677063 ns/block | Trial vs #1 | Trial vs fd3ade75 |
| --- | ---: | ---: | ---: | ---: | ---: |
| scala, 128 | 81 | 45 | 46 | +76.6% | −2.1% |
| markdown, 128 | 52 | 32 | 32 | +58.8% | −1.4% |
| json, 128 | 54 | 33 | 34 | +58.6% | −2.0% |
| random, 128 | 21 | 15 | 15 | +40.5% | −0.9% |
| scala, 256 | 221 | 100 | 102 | +116.8% | −2.1% |
| markdown, 256 | 149 | 74 | 76 | +97.3% | −1.8% |
| json, 256 | 184 | 84 | 88 | +110.2% | −3.6% |
| random, 256 | 23 | 18 | 18 | +28.3% | −1.3% |
| scala, 512 | 381 | 202 | 205 | +85.3% | −1.5% |
| markdown, 512 | 319 | 180 | 187 | +71.7% | −3.7% |
| json, 512 | 292 | 166 | 168 | +74.0% | −1.0% |
| random, 512 | 28 | 24 | 24 | +16.6% | −0.7% |
| scala, 1024 | 711 | 454 | 473 | +51.2% | −3.8% |
| markdown, 1024 | 723 | 438 | 451 | +60.7% | −3.9% |
| json, 1024 | 587 | 360 | 370 | +56.1% | −3.1% |
| random, 1024 | 36 | 34 | 33 | +7.2% | +1.1% |
| scala, 4096 | 3557 | 3254 | 3327 | +7.0% | −2.4% |
| markdown, 4096 | 3832 | 3272 | 3358 | +13.9% | −2.8% |
| json, 4096 | 2112 | 1719 | 1756 | +20.6% | −2.0% |
| random, 4096 | 108 | 106 | 106 | +2.0% | −0.2% |

## ubuntu-24.04

Throughput uses decimal MB/s of expanded output. The rates use median elapsed times and the percentage columns use paired throughput ratios across forks.

| SF10 table | Rows | Pages | #1 MB/s | fd3ade75 MB/s | 4a677063 MB/s | Trial vs #1 | Trial vs fd3ade75 |
| --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| lineitem | 59,986,052 | 13,203 | 1514 | 1404 | 1458 | −3.7% | +3.9% |
| orders | 15,000,000 | 1,720 | 1516 | 1529 | 1585 | +4.6% | +3.8% |
| partsupp | 8,000,000 | 395 | 1743 | 1625 | 1681 | −3.6% | +3.5% |
| customer | 1,500,000 | 130 | 1708 | 1667 | 1721 | +0.8% | +3.2% |
| part | 2,000,000 | 255 | 1555 | 1614 | 1676 | +7.9% | +4.0% |
| store_sales | 28,800,991 | 8,927 | 2110 | 1993 | 2055 | −2.7% | +3.2% |

| Block, output bytes | #1 ns/block | fd3ade75 ns/block | 4a677063 ns/block | Trial vs #1 | Trial vs fd3ade75 |
| --- | ---: | ---: | ---: | ---: | ---: |
| scala, 128 | 95 | 56 | 56 | +69.8% | +0.4% |
| markdown, 128 | 57 | 33 | 34 | +69.5% | −0.2% |
| json, 128 | 59 | 36 | 37 | +64.5% | −0.6% |
| random, 128 | 19 | 12 | 13 | +51.4% | −1.9% |
| scala, 256 | 206 | 120 | 123 | +68.9% | −2.1% |
| markdown, 256 | 133 | 82 | 81 | +63.3% | +0.6% |
| json, 256 | 165 | 101 | 101 | +64.7% | +0.1% |
| random, 256 | 22 | 15 | 15 | +49.6% | −2.6% |
| scala, 512 | 386 | 243 | 245 | +57.6% | −0.7% |
| markdown, 512 | 339 | 214 | 216 | +56.9% | −0.8% |
| json, 512 | 301 | 192 | 192 | +56.3% | −0.0% |
| random, 512 | 24 | 16 | 16 | +49.9% | −1.0% |
| scala, 1024 | 802 | 607 | 639 | +25.5% | −5.1% |
| markdown, 1024 | 787 | 571 | 600 | +32.3% | −4.4% |
| json, 1024 | 619 | 448 | 455 | +37.2% | −1.2% |
| random, 1024 | 31 | 21 | 22 | +43.9% | −3.0% |
| scala, 4096 | 3838 | 4416 | 4484 | −14.4% | −1.5% |
| markdown, 4096 | 4058 | 4455 | 4490 | −9.7% | −0.7% |
| json, 4096 | 2435 | 2400 | 2419 | +0.8% | −1.0% |
| random, 4096 | 78 | 63 | 64 | +20.9% | +2.0% |

## ubuntu-22.04

Throughput uses decimal MB/s of expanded output. The rates use median elapsed times and the percentage columns use paired throughput ratios across forks.

| SF10 table | Rows | Pages | #1 MB/s | fd3ade75 MB/s | 4a677063 MB/s | Trial vs #1 | Trial vs fd3ade75 |
| --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| lineitem | 59,986,052 | 13,203 | 1126 | 1068 | 1069 | −5.0% | +0.0% |
| orders | 15,000,000 | 1,720 | 1115 | 1143 | 1144 | +2.5% | +0.0% |
| partsupp | 8,000,000 | 395 | 1293 | 1236 | 1235 | −4.5% | −0.1% |
| customer | 1,500,000 | 130 | 1255 | 1245 | 1243 | −1.0% | −0.1% |
| part | 2,000,000 | 255 | 1148 | 1217 | 1212 | +5.5% | −0.4% |
| store_sales | 28,800,991 | 8,927 | 1637 | 1595 | 1592 | −2.7% | +0.1% |

| Block, output bytes | #1 ns/block | fd3ade75 ns/block | 4a677063 ns/block | Trial vs #1 | Trial vs fd3ade75 |
| --- | ---: | ---: | ---: | ---: | ---: |
| scala, 128 | 146 | 87 | 89 | +65.1% | −1.1% |
| markdown, 128 | 89 | 55 | 56 | +57.2% | −1.8% |
| json, 128 | 94 | 58 | 59 | +58.1% | −1.3% |
| random, 128 | 32 | 20 | 21 | +55.5% | −1.9% |
| scala, 256 | 301 | 188 | 192 | +56.4% | −0.4% |
| markdown, 256 | 196 | 133 | 136 | +44.5% | −0.2% |
| json, 256 | 241 | 155 | 157 | +54.4% | −0.2% |
| random, 256 | 34 | 23 | 23 | +48.3% | +1.0% |
| scala, 512 | 544 | 393 | 401 | +35.8% | −1.9% |
| markdown, 512 | 480 | 346 | 353 | +35.7% | −1.3% |
| json, 512 | 428 | 317 | 321 | +32.8% | −0.3% |
| random, 512 | 41 | 31 | 30 | +36.5% | +0.9% |
| scala, 1024 | 1036 | 940 | 990 | +3.8% | −6.6% |
| markdown, 1024 | 1037 | 923 | 967 | +7.2% | −5.2% |
| json, 1024 | 833 | 722 | 742 | +12.3% | −2.6% |
| random, 1024 | 50 | 41 | 41 | +24.1% | +1.3% |
| scala, 4096 | 5070 | 6093 | 6898 | −26.3% | −11.1% |
| markdown, 4096 | 5382 | 6215 | 6963 | −22.7% | −10.1% |
| json, 4096 | 3088 | 3548 | 3784 | −18.8% | −7.3% |
| random, 4096 | 109 | 98 | 96 | +15.6% | +2.5% |
