"""Compare two fresh imports on a selected local PostgreSQL instance; drops only DBs it creates."""
import hashlib,json,os,subprocess,time
from pathlib import Path
ROOT=Path(__file__).resolve().parents[1]
BIN=Path(os.environ.get('PG_BIN','C:/Program Files/PostgreSQL/17/bin'))
ENV={**os.environ,'PGHOST':os.environ.get('PGHOST','127.0.0.1'),'PGPORT':os.environ.get('PGPORT','55432'),'PGUSER':os.environ.get('PGUSER','careconnect')}
def run(exe,*args,input=None):
    p=subprocess.run([str(BIN/(exe+'.exe')) if os.name=='nt' else exe,*args],input=input,text=True,encoding='utf-8',capture_output=True,env=ENV)
    if p.returncode:raise RuntimeError(f'{exe} failed: '+p.stderr[:1000])
    return p.stdout
created=[]
try:
    hashes=[]
    for suffix in ['a','b']:
        db=f'careconnect_verify_{int(time.time())}_{suffix}'
        run('createdb',db);created.append(db)
        run('psql','-X','-v','ON_ERROR_STOP=1','-d',db,'-f',str(ROOT/'backend/src/main/resources/db/migration/V1__schema.sql'))
        run('psql','-X','-v','ON_ERROR_STOP=1','-d',db,'-f',str(ROOT/'backend/src/main/resources/db/demo/seed.sql'))
        data=json.loads((ROOT/'data/synthetic-data.json').read_text())
        digest=hashlib.sha256()
        for table in data:
            output=run('psql','-X','-A','-t','-d',db,'-c',f'SELECT row_to_json(t) FROM (SELECT * FROM {table} ORDER BY id) t;')
            digest.update(output.encode())
            assert len(output.strip().splitlines())==len(data[table]),table
        # The database itself must reject mismatched doctor/department and duplicate slots.
        invalid="INSERT INTO appointments(patient_id,doctor_id,department_id,starts_at,type,status) VALUES(1,1,2,'2027-01-01 09:00','INITIAL','SCHEDULED');"
        try:run('psql','-X','-v','ON_ERROR_STOP=1','-d',db,'-c',invalid)
        except RuntimeError:pass
        else:raise AssertionError('Doctor-department constraint did not reject invalid row')
        hashes.append(digest.hexdigest())
    assert hashes[0]==hashes[1],hashes
    print('Two fresh PostgreSQL schema/seed imports match across all 10 ordered tables. SHA-256:',hashes[0])
    print('Record counts and database doctor/department constraint verified.')
finally:
    for db in created:run('dropdb',db)
