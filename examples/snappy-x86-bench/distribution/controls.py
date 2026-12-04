import argparse
import csv
import os
from pathlib import Path
import shutil
import subprocess as sp
from zipfile import ZipFile

from run import HERE, PRODUCT, REPO, corpus
from analyze import read, VERSIONS

PACKAGE = 'wvlet/uni/io/codec/'
SOURCE = 'uni/.jvm/src/main/java/' + PACKAGE + 'SnappyLoop.java'
GUARD = '''    if (op == 0 && src != out && SnappyWordLoop.prefersWords(src, ip, end)) {
      return SnappyWordLoop.decode(src, ip, end, out, limit);
    }
'''


def bypass(build, work):
    directory = work / 'patch'
    directory.mkdir()
    source = sp.check_output(['git', 'show', PRODUCT + ':' + SOURCE], cwd=REPO, text=True)
    assert source.count(GUARD) == 1
    java = directory / 'SnappyLoop.java'
    java.write_text(source)
    compile_cmd = ['javac', '-cp', build / 'pr3.jar', '-d', directory, java]
    sp.run(compile_cmd, check=True)
    name = PACKAGE + 'SnappyLoop.class'
    with ZipFile(build / 'pr3.jar') as z:
        assert z.read(name) == (directory / name).read_bytes(), 'unmodified javac output differs from sbt'
    java.write_text(source.replace(GUARD, ''))
    sp.run(compile_cmd, check=True)
    jar = work / 'no-probe.jar'
    shutil.copyfile(build / 'pr3.jar', jar)
    sp.run(['jar', 'uf', jar, '-C', directory, name], check=True)
    with ZipFile(jar) as changed, ZipFile(build / 'pr3.jar') as original:
        assert set(changed.namelist()) == set(original.namelist())
        assert [n for n in original.namelist() if original.read(n) != changed.read(n)] == [name]
    return jar


def run(build, work):
    work.mkdir(parents=True)
    corpus(work)
    control = bypass(build, work)
    classes = work / 'classes'
    classes.mkdir()
    cp = os.pathsep.join(str(p) for p in (classes, build/'driver', build/'pr3.jar', build/'core.jar', build/'scala.jar'))
    # Compare.decoder checks for the word classes when loading the "pr2" slot.
    entry = work / 'BlockControl.java'
    entry.write_text('''public class BlockControl {
    public static void main(String[] args) throws Throwable {
        Distribution.NAMES[0] = args[1];
        Distribution.main(new String[]{args[0], "blocks"});
    }
}
''')
    sp.run(['javac', '-cp', cp, '-d', classes, HERE/'Distribution.java', entry], check=True)
    setups = {'main-to-candidate': (build/'main.jar', build/'pr3.jar'),
              'previous-to-no-probe': (build/'pr1.jar', control),
              'no-probe-to-candidate': (control, build/'pr3.jar')}
    for name, (baseline, candidate) in setups.items():
        wd = work / name
        wd.mkdir()
        (wd/('pr2' if baseline == control else 'pr1')).symlink_to(baseline)
        (wd/'pr3').symlink_to(candidate)
        for group in ('scala','markdown','json'):
            (wd/(group + '.bin')).symlink_to(work/(group + '.bin'))
    for fork in range(6):
        names = list(setups)
        if fork % 2:
            names.reverse()
        for name in names:
            wd = work / name
            cmd = ['java', '-Xms512m', '-Xmx1g', '-XX:-TieredCompilation','-Xbatch',
                   '-Dbase.jar='+str(build/'pr3.jar'), '-cp',cp, 'BlockControl',str(fork),'pr2' if setups[name][0] == control else 'pr1']
            with (wd/f'blocks-{fork}.log').open('w') as log:
                sp.run(cmd, cwd=wd, stdout=log, stderr=sp.STDOUT, check=True)
            if setups[name][0] == control:
                csv_path = wd / f'blocks-{fork}.csv'
                rows = csv_path.read_text()
                assert ',pr2,' in rows
                csv_path.write_text(rows.replace(',pr2,', ',pr1,'))
    for name, (baseline, candidate) in setups.items():
        wd = work / name
        inputs = sorted(wd.glob('blocks-*.csv'))
        sizes, times = read(inputs)
        assert len(sizes) == 28
        with (wd/'controls.csv').open('w') as out:
            writer = csv.writer(out)
            writer.writerow(('comparison','baseline','candidate','family_size','fork','ns_baseline','ns_candidate','ns_repeat_baseline'))
            for key, ts in sorted(times.items()):
                for fork in range(6):
                    writer.writerow((name,baseline.stem,candidate.stem,key[1],fork,
                                     *(ts[fork,v,0]/sizes[key][0] for v in VERSIONS)))


if __name__ == '__main__':
    p = argparse.ArgumentParser()
    p.add_argument('build', type=Path)
    p.add_argument('work', type=Path)
    a = p.parse_args()
    run(a.build.resolve(), a.work.resolve())
