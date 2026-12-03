from pathlib import Path
import csv,sys,statistics as st
root=Path(sys.argv[1]);variants=['main','pr1','pr2']
names=['lineitem','orders','partsupp','customer','part','store_sales']
rows=dict(zip(names,[59986052,15000000,8000000,1500000,2000000,28800991]))
def summary(kind):
    meta={};runs=[]
    for fork in range(7):
        d=root/kind
        log=(d/f'fork-{fork}.log').read_text()
        assert 'timing done fork' in log and all(v+': native dispatch false' in log for v in variants)
        if kind!='synthetic':assert 'full corpus priming complete' in log
        with (d/f'measure-{fork}.csv').open() as f: samples=list(csv.DictReader(f))
        out={}
        for t in sorted({s['table'] for s in samples}):
            data=[s for s in samples if s['table']==t]
            assert {s['variant'] for s in data}==set(variants)
            n,p=int(data[0]['raw_bytes']),int(data[0]['pages'])
            if fork==0: assert f'verified {t} {p} pages' in log
            if t in meta:assert meta[t]==(n,p)
            meta[t]=(n,p)
            for v in variants:
                group=sorted([s for s in data if s['variant']==v],key=lambda q:int(q['round']))
                assert len(group)==(4 if kind=='synthetic' else 2)
                assert all(int(a['position'])+int(b['position'])==2 for a,b in zip(group[::2],group[1::2]))
                out[t,v]=st.median(int(s['wall_ns']) for s in group)
        if kind=='tables':
            meta['All six tables']=tuple(map(sum,zip(*(meta[t] for t in names))))
            for v in variants:out['All six tables',v]=sum(out[t,v] for t in names)
        runs.append(out)
    report=[]
    for t in (names+['All six tables'] if kind=='tables' else ['orders.o_orderkey','part.p_partkey'] if kind=='columns' else sorted(meta)):
        n,p=meta[t]
        values=[st.median(n*1000/r[t,v] for r in runs[:6]) for v in variants]
        ratios=[[100*(r[t,base]/r[t,after]-1) for r in runs] for base,after in [('main','pr1'),('main','pr2'),('pr1','pr2')]]
        gains=[st.median(q[:6]) for q in ratios]
        r=[t,f'{rows[t]:,}' if t in rows else '—',f'{p:,}',*[f'{x:,.0f}' for x in values],*[f'{x:+.1f}%' for x in gains],f'{min(ratios[2][:6]):+.1f}% to {max(ratios[2][:6]):+.1f}%',f'{ratios[2][6]:+.1f}%']
        print('| '+' | '.join(r)+' |')
        report.append(dict(input=t,pages=p,raw_bytes=n,main=values[0],pr1=values[1],pr2=values[2],pr1_main=gains[0],pr2_main=gains[1],pr2_pr1=gains[2],pr2_pr1_forks=ratios[2][:6],pr2_pr1_noinline=ratios[2][6],pr2_main_forks=ratios[1][:6]))
    return report
print('| SF10 input or synthetic case | Rows | Pages | main MB/s | #1 MB/s | #2 MB/s | #1 / main change | #2 / main change | #2 / #1 change | #2 / #1 six-JVM range | #2 / #1 restricted inlining |')
print('|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|')
allrows=[row for k in ['tables','columns','synthetic'] for row in summary(k)]
import json
(root/'summary.json').write_text(json.dumps(allrows,indent=2))
