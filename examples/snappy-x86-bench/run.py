from pathlib import Path
import os,sys,subprocess as sp

root=Path(sys.argv[1]).resolve()
datasets=Path(sys.argv[2]).resolve()
output=Path(sys.argv[3]).resolve()
variants=('main','pr1','pr2','pr3')
tables='lineitem,orders,partsupp,customer,part,store_sales'
cp=os.pathsep.join(str(root/k) for k in ['driver','pr3.jar','core.jar','scala.jar'])
orders=[variants[i:]+variants[:i] for i in range(4)]+[tuple(reversed(variants)),('pr1','pr3','main','pr2')]
for fork in range(7):
    for name,driver,inputs,heap,rounds in [('columns','ColumnBench','orders,part','4g',2),('tables','SimdBench',tables,'9g',2),('synthetic','SimdBench','fixed8,mixed8,random_bytes,repeated_byte','4g',4)]:
        wd=output/name
        wd.mkdir(exist_ok=True,parents=True)
        for v in variants:
            if not (wd/v).exists(): (wd/v).symlink_to(root/(v+'.jar'))
        if name!='synthetic':
            for t in inputs.split(','):
                f=t+'.parquet'
                if not (wd/f).exists(): (wd/f).symlink_to(datasets/f)
        flags=[]
        if fork==6:
            flags=['-XX:CompileCommand=dontinline,wvlet.uni.io.codec.'+m for m in ['SnappyLoop::run','SnappyLoop::runTags','SnappyWordLoop$::decode','SnappyWordLoop$::literal2Copy1']]
        order=','.join(orders[fork%6])
        cmd=['java','-Xms1g','-Xmx'+heap,'-XX:-TieredCompilation','-Xbatch','-XX:+UnlockDiagnosticVMOptions','-XX:+LogCompilation',f'-XX:LogFile=jit-{fork}.xml',*flags,'-Dbase.jar='+str(root/'pr3.jar'),'-Dvariants='+order,'-Dtables='+inputs,'-Drounds='+str(rounds),'-cp',cp,driver,str(fork)]
        print(name,fork,order,flush=True)
        with (wd/f'fork-{fork}.log').open('w') as out:
            try:sp.run(cmd,cwd=wd,stdout=out,stderr=sp.STDOUT,check=True)
            except sp.CalledProcessError:
                out.flush();print((wd/f'fork-{fork}.log').read_text()[-8000:],flush=True);raise
