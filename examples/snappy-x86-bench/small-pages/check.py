"""Check the candidate and both comparison JARs against the raw-format oracle."""
import argparse
import os
from pathlib import Path
import subprocess as sp
import sys

HERE = Path(__file__).resolve().parent

def check(build, candidate, oracle, work):
    work.mkdir(exist_ok=True,parents=True)
    classes=work/'classes'
    classes.mkdir(exist_ok=True)
    for slot,jar in [('pr1',build/'pr1.jar'),('pr2',build/'pr3.jar'),('pr3',candidate)]:
        link=work/slot
        if not link.exists():
            link.symlink_to(jar)
        assert link.resolve()==jar.resolve()
    cp=os.pathsep.join(map(str,[classes, build/'driver', candidate, build/'core.jar', build/'scala.jar']))
    java=['java','-Xmx1g','-XX:-TieredCompilation','-Xbatch','-Dbase.jar='+str(candidate),'-cp',cp]
    old=HERE.parent/'results'
    sp.run(['javac','-cp',cp,'-d',classes,HERE/'CheckPages.java',old/'Props.java',old/'Differential.java'],check=True)
    sp.run([*java,'Props','pr1','pr2','pr3'],cwd=work,check=True)
    inputs={'corpus':[[HERE.parent/'verification/cases.py','--seed',seed] for seed in ('20261205','481902')],
            'boundary':[[HERE/'boundary.py']]}
    for name,generators in inputs.items():
        cases=work/(name+'.txt')
        answers=work/(name+'-answers.txt')
        with cases.open('w') as stream:
            for cmd in generators:
                sp.run([sys.executable,*cmd],stdout=stream,check=True)
        with cases.open() as stream,answers.open('w') as results:
            sp.run([oracle],stdin=stream,stdout=results,check=True)
        sp.run([*java,'CheckPages',cases,answers],cwd=work,check=True)

if __name__=='__main__':
    parser=argparse.ArgumentParser()
    for arg in ('build','candidate','oracle','work'):
        parser.add_argument(arg,type=Path)
    a=parser.parse_args()
    check(*(p.resolve() for p in (a.build,a.candidate,a.oracle,a.work)))
