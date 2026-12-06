import argparse
import os
from pathlib import Path
import subprocess as sp
import sys

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE.parent/'distribution'))
from run import TABLES, corpus

def measure(build, candidate, data, directory, forks):
    directory.mkdir(exist_ok=True,parents=True)
    corpus(directory)
    classes = directory/'classes'
    classes.mkdir(exist_ok=True)
    links = {'pr1':build/'pr1.jar', 'pr2':build/'pr3.jar', 'pr3':candidate}
    links.update({t+'.parquet':data/(t+'.parquet') for t in TABLES})
    for name, path in links.items():
        link=directory/name
        if not link.exists():
            link.symlink_to(path)
        assert link.resolve() == path.resolve()
    cp=os.pathsep.join(map(str,[classes,build/'driver',candidate,build/'core.jar',build/'scala.jar']))
    sp.run(['javac','-cp',cp,'-d',classes,HERE.parent/'distribution/Distribution.java',HERE/'SmallPages.java'], check=True)
    for fork in range(forks+1):
        for mode in ('blocks','real'):
            flags=['-XX:-TieredCompilation','-Xbatch','-XX:+UnlockDiagnosticVMOptions','-XX:+LogCompilation',
                   f'-XX:LogFile=jit-{mode}-{fork}.xml']
            if fork==forks:
                flags.extend('-XX:CompileCommand=dontinline,'+method for method in
                             ['wvlet.uni.io.codec.Snappy$::decodeInto','wvlet.uni.io.codec.SnappyLoop::run'])
            print(mode,fork,flush=True)
            with (directory/f'{mode}-{fork}.log').open('w') as out:
                sp.run(['java','-Xms512m','-Xmx'+('1g' if mode=='blocks' else '9g'),*flags,
                        '-Dbase.jar='+str(candidate),'-cp',cp,'SmallPages',str(fork),mode],cwd=directory,
                       stdout=out,stderr=sp.STDOUT,check=True)

if __name__=='__main__':
    parser=argparse.ArgumentParser()
    for name in ('build','candidate','data','output'):
        parser.add_argument(name,type=Path)
    parser.add_argument('--forks',type=int,default=6)
    args=parser.parse_args()
    measure(*(p.resolve() for p in (args.build,args.candidate,args.data,args.output)),args.forks)
