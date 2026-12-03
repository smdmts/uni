from pathlib import Path
import subprocess as sp, sys, os, csv, statistics as st, json
build=Path(sys.argv[1]).resolve()
wd=Path(sys.argv[2]).resolve()
wd.mkdir(exist_ok=True,parents=True)
names=['main','pr1','pr2','pr3']
for v in names:
    if not (wd/v).exists():(wd/v).symlink_to(build/(v+'.jar'))
cp=os.pathsep.join(str(build/k) for k in ['driver','pr3.jar','core.jar','scala.jar'])
cmd=['java','-Xms256m','-Xmx1g','-XX:-TieredCompilation','-Xbatch','-Dbase.jar='+str(build/'pr3.jar'),'-cp',cp,'Rare']
with (wd/'edge.log').open('w') as out:sp.run(cmd,cwd=wd,stdout=out,stderr=sp.STDOUT,check=True)
print((wd/'edge.log').read_text(),flush=True)
for f in range(6):
    with (wd/f'phase-{f}.csv').open('w') as out, (wd/f'phase-{f}.log').open('w') as err:
        sp.run([*cmd,str(f)],cwd=wd,stdout=out,stderr=err,check=True)
cases=[]
for selected in ['0','1']:
    forks=[]
    for i in range(6):
        with (wd/f'phase-{i}.csv').open() as stream:rs=[r for r in csv.reader(stream) if r[2]==selected]
        assert len(rs)==6*len(names)
        times={v:st.median(int(r[-1]) for r in rs if r[3]==v) for v in names}
        n=int(rs[0][-2])
        forks.append({**{v:n*1000/times[v] for v in names},**{v+'_gain':100*(times[v]/times['pr3']-1) for v in names[:-1]},'rejected_gain':100*(times['pr1']/times['pr2']-1)})
    cases.append({v:st.median(r[v] for r in forks) for v in forks[0]}|{'vs_pr1':[r['pr1_gain'] for r in forks]})
print(json.dumps(cases,indent=2))
(wd/'summary.json').write_text(json.dumps(cases,indent=2))
