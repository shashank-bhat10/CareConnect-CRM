"""Fail on missing deliverables, unsafe contact exports, or accidentally tracked secrets/build output."""
from pathlib import Path
import json,re,subprocess
ROOT=Path(__file__).resolve().parents[1]
required='README REQUIREMENTS SYSTEM_DESIGN ARCHITECTURE DATABASE_DESIGN API_DOCUMENTATION USE_CASES TEST_PLAN TEST_REPORT DEFECT_LOG USER_TRAINING_MANUAL DEPLOYMENT SECURITY_NOTES LIMITATIONS PROJECT_INTERVIEW_GUIDE DATA_DICTIONARY SYNTHETIC_DATA_README'.split()
for name in required:
    path=ROOT/(name+'.md')
    assert path.exists() and len(path.read_text(encoding='utf-8'))>200, f'Missing or empty documentation: {path.name}'
tracked=subprocess.check_output(['git','ls-files'],cwd=ROOT,text=True).splitlines()
for path in tracked:
    assert not re.search(r'(^|/)(node_modules|target|dist|\.local)(/|$)',path),f'Build or local artifact tracked: {path}'
    assert not (Path(path).name.startswith('.env') and path!='.env.example'),f'Environment file tracked: {path}'
    if path.endswith(('.png','.jpg')):continue
    text=(ROOT/path).read_text(encoding='utf-8')
    assert not re.search(r'-----BEGIN (?:RSA |EC |OPENSSH )?PRIVATE KEY-----',text),f'Private key found: {path}'
    assert not re.search(r'gh[pousr]_[A-Za-z0-9]{30,}',text),f'GitHub token pattern: {path}'
data=json.loads((ROOT/'data/synthetic-data.json').read_text())
expected={'departments':5,'users':8,'doctors':10,'patients':150,'enquiries':250,'appointments':180,'follow_ups':300,'communications':500,'notifications':250,'audit_logs':300}
assert {k:len(v) for k,v in data.items()}==expected
for p in data['patients']:
    assert p['email'].endswith('@example.com') and re.fullmatch(r'FAKE-\d{8}',p['phone'])
for a in data['appointments']:
    assert 1<=a['patient_id']<=150 and 1<=a['doctor_id']<=10
    assert data['doctors'][a['doctor_id']-1]['department_id']==a['department_id']
for f in data['follow_ups']:
    assert data['enquiries'][f['enquiry_id']-1]['patient_id']==f['patient_id']
print('Documentation, tracked-file hygiene, credential patterns, synthetic contacts, record counts and seed relationships verified.')
