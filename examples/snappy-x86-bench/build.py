from pathlib import Path
import hashlib, os, shutil, subprocess as sp, sys
from zipfile import ZipFile

repo=Path.cwd()
artifacts=Path(sys.argv[1]).resolve()
artifacts.mkdir(exist_ok=True,parents=True)
checkout=artifacts/'source'
commits={'main':'625ffd91d0d95f0172dfbb879155ebbbf78dbfe2','pr1':'e05d955b8e143fed5ea50bcffc355058abb24f5d','pr2':'aecb3d5a2f45a121c543aab932e021418912b7c9','pr3':'aefe4678d46db4447d7751d17ae7e50b51dd3e9d'}
def run(*cmd,at=repo): sp.run(cmd,cwd=at,check=True)
run('git','worktree','add','--detach',checkout,commits['main'])
launcher=Path(os.environ['SBT_LAUNCHER']).resolve()
for label,rev in commits.items():
    run('git','checkout','--detach',rev,at=checkout)
    run('./sbt','-batch','-sbt-jar',launcher,'-J-Xmx4g','uniJVM/compile',at=checkout)
    out=checkout/'target/out/jvm/scala-3.9.0'
    classes=out/'uni/classes'
    jar=artifacts/(label+'.jar')
    run('jar','cf',jar,'-C',classes,'.')
    codec='wvlet/uni/io/codec/'
    with ZipFile(jar) as z:
        assert (codec+'SnappyWordLoop$.class' in z.namelist())==(label in ('pr2','pr3'))
        print(label,rev,'SnappyLoop.class',hashlib.sha256(z.read(codec+'SnappyLoop.class')).hexdigest(),flush=True)
    if label=='pr3':run('jar','cf',artifacts/'core.jar','-C',out/'uni-core/classes','.')
assert len({ZipFile(artifacts/(k+'.jar')).read(codec+'SnappyLoop.class') for k in commits})==3
assert ZipFile(artifacts/'pr2.jar').read(codec+'SnappyWordLoop$.class') != ZipFile(artifacts/'pr3.jar').read(codec+'SnappyWordLoop$.class')
java_sources=sorted((repo/'examples/snappy-x86-bench').glob('*.java'))
host=artifacts/'driver'
host.mkdir(exist_ok=True)
cp=os.pathsep.join(map(str,[artifacts/'pr3.jar',artifacts/'core.jar',artifacts/'scala.jar']))
run('javac','-cp',cp,'-d',host,*java_sources)
