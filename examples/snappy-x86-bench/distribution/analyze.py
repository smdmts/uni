import argparse
import csv
from collections import Counter, defaultdict
import gzip
import json
from pathlib import Path
from statistics import median

VERSIONS = ('pr1', 'pr3', 'repeat-pr1')
TABLES = ('lineitem', 'orders', 'partsupp', 'customer', 'part', 'store_sales')
ROUNDS = {'real': 2, 'pages': 6, 'blocks': 6}


def read(inputs):
    measured = defaultdict(dict)
    sizes = {}
    for path in inputs:
        opener = gzip.open if path.suffix == '.gz' else open
        with opener(path, 'rt') as source:
            for row in csv.DictReader(source):
                kind, name, route = (row[k] for k in ('kind', 'name', 'route'))
                key = kind, name, route
                version = row['version']
                fork, round_, position = (int(row[k]) for k in ('fork', 'round', 'position'))
                pages, hits, size, reps = (int(row[k]) for k in ('pages', 'hits', 'bytes', 'reps'))
                assert sizes.setdefault(key, (pages, hits, size, reps)) == (pages, hits, size, reps)
                slot = version, round_
                entries = measured[key].setdefault(fork, {})
                assert slot not in entries and 0 <= hits <= pages and min(pages, reps, size) > 0
                wall, cpu = (int(row[k]) for k in ('wall_ns', 'cpu_ns'))
                assert min(wall, cpu) > 0
                entries[slot] = wall / reps, cpu / reps, position
    times = {}
    for key, forks in measured.items():
        n = ROUNDS[key[0]]
        versions = VERSIONS[:2] if key[0] == 'real' else VERSIONS
        assert set(forks) == set(range(6)), key
        result = {}
        for fork, rows in forks.items():
            assert set(rows) == {(v,r) for v in versions for r in range(n)}
            for r in range(n):
                assert sorted(rows[v,r][2] for v in versions) == list(range(len(versions)))
            for v in versions:
                positions = Counter(rows[v,r][2] for r in range(n))
                assert positions == {i: n // len(versions) for i in range(len(versions))}
                for i in (0, 1):
                    result[fork,v,i] = median(rows[v,r][i] for r in range(n))
        times[key] = result
    return sizes, times


def percent(old, new):
    return (old / new - 1) * 100


def buckets(values, band=5):
    return {'slower': sum(x < -band for x in values),
            'within': sum(abs(x) <= band for x in values),
            'faster': sum(x > band for x in values)}


def summarize(inputs):
    sizes, times = read(inputs)

    def pool(keys):
        keys = sorted(keys)
        count, hits, size = (sum(sizes[k][i] for k in keys) for i in range(3))
        versions = VERSIONS[:2] if keys[0][0] == 'real' else VERSIONS
        total = {(f,v,i): sum(times[k][f,v,i] for k in keys)
                 for f in range(6) for v in versions for i in (0,1)}
        def ratios(v, clock):
            return [percent(total[f,'pr1',clock], total[f,v,clock]) for f in range(6)]
        wall = ratios('pr3', 0)
        result = dict(pages=count, hits=hits, bytes=size,
                      wall_delta=median(wall), cpu_delta=median(ratios('pr3', 1)),
                      fork_deltas=wall,
                      ns_per_page={v: median(total[f,v,0] / count for f in range(6)) for v in versions})
        if 'repeat-pr1' in versions:
            result['aa_delta'] = median(ratios('repeat-pr1', 0))
        return result

    real = [k for k in times if k[0] == 'real']
    sample = [k for k in times if k[0] == 'pages']
    blocks = [k for k in times if k[0] == 'blocks']
    assert len(blocks) == 28 and len(sample) == len(set(k[1] for k in sample)) == 768
    assert {k[1].split('.')[0] for k in real} == set(TABLES)
    assert all(sizes[k][1] == (sizes[k][0] if k[2] == 'selected' else 0) for k in real + sample)
    assert all(sizes[k][0] == 64 for k in blocks)
    page_result = [pool([k]) for k in sample]
    size_bands = {'below_4_KiB': (0,4096), '4_to_below_64_KiB': (4096,65536),
                  '64_KiB_and_up': (65536,float('inf'))}
    sample_sizes = {}
    for label, (lo,hi) in size_bands.items():
        pages = [p for p in page_result if lo <= p['bytes'] < hi]
        sample_sizes[label] = dict(pages=len(pages), hits=sum(p['hits'] for p in pages),
                                   median_delta=median(p['wall_delta'] for p in pages),
                                   counts=buckets([p['wall_delta'] for p in pages]))
    assert sum(g['pages'] for g in sample_sizes.values()) == len(sample)
    columns = {name: pool(k for k in real if k[1] == name) for name in sorted({k[1] for k in real})}
    return dict(all=pool(real),
                routes={route: pool(k for k in real if k[2] == route) for route in ('selected','general')},
                tables={name: pool(k for k in real if k[1].startswith(name+'.')) for name in TABLES},
                columns=columns,
                column_counts=buckets([c['wall_delta'] for c in columns.values()]),
                sample=dict(pages=len(sample), by_raw_size=sample_sizes, hits=sum(p['hits'] for p in page_result),
                            delta_median=median(p['wall_delta'] for p in page_result),
                            median_counts=buckets([p['wall_delta'] for p in page_result]),
                            cpu_counts=buckets([p['cpu_delta'] for p in page_result]),
                            aa_counts=buckets([p['aa_delta'] for p in page_result]),
                            slower_in_at_least_five_forks=sum(sum(x < -5 for x in p['fork_deltas']) >= 5 for p in page_result),
                            faster_in_at_least_five_forks=sum(sum(x > 5 for x in p['fork_deltas']) >= 5 for p in page_result)),
                blocks={k[1]: pool([k]) for k in sorted(blocks)})


if __name__ == '__main__':
    p = argparse.ArgumentParser(description='Summarize six paired Snappy JVM forks')
    p.add_argument('inputs', type=Path, nargs='+', help='the twelve CSV files or a single combined csv.gz')
    p.add_argument('-o', type=Path, required=True)
    args = p.parse_args()
    args.o.write_text(json.dumps(summarize(args.inputs), indent=2) + '\n')
