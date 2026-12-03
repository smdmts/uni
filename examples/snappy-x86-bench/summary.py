from pathlib import Path
import csv,sys,statistics as st
root=Path(sys.argv[1]);variants=['main','pr1','pr2','pr3']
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
                assert all(int(a['position'])+int(b['position'])==3 for a,b in zip(group[::2],group[1::2]))
                out[t,v]=st.median(int(s['wall_ns']) for s in group)
        if kind=='tables':
            meta['All six tables']=tuple(map(sum,zip(*(meta[t] for t in names))))
            for v in variants:out['All six tables',v]=sum(out[t,v] for t in names)
        runs.append(out)
    report=[]
    for t in (names+['All six tables'] if kind=='tables' else ['orders.o_orderkey','part.p_partkey'] if kind=='columns' else sorted(meta)):
        n,p=meta[t]
        values=[st.median(n*1000/r[t,v] for r in runs[:6]) for v in variants]
        ratios=[[100*(r[t,base]/r[t,after]-1) for r in runs] for base,after in [('main','pr3'),('pr1','pr3'),('pr2','pr3')]]
        gains=[st.median(q[:6]) for q in ratios]
        r=[t,f'{rows[t]:,}' if t in rows else '—',f'{p:,}',*[f'{x:,.0f}' for x in values],*[f'{x:+.1f}%' for x in gains],f'{min(ratios[2][:6]):+.1f}% to {max(ratios[2][:6]):+.1f}%',f'{ratios[2][6]:+.1f}%']
        print('| '+' | '.join(r)+' |')
        report.append(dict(input=t,pages=p,raw_bytes=n,main=values[0],pr1=values[1],pr2=values[2],pr3=values[3],pr3_main=gains[0],pr3_pr1=gains[1],pr3_pr2=gains[2],pr3_pr2_forks=ratios[2][:6],pr3_pr1_forks=ratios[1][:6],pr3_pr1_noinline=ratios[1][6],pr3_main_forks=ratios[0][:6]))
    return report
print('| SF10 input or synthetic case | Rows | Pages | main MB/s | #1 MB/s | #2 MB/s | #3 MB/s | #3 vs main | #3 vs #1 | #3 vs #2 | #3 vs #2 six-JVM range | #3 vs #2 restricted inlining |')
print('|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|')
allrows=[row for k in ['tables','columns','synthetic'] for row in summary(k)]
import json
(root/'summary.json').write_text(json.dumps(allrows,indent=2))
