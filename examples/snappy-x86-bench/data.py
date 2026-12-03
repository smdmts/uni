from pathlib import Path
import duckdb, sys, shutil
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
        conn.execute("SET custom_extension_repository='https://extensions.duckdb.org'")
        conn.execute('INSTALL '+ext)
        conn.execute('LOAD '+ext)
        print('Generating', ext, 'SF10',flush=True)
        conn.execute(f'CALL {fun}(sf=10)')
        for name,count in tables.items():
            path=target/(name+'.parquet')
            conn.execute(f"COPY {name} TO '{path}' (FORMAT PARQUET, COMPRESSION SNAPPY)")
            assert conn.execute(f"SELECT num_rows FROM parquet_file_metadata('{path}')").fetchone()[0]==count
            print(name,count,path.stat().st_size,flush=True)
    db.unlink()
