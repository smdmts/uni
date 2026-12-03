# Snappy page decoder measurements

The four columns of the comparison are main (`625ffd91`), PR #1 (`e05d955b`), closed PR #2 (`aecb3d5a`), and PR #3 (`aefe4678`). The platform-specific class loaders in [Compare.java](../Compare.java) load the original build of each revision. Both machines used OpenJDK 25.0.1 with HotSpot C2 and DuckDB 1.4.3. All measurements used a single stream with snappy-java absent.

| File | Contents |
|---|---|
| `measurements.csv` | Per-pass wall and current-thread CPU time in nanoseconds. Forks 0–5 use normal C2 inlining. Fork 6 restricts decoder entry inlining. Each timed pass decodes all pages for one input. |
| `pattern-change.csv` | Long pages with a matching prefix followed by ordinary copies (`selected=1`) and the same output encoded with a literal-only prefix (`selected=0`). Each row times 12 pages. The M1 control marked `24000_short_pages` first runs `HotPhase.java`'s additional warm-up. |
| `properties.txt`, `differential.csv`, `*-edges.txt` | Output of the generated-stream, copy-distance, truncation and shared-buffer checks. |
| `thresholds.txt` | Tag replay for the two key columns on the M1 dataset, using `Scan.java`. |
| `m1-word-decode.s.txt` | AArch64 code from the regular C2 entry for PR #3's `SnappyWordLoop.decode` in the first additional-warm-up JVM. The eighth-miss branch is at offset `0x1c4`. |

For throughput, take the median pass time per input and decoder in each fork. Sum those times across the six tables for the combined throughput. Report the median throughput over the six normal forks and the median of the within-fork ratios for percentages. Use decimal MB/s of uncompressed output. The independent column runs measure subsets of the tables.

The [PR](https://github.com/smdmts/uni/pull/3) gives the per-table results and the [x86 workflow run](https://github.com/smdmts/uni/actions/runs/47105252859) includes the C2 logs.
