# Data dictionary

All records are synthetic. IDs are generated bigint primary keys. All timestamps use Asia/Kolkata local time; deployments must use this convention.


## departments

| Field | SQL type and constraints | Purpose / relationship |
|---|---|---|
| id | bigint primary key | Stable generated identifier |
| name | varchar(100) not null unique | Department name |
| created_at | timestamp not null | Creation time |
| updated_at | timestamp not null | Last mutation time |

## users

| Field | SQL type and constraints | Purpose / relationship |
|---|---|---|
| id | bigint primary key | Stable generated identifier |
| full_name | varchar(120) not null | Synthetic staff display name |
| email | varchar(180) not null unique | Login identifier |
| password_hash | varchar(255) not null | BCrypt password hash; never returned |
| role | varchar(30) not null check (role in ('ADMIN','RECEPTIONIST','DOCTOR','COORDINATOR','MANAGER')) | Permission role |
| department_id | bigint references departments(id) | Optional department scope |
| active | boolean not null default true | Account enabled |
| created_at | timestamp not null | Creation time |
| updated_at | timestamp not null | Last mutation time |

## doctors

| Field | SQL type and constraints | Purpose / relationship |
|---|---|---|
| id | bigint primary key | Stable generated identifier |
| full_name | varchar(120) not null | Synthetic consultant name |
| department_id | bigint not null references departments(id) | Owning department |
| user_id | bigint references users(id) unique | Optional authenticated consultant |
| created_at | timestamp not null | Creation time |
| updated_at | timestamp not null | Last mutation time |

## patients

| Field | SQL type and constraints | Purpose / relationship |
|---|---|---|
| id | bigint primary key | Stable generated identifier |
| full_name | varchar(120) not null | Synthetic patient name |
| age | integer not null check (age between 0 and 120) | Age in years |
| gender | varchar(20) not null check (gender in ('FEMALE','MALE','OTHER','UNDISCLOSED')) | Self-described gender |
| phone | varchar(40) not null unique | Fictional contact identifier |
| email | varchar(180) not null unique | Reserved example.com address |
| city | varchar(100) not null | Fictional city |
| department_id | bigint not null references departments(id) | Assigned department |
| status | varchar(30) not null check (status in ('ACTIVE','INACTIVE')) | Patient service status |
| created_at | timestamp not null | Creation time |
| updated_at | timestamp not null | Last mutation time |

## enquiries

| Field | SQL type and constraints | Purpose / relationship |
|---|---|---|
| id | bigint primary key | Stable generated identifier |
| patient_id | bigint not null references patients(id) | Existing patient |
| source | varchar(30) not null check (source in ('PHONE','WEB','WALK_IN','EMAIL','REFERRAL')) | Acquisition channel |
| reason | varchar(1000) not null | Service coordination reason; no clinical advice |
| department_id | bigint not null references departments(id) | Preferred department |
| assigned_user_id | bigint not null references users(id) | Staff owner |
| priority | varchar(20) not null check (priority in ('LOW','NORMAL','HIGH')) | Service priority |
| status | varchar(40) not null check (status in ('NEW','CONTACTED','QUALIFIED','APPOINTMENT_SCHEDULED','CLOSED','CANCELLED')) | Workflow stage |
| notes | varchar(2000) | Staff notes |
| closed_at | timestamp | Closure timestamp |
| created_at | timestamp not null | Creation time |
| updated_at | timestamp not null | Last mutation time |

## appointments

| Field | SQL type and constraints | Purpose / relationship |
|---|---|---|
| id | bigint primary key | Stable generated identifier |
| patient_id | bigint not null references patients(id) | Patient attending |
| doctor_id | bigint not null references doctors(id) | Assigned consultant |
| department_id | bigint not null references departments(id) | Must match doctor department |
| enquiry_id | bigint references enquiries(id) unique | Origin enquiry if converted |
| starts_at | timestamp not null | Start in Asia/Kolkata local time, 30 minute fixed slot |
| type | varchar(30) not null check (type in ('INITIAL','FOLLOW_UP')) | Visit category |
| status | varchar(30) not null check (status in ('SCHEDULED','CONFIRMED','COMPLETED','CANCELLED','MISSED')) | Appointment lifecycle |
| notes | varchar(2000) | Coordination notes |
| created_at | timestamp not null | Creation time |
| updated_at | timestamp not null | Last mutation time |

## follow_ups

| Field | SQL type and constraints | Purpose / relationship |
|---|---|---|
| id | bigint primary key | Stable generated identifier |
| patient_id | bigint not null references patients(id) | Related patient |
| enquiry_id | bigint references enquiries(id) | Related enquiry; at least one parent required |
| appointment_id | bigint references appointments(id) | Related appointment |
| assigned_user_id | bigint not null references users(id) | Responsible staff |
| due_at | timestamp not null | Due time in Asia/Kolkata |
| communication_type | varchar(20) not null check (communication_type in ('PHONE','EMAIL','IN_PERSON','SMS')) | Planned channel |
| status | varchar(20) not null check (status in ('PENDING','COMPLETED','CANCELLED')) | Task state |
| notes | varchar(2000) | Follow-up notes |
| completed_at | timestamp | Set on completion |
| created_at | timestamp not null | Creation time |
| updated_at | timestamp not null | Last mutation time |

## communications

| Field | SQL type and constraints | Purpose / relationship |
|---|---|---|
| id | bigint primary key | Stable generated identifier |
| patient_id | bigint not null references patients(id) | Patient contacted |
| user_id | bigint not null references users(id) | Staff author |
| type | varchar(20) not null check (type in ('PHONE','EMAIL','IN_PERSON','SMS')) | Channel |
| notes | varchar(2000) not null | Service communication summary |
| created_at | timestamp not null | Creation time |
| updated_at | timestamp not null | Last mutation time |

## notifications

| Field | SQL type and constraints | Purpose / relationship |
|---|---|---|
| id | bigint primary key | Stable generated identifier |
| recipient | varchar(180) not null | Synthetic destination |
| type | varchar(40) not null check (type in ('APPOINTMENT_CONFIRMATION','FOLLOW_UP_REMINDER')) | Notification purpose |
| appointment_id | bigint references appointments(id) | Related appointment |
| follow_up_id | bigint references follow_ups(id) | Related follow-up |
| status | varchar(20) not null check (status in ('SENT','FAILED')) | Delivery simulation result |
| provider | varchar(50) not null | Provider identifier |
| error_message | varchar(500) | Sanitized provider failure |
| created_at | timestamp not null | Creation time |
| updated_at | timestamp not null | Last mutation time |

## audit_logs

| Field | SQL type and constraints | Purpose / relationship |
|---|---|---|
| id | bigint primary key | Stable generated identifier |
| user_id | bigint not null references users(id) | Acting staff member |
| action | varchar(80) not null | Recorded workflow action |
| entity_type | varchar(40) not null | Target resource type |
| entity_id | bigint not null | Target identifier; polymorphic application reference |
| details | varchar(1000) | Non-sensitive event summary |
| created_at | timestamp not null | Creation time |
| updated_at | timestamp not null | Last mutation time |
