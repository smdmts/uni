from pathlib import Path
import duckdb, gzip, sys, shutil, subprocess
target=Path(sys.argv[1]).resolve()
target.mkdir(exist_ok=True,parents=True)
assert duckdb.__version__=='1.4.3'
sets=[('tpch','dbgen',{'lineitem':59986052,'orders':15000000,'partsupp':8000000,'customer':1500000,'part':2000000}),
      ('tpcds','dsdgen',{'store_sales':28800991})]
for ext,fun,tables in sets:
    db=target/(ext+'.duckdb')
    with duckdb.connect(str(db)) as conn:
        conn.execute("SET threads=3")
        conn.execute("SET memory_limit='3GB'")
        platform=conn.execute('PRAGMA platform').fetchone()[0]
        extension=target/(ext+'.duckdb_extension')
        archive=extension.with_suffix('.gz')
        url=f'https://extensions.duckdb.org/v{duckdb.__version__}/{platform}/{extension.name}.gz'
        subprocess.run(['curl','-fsSL','--retry','4',url,'-o',archive],check=True)
        with gzip.open(archive,'rb') as source, extension.open('wb') as destination:
            shutil.copyfileobj(source,destination)
        conn.execute(f"LOAD '{extension}'")
        print('Generating', ext, 'SF10',flush=True)
        conn.execute(f'CALL {fun}(sf=10)')
        for name,count in tables.items():
            path=target/(name+'.parquet')
            conn.execute(f"COPY {name} TO '{path}' (FORMAT PARQUET, COMPRESSION SNAPPY)")
            assert conn.execute(f"SELECT num_rows FROM parquet_file_metadata('{path}')").fetchone()[0]==count
            print(name,count,path.stat().st_size,flush=True)
    db.unlink()
