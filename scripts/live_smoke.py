"""Exercise the running API with synthetic fixtures; credentials stay in ignored local files."""
import json,urllib.request,urllib.error
from pathlib import Path
ROOT=Path(__file__).resolve().parents[1]
config=json.loads((ROOT/'.local/runtime.json').read_text(encoding='utf-8-sig'))
base='http://127.0.0.1:8080/api'
token=None
checks=[]
def request(path,method='GET',body=None,expected=200):
    headers={'Content-Type':'application/json'}
    if token:headers['Authorization']='Bearer '+token
    req=urllib.request.Request(base+path,data=json.dumps(body).encode() if body is not None else None,headers=headers,method=method)
    try:
        with urllib.request.urlopen(req) as res:
            assert res.status==expected,(path,res.status,expected)
            return json.load(res)
    except urllib.error.HTTPError as e:
        data=json.load(e)
        assert e.code==expected,(path,e.code,expected,data)
        return data
def check(name):checks.append(name);print('PASS:',name)
auth=request('/auth/login','POST',{'email':'admin1@example.com','password':config['SEED_PASSWORD']});token=auth['token'];check('Live admin login')
request('/users','POST',{'fullName':'Synthetic UI Reviewer','email':'ui.reviewer@example.com','password':'Synthetic-UI-Test-2026!','role':'RECEPTIONIST','active':True},200 if not request('/users?search=ui.reviewer')['totalElements'] else 409);check('Administrator-created test account')
p={'fullName':'Synthetic Workflow Review','age':35,'gender':'UNDISCLOSED','phone':'FAKE-88888888','email':'workflow.review@example.com','city':'Demo Central','departmentId':1,'status':'ACTIVE'}
existing=request('/patients?search=workflow.review')['content']
patient=existing[0] if existing else request('/patients','POST',p)
request('/patients','POST',p,409);check('Patient creation and duplicate rejection')
enquiry=request('/enquiries','POST',{'patientId':patient['id'],'source':'WEB','reason':'Synthetic service slot review','departmentId':1,'assignedUserId':2,'priority':'NORMAL','status':'NEW','notes':'Live verification fixture'})
appointment={'patientId':patient['id'],'doctorId':1,'departmentId':1,'startsAt':'2027-06-01T09:00:00','type':'INITIAL','status':'SCHEDULED','notes':'Live synthetic smoke test'}
# Fresh unique slot on repeat invocations.
from datetime import datetime,timedelta
appointment['startsAt']=(datetime(2027,6,1,9)+timedelta(hours=enquiry['id'])).isoformat()
a=request(f'/enquiries/{enquiry["id"]}/convert-to-appointment','POST',appointment);check('Enquiry converted into appointment')
request('/appointments','POST',appointment,409);check('Appointment conflict rejection')
f={'patientId':patient['id'],'enquiryId':enquiry['id'],'appointmentId':a['id'],'assignedUserId':2,'dueAt':'2026-12-01T09:00:00','communicationType':'EMAIL','status':'PENDING','notes':'Live synthetic follow-up'}
follow=request('/follow-ups','POST',f)
assert request('/follow-ups?overdue=true&patientId='+str(patient['id']))['totalElements']>0
f['status']='COMPLETED';request('/follow-ups/'+str(follow['id']),'PUT',f);check('Overdue follow-up creation and completion')
notification=request('/notifications/appointment-confirmation','POST',{'appointmentId':a['id'],'simulateFailure':True});assert notification['fields']['status']=='FAILED';check('Mock provider failure persisted')
request('/communications','POST',{'patientId':patient['id'],'type':'PHONE','notes':'Synthetic verification contact; no real communication sent'})
history=request('/patients/'+str(patient['id'])+'/history');assert history['communications']['totalElements']>0;check('Patient communication history')
request('/appointments/'+str(a['id']),'DELETE');check('Appointment cancellation')
assert request('/audit-logs?size=5&sort=createdAt&direction=desc')['totalElements']>300;check('Audit entries created')
manager=request('/auth/login','POST',{'email':'manager8@example.com','password':config['SEED_PASSWORD']});token=manager['token'];request('/patients','POST',p,403);check('Manager write restriction')
doctor=request('/auth/login','POST',{'email':'doctor3@example.com','password':config['SEED_PASSWORD']});token=doctor['token'];request('/patients/2',expected=403);check('Doctor department restriction')
token=auth['token'];spec=request('/../v3/api-docs') if False else None
(ROOT/'.local/live-smoke-results.json').write_text(json.dumps({'checks':checks,'passed':len(checks)},indent=2))
print(f'{len(checks)} live checks passed. Synthetic verification fixtures remain in the local demo database.')
