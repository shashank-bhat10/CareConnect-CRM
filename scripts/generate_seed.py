"""Deterministic fictional relational dataset. No external libraries or network calls."""
import json
import random
from datetime import datetime, timedelta
from pathlib import Path

ROOT=Path(__file__).resolve().parents[1]
RNG=random.Random(42026)
ANCHOR=datetime(2026,12,10,9)
DATA={}
def add(table,**values):
    rows=DATA.setdefault(table,[])
    row={'id':len(rows)+1,**values}
    row.setdefault('created_at','2026-01-01T09:00:00')
    row.setdefault('updated_at',row['created_at'])
    rows.append(row)
    return row
for name in ['General Medicine','Cardiology','Oncology','Optometry','Orthopaedics']:
    add('departments',name=name)
roles=['ADMIN','RECEPTIONIST','DOCTOR','COORDINATOR','COORDINATOR','COORDINATOR','COORDINATOR','MANAGER']
for i,role in enumerate(roles):
    add('users',full_name=f'Demo Staff {i+1:02}',email=f'{role.lower()}{i+1}@example.com',password_hash='!disabled-until-demo-bootstrap',role=role,department_id=(1 if role=='DOCTOR' else i-2 if role=='COORDINATOR' else None),active=True)
for i in range(10):
    add('doctors',full_name=f'Synthetic Consultant {i+1:02}',department_id=i%5+1,user_id=3 if i==0 else None)
for i in range(150):
    add('patients',full_name=f'Synthetic Patient {i+1:03}',age=RNG.randint(18,85),gender=['FEMALE','MALE','OTHER','UNDISCLOSED'][i%4],phone=f'FAKE-{i+1:08}',email=f'patient{i+1:03}@example.com',city=['Demo North','Demo South','Demo East','Demo West'][i%4],department_id=i%5+1,status='INACTIVE' if i%10==0 else 'ACTIVE',created_at=(datetime(2026,2,1,9)+timedelta(hours=i)).isoformat())
enquiry_states=['NEW','CONTACTED','QUALIFIED','CLOSED','CANCELLED']*30
RNG.shuffle(enquiry_states)
for i in range(250):
    patient=DATA['patients'][i%150]
    status='APPOINTMENT_SCHEDULED' if i<100 else enquiry_states[i-100]
    created=(ANCHOR-timedelta(days=180-i%175)).isoformat()
    owner={1:4,2:5,3:6,4:7,5:2}[patient['department_id']] if i%3 else 2
    add('enquiries',patient_id=patient['id'],source=RNG.choice(['PHONE','WEB','WALK_IN','EMAIL','REFERRAL']),reason=['Request available service slots','Ask about department hours','Coordinate a follow-up visit'][i%3],department_id=patient['department_id'],assigned_user_id=owner,priority=RNG.choice(['LOW','NORMAL','HIGH']),status=status,notes='Fictional service enquiry',closed_at=(ANCHOR-timedelta(days=1)).isoformat() if status in ['CLOSED','CANCELLED'] else None,created_at=created)
appointment_states=['SCHEDULED','CONFIRMED','COMPLETED','CANCELLED','MISSED']*36
RNG.shuffle(appointment_states)
for i in range(180):
    patient=DATA['patients'][i%150]
    # Each appointment has a unique timestamp; converted enquiries retain the patient and department.
    status=appointment_states[i]
    starts=ANCHOR+timedelta(days=(i//10+1)*(1 if status in ['SCHEDULED','CONFIRMED','CANCELLED'] else -1),hours=i%10)
    created=(datetime.fromisoformat(DATA['enquiries'][i]['created_at'])+timedelta(days=1)) if i<100 else ANCHOR-timedelta(days=25)
    add('appointments',patient_id=patient['id'],doctor_id=patient['department_id']+(5 if i%2 else 0),department_id=patient['department_id'],enquiry_id=i+1 if i<100 else None,starts_at=starts.isoformat(),type='FOLLOW_UP' if i%3==0 else 'INITIAL',status=status,notes='Synthetic service appointment',created_at=created.isoformat())
for i in range(300):
    enquiry=DATA['enquiries'][i%250]; patient_id=enquiry['patient_id']
    status=['PENDING','COMPLETED','PENDING','CANCELLED'][i%4]
    created=datetime.fromisoformat(enquiry['created_at'])+timedelta(hours=2)
    due=max(created+timedelta(days=1),ANCHOR+timedelta(days=i%21-10,hours=i%8))
    add('follow_ups',patient_id=patient_id,enquiry_id=enquiry['id'],appointment_id=None,assigned_user_id=enquiry['assigned_user_id'],due_at=due.isoformat(),communication_type=['PHONE','EMAIL','IN_PERSON','SMS'][i%4],status=status,notes='Synthetic coordination follow-up',completed_at=max(created+timedelta(hours=3),ANCHOR-timedelta(days=2)).isoformat() if status=='COMPLETED' else None,created_at=created.isoformat())
for i in range(500):
    add('communications',patient_id=i%150+1,user_id=2,type=['PHONE','EMAIL','IN_PERSON','SMS'][i%4],notes=f'Synthetic contact {i+1}: shared appointment and service information.',created_at=(ANCHOR-timedelta(hours=500-i)).isoformat())
for i in range(250):
    appointment=DATA['appointments'][i%180]
    patient=DATA['patients'][appointment['patient_id']-1]
    failed=i%7==0
    add('notifications',recipient=patient['email'],type='APPOINTMENT_CONFIRMATION',appointment_id=appointment['id'],follow_up_id=None,status='FAILED' if failed else 'SENT',provider='MOCK',error_message='Simulated provider unavailable' if failed else None,created_at=appointment['created_at'])
for i in range(300):
    # Valid actions tied to real resource IDs and staff. Seed audit is explicitly illustrative.
    if i<150: entity='Patient'; entity_id=i+1; action='PATIENT_CREATED'; created=DATA['patients'][i]['created_at']
    else: entity='Enquiry';entity_id=i-149;action='ENQUIRY_CREATED';created=DATA['enquiries'][i-150]['created_at']
    add('audit_logs',user_id=2,action=action,entity_type=entity,entity_id=entity_id,details='Illustrative synthetic seed event',created_at=created)

def sql(value):
    if value is None:return 'NULL'
    if isinstance(value,bool):return str(value).lower()
    if isinstance(value,int):return str(value)
    return "'"+value.replace("'","''")+"'"
lines=['-- Generated by scripts/generate_seed.py; fixed seed 42026, anchor 2026-12-10.']
for table,rows in DATA.items():
    for row in rows:
        lines.append(f'INSERT INTO {table} ({", ".join(row)}) VALUES ({", ".join(sql(v) for v in row.values())});')
    lines.append(f"SELECT setval(pg_get_serial_sequence('{table}', 'id'), (SELECT max(id) FROM {table}));")
out=ROOT/'backend/src/main/resources/db/demo/seed.sql'
out.parent.mkdir(parents=True,exist_ok=True)
out.write_text('\n'.join(lines)+'\n',encoding='utf-8',newline='\n')
export=ROOT/'data'; export.mkdir(exist_ok=True)
(export/'synthetic-data.json').write_text(json.dumps(DATA,indent=2)+'\n',encoding='utf-8',newline='\n')
(export/'duplicate-patient-test.json').write_text(json.dumps({k:v for k,v in DATA['patients'][0].items() if k not in ['id','created_at','updated_at']},indent=2)+'\n',encoding='utf-8',newline='\n')
print(json.dumps({k:len(v) for k,v in DATA.items()}))
