"""Repository scaffolding utility. Run from repository root; generated files are committed."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
JAVA = ROOT / 'backend/src/main/java/com/careconnect'
def write(path, text):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(text, encoding='utf-8')

# Java property, Java type, SQL declaration, field description
models = {
'Department': ('departments', [('name','String','varchar(100) not null unique','Department name')]),
'User': ('users', [('fullName','String','varchar(120) not null','Synthetic staff display name'),('email','String','varchar(180) not null unique','Login identifier'),('passwordHash','String','varchar(255) not null','BCrypt password hash; never returned'),('role','String',"varchar(30) not null check (role in ('ADMIN','RECEPTIONIST','DOCTOR','COORDINATOR','MANAGER'))",'Permission role'),('departmentId','Long','bigint references departments(id)','Optional department scope'),('active','Boolean','boolean not null default true','Account enabled')]),
'Doctor': ('doctors',[('fullName','String','varchar(120) not null','Synthetic consultant name'),('departmentId','Long','bigint not null references departments(id)','Owning department'),('userId','Long','bigint references users(id) unique','Optional authenticated consultant')]),
'Patient': ('patients',[('fullName','String','varchar(120) not null','Synthetic patient name'),('age','Integer','integer not null check (age between 0 and 120)','Age in years'),('gender','String',"varchar(20) not null check (gender in ('FEMALE','MALE','OTHER','UNDISCLOSED'))",'Self-described gender'),('phone','String','varchar(40) not null unique','Fictional contact identifier'),('email','String','varchar(180) not null unique','Reserved example.com address'),('city','String','varchar(100) not null','Fictional city'),('departmentId','Long','bigint not null references departments(id)','Assigned department'),('status','String',"varchar(30) not null check (status in ('ACTIVE','INACTIVE'))",'Patient service status')]),
'Enquiry': ('enquiries',[('patientId','Long','bigint not null references patients(id)','Existing patient'),('source','String',"varchar(30) not null check (source in ('PHONE','WEB','WALK_IN','EMAIL','REFERRAL'))",'Acquisition channel'),('reason','String','varchar(1000) not null','Service coordination reason; no clinical advice'),('departmentId','Long','bigint not null references departments(id)','Preferred department'),('assignedUserId','Long','bigint not null references users(id)','Staff owner'),('priority','String',"varchar(20) not null check (priority in ('LOW','NORMAL','HIGH'))",'Service priority'),('status','String',"varchar(40) not null check (status in ('NEW','CONTACTED','QUALIFIED','APPOINTMENT_SCHEDULED','CLOSED','CANCELLED'))",'Workflow stage'),('notes','String','varchar(2000)','Staff notes'),('closedAt','LocalDateTime','timestamp','Closure timestamp')]),
'Appointment': ('appointments',[('patientId','Long','bigint not null references patients(id)','Patient attending'),('doctorId','Long','bigint not null references doctors(id)','Assigned consultant'),('departmentId','Long','bigint not null references departments(id)','Must match doctor department'),('enquiryId','Long','bigint references enquiries(id) unique','Origin enquiry if converted'),('startsAt','LocalDateTime','timestamp not null','Start in Asia/Kolkata local time, 30 minute fixed slot'),('type','String',"varchar(30) not null check (type in ('INITIAL','FOLLOW_UP'))",'Visit category'),('status','String',"varchar(30) not null check (status in ('SCHEDULED','CONFIRMED','COMPLETED','CANCELLED','MISSED'))",'Appointment lifecycle'),('notes','String','varchar(2000)','Coordination notes')]),
'FollowUp': ('follow_ups',[('patientId','Long','bigint not null references patients(id)','Related patient'),('enquiryId','Long','bigint references enquiries(id)','Related enquiry; at least one parent required'),('appointmentId','Long','bigint references appointments(id)','Related appointment'),('assignedUserId','Long','bigint not null references users(id)','Responsible staff'),('dueAt','LocalDateTime','timestamp not null','Due time in Asia/Kolkata'),('communicationType','String',"varchar(20) not null check (communication_type in ('PHONE','EMAIL','IN_PERSON','SMS'))",'Planned channel'),('status','String',"varchar(20) not null check (status in ('PENDING','COMPLETED','CANCELLED'))",'Task state'),('notes','String','varchar(2000)','Follow-up notes'),('completedAt','LocalDateTime','timestamp','Set on completion')]),
'Communication': ('communications',[('patientId','Long','bigint not null references patients(id)','Patient contacted'),('userId','Long','bigint not null references users(id)','Staff author'),('type','String',"varchar(20) not null check (type in ('PHONE','EMAIL','IN_PERSON','SMS'))",'Channel'),('notes','String','varchar(2000) not null','Service communication summary')]),
'Notification': ('notifications',[('recipient','String','varchar(180) not null','Synthetic destination'),('type','String',"varchar(40) not null check (type in ('APPOINTMENT_CONFIRMATION','FOLLOW_UP_REMINDER'))",'Notification purpose'),('appointmentId','Long','bigint references appointments(id)','Related appointment'),('followUpId','Long','bigint references follow_ups(id)','Related follow-up'),('status','String',"varchar(20) not null check (status in ('SENT','FAILED'))",'Delivery simulation result'),('provider','String','varchar(50) not null','Provider identifier'),('errorMessage','String','varchar(500)','Sanitized provider failure')]),
'AuditLog': ('audit_logs',[('userId','Long','bigint not null references users(id)','Acting staff member'),('action','String','varchar(80) not null','Recorded workflow action'),('entityType','String','varchar(40) not null','Target resource type'),('entityId','Long','bigint not null','Target identifier; polymorphic application reference'),('details','String','varchar(1000)','Non-sensitive event summary')])
}
import re
def snake(s): return re.sub(r'(?<!^)(?=[A-Z])', '_', s).lower()
schema=[]
dictionary=['# Data dictionary\n','All records are synthetic. IDs are generated bigint primary keys. All timestamps use Asia/Kolkata local time; deployments must use this convention.\n']
for name,(table,fields) in models.items():
    cols=['id bigint generated by default as identity primary key']+[f'{snake(n)} {sql}' for n,t,sql,d in fields]+['created_at timestamp not null default localtimestamp','updated_at timestamp not null default localtimestamp']
    if name=='FollowUp': cols += ['check (enquiry_id is not null or appointment_id is not null)', "check ((status = 'COMPLETED') = (completed_at is not null))"]
    schema.append('create table '+table+' (\n  '+',\n  '.join(cols)+'\n);')
    props='\n'.join(f'    public {t} {n};' for n,t,sql,d in fields)
    write(JAVA/f'entity/{name}.java', f'''package com.careconnect.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="{table}")
public class {name} extends BaseEntity {{
{props}
}}
''')
    write(JAVA/f'repository/{name}Repository.java',f'''package com.careconnect.repository;
import com.careconnect.entity.{name};
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
public interface {name}Repository extends JpaRepository<{name}, Long>, JpaSpecificationExecutor<{name}> {{}}
''')
    dictionary += [f'\n## {table}\n', '| Field | SQL type and constraints | Purpose / relationship |\n|---|---|---|', '| id | bigint primary key | Stable generated identifier |']
    dictionary += [f'| {snake(n)} | {sql} | {d} |' for n,t,sql,d in fields]
    dictionary += ['| created_at | timestamp not null | Creation time |','| updated_at | timestamp not null | Last mutation time |']
schema += ["create unique index appointment_doctor_slot on appointments(doctor_id, starts_at) where status <> 'CANCELLED';", "create unique index appointment_patient_slot on appointments(patient_id, starts_at) where status <> 'CANCELLED';"]
for table,columns in [('patients','department_id, status'),('enquiries','department_id, status'),('enquiries','assigned_user_id'),('appointments','starts_at, status'),('follow_ups','assigned_user_id, due_at'),('communications','patient_id'),('audit_logs','created_at'),('notifications','appointment_id')]:
    schema += [f'create index idx_{table}_{columns.split(",")[0]} on {table}({columns});']
# Doctor/appointment department consistency is also enforced at the database boundary.
schema += ['alter table doctors add constraint doctor_department_pair unique(id, department_id);','alter table appointments add constraint appointment_department_match foreign key(doctor_id, department_id) references doctors(id, department_id);', 'alter table enquiries add constraint enquiry_patient_pair unique(id, patient_id);','alter table appointments add constraint appointment_patient_pair unique(id, patient_id);','alter table follow_ups add constraint followup_enquiry_patient foreign key(enquiry_id, patient_id) references enquiries(id, patient_id);','alter table follow_ups add constraint followup_appointment_patient foreign key(appointment_id, patient_id) references appointments(id, patient_id);',"alter table appointments add constraint half_hour_slot check (extract(minute from starts_at) in (0,30) and extract(second from starts_at) = 0);"]
write(ROOT/'backend/src/main/resources/db/migration/V1__schema.sql','\n\n'.join(schema)+'\n')
write(ROOT/'DATA_DICTIONARY.md','\n'.join(dictionary)+'\n')

mapper=['package com.careconnect.mapper;','import com.careconnect.entity.*;','import com.careconnect.dto.ResourceDto;','import java.util.*;','public class ResourceMapper {','public static ResourceDto dto(BaseEntity entity) {','Map<String,Object> f=new LinkedHashMap<>();','f.put("createdAt",entity.createdAt); f.put("updatedAt",entity.updatedAt);']
for name,(table,fields) in models.items():
    mapper += [f'if(entity instanceof {name} x) {{']+[f'f.put("{n}",x.{n});' for n,t,s,d in fields if n!='passwordHash']+['}']
mapper += ['return new ResourceDto(entity.id,f);','}','}']
write(JAVA/'mapper/ResourceMapper.java','\n'.join(mapper)+'\n')

if __name__ == '__main__': print('Generated entity/repository classes, migration, and complete field dictionary.')
