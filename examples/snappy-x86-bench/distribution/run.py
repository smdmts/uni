import argparse
import io
import os
from pathlib import Path
import subprocess as sp
import tarfile

HERE = Path(__file__).resolve().parent
REPO = HERE.parents[2]
PRODUCT = 'aefe4678d46db4447d7751d17ae7e50b51dd3e9d'
TABLES = ['lineitem','orders','partsupp','customer','part','store_sales']


def corpus(root):
    paths = ['uni/src/main/scala', 'docs', 'uni/src/test/resources']
    archive = sp.check_output(['git','archive',PRODUCT,'--',*paths],cwd=REPO)
    with tarfile.open(fileobj=io.BytesIO(archive)) as tar:
        for group, folder, suffix in zip(['scala','markdown','json'],paths,['.scala','.md','.json']):
            pieces = [tar.extractfile(m).read() for m in sorted(tar.getmembers(),key=lambda m:m.name)
                      if m.isfile() and m.name.startswith(folder+'/') and m.name.endswith(suffix) and m.size<=524288]
            data = b'\n'.join(pieces)
            assert len(data)>=65536
            (root/(group+'.bin')).write_bytes(data)
            print(group,len(pieces),len(data),flush=True)


def run(build, data, wd):
    wd.mkdir(exist_ok=True,parents=True)
    corpus(wd)
    classes = wd/'classes'
    classes.mkdir(exist_ok=True)
    for k in ['pr1','pr3']:
        f=wd/k
        if not f.exists(): f.symlink_to(build/(k+'.jar'))
    for t in TABLES:
        f=wd/(t+'.parquet')
        if not f.exists(): f.symlink_to(data/f.name)
    cp=os.pathsep.join(map(str,[classes,build/'driver',build/'pr3.jar',build/'core.jar',build/'scala.jar']))
    sp.run(['javac','-cp',cp,'-d',classes,HERE/'Distribution.java'],check=True)
    for fork in range(6):
        for mode in ['blocks','real']:
            print(fork,mode,flush=True)
            jit='jit-'+mode+'-'+str(fork)+'.xml'
            cmd=['java','-Xms512m','-Xmx'+('1g' if mode=='blocks' else '9g'),'-XX:-TieredCompilation','-Xbatch',
                 '-XX:+UnlockDiagnosticVMOptions','-XX:+LogCompilation','-XX:LogFile='+jit,
                 '-Dbase.jar='+str(build/'pr3.jar'),'-cp',cp,'Distribution',str(fork),mode]
            with (wd/f'{mode}-{fork}.log').open('w') as log:
                sp.run(cmd,cwd=wd,stdout=log,stderr=sp.STDOUT,check=True)


if __name__=='__main__':
    p=argparse.ArgumentParser()
    for k in ['build','data','output']: p.add_argument(k,type=Path)
    a=p.parse_args()
    run(a.build.resolve(),a.data.resolve(),a.output.resolve())
