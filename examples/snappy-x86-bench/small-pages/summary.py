from collections import defaultdict
import csv
import gzip
import json
from pathlib import Path
from statistics import median
import sys

VERSIONS=('pr1','original','candidate')
def summarize(directory):
    groups=defaultdict(lambda:defaultdict(list))
    counts={}
    for path in sorted(directory.glob('*.csv*')):
        with (gzip.open(path,'rt') if path.suffix=='.gz' else path.open()) as f:
            for r in csv.DictReader(f):
                key=r['kind'],r['name'],r['band']
                info=tuple(int(r[k]) for k in ('pages','bytes','reps'))
                assert counts.setdefault(key,info)==info
                fork=int(r['fork'])
                groups[key][fork,r['version']].append((int(r['wall_ns'])/info[2],int(r['cpu_ns'])/info[2]))
    keys=sorted(groups)
    assert keys
    def pool(keys):
        keys=sorted(keys)
        pages=sum(counts[k][0] for k in keys)
        size=sum(counts[k][1] for k in keys)
        times={(f,v,c):sum(median(s[c] for s in groups[k][f,v]) for k in keys) for f in range(7) for v in VERSIONS for c in range(2)}
        gain=lambda v,c,f: (times[f,v,c]/times[f,'candidate',c]-1)*100
        out={'pages':pages,'bytes':size}
        for v in VERSIONS[:2]:
            xs=[gain(v,0,f) for f in range(6)]
            out[v]={'wall':median(xs),'cpu':median(gain(v,1,f) for f in range(6)), 'range':[min(xs),max(xs)],'noinline':gain(v,0,6)}
        out['ns_per_page']={v:median(times[f,v,0]/pages for f in range(6)) for v in VERSIONS}
        return out
    tables=[k for k in keys if k[0]=='real']
    blocks=[k for k in keys if k[0]=='blocks']
    samples=[k for k in keys if k[0]=='sample']
    assert len(blocks)==28 and len(samples)==768 and sum(counts[k][0] for k in tables)==24630
    for key, values in groups.items():
        rounds=2 if key[0]=='real' and key[2]=='64Kplus' else 6
        assert set(values)=={(f,v) for f in range(7) for v in VERSIONS}
        assert all(len(l)==rounds for l in values.values())
    sampled={k:pool([k]) for k in samples}
    bands=['under4K','under64K','64Kplus']
    def sample_stats(selected):
        result={}
        for v in VERSIONS[:2]:
            ds=[sampled[k][v]['wall'] for k in selected]
            result[v]={'median':median(ds), 'below_-5':sum(d < -5 for d in ds),
                       'within_5':sum(-5 <= d <= 5 for d in ds),'above_5':sum(d > 5 for d in ds)}
        return result
    promo=[k for k in samples if k[1].startswith('store_sales.ss_promo_sk@') and k[2]=='under4K']
    return dict(all=pool(tables), promo_sample=pool(promo) if promo else None, band={b:pool(k for k in tables if k[2]==b) for b in bands},
                table={t:pool(k for k in tables if k[1]==t) for t in sorted({k[1] for k in tables})},
                sample_by_band={b:sample_stats([k for k in samples if k[2]==b]) for b in bands},
                sample=sample_stats(samples),blocks={k[1]:pool([k]) for k in blocks})

if __name__=='__main__':
    print(json.dumps(summarize(Path(sys.argv[1])),indent=2))
