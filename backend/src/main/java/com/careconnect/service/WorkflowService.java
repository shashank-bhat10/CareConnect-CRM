package com.careconnect.service;

import com.careconnect.entity.*;
import com.careconnect.repository.*;
import com.careconnect.dto.Requests.*;
import com.careconnect.dto.ResourceDto;
import com.careconnect.exception.ApiException;
import com.careconnect.mapper.ResourceMapper;
import jakarta.persistence.criteria.Predicate;
import java.time.*;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service @RequiredArgsConstructor @Transactional
public class WorkflowService {
    private final PatientRepository patients;
    private final UserRepository users;
    private final DepartmentRepository departments;
    private final DoctorRepository doctors;
    private final EnquiryRepository enquiries;
    private final AppointmentRepository appointments;
    private final FollowUpRepository followUps;
    private final CommunicationRepository communications;
    private final AuditLogRepository audits;
    private final PasswordEncoder encoder;

    public User actor() { return (User)SecurityContextHolder.getContext().getAuthentication().getPrincipal(); }
    public <T> T required(JpaRepository<T,Long> repo,Long id) {
        if(id==null) throw new ApiException(400,"Required relationship missing");
        return repo.findById(id).orElseThrow(()->new ApiException(404,"Record not found"));
    }
    public void scope(Long departmentId) {
        User u=actor();
        if((u.role.equals("DOCTOR")||u.role.equals("COORDINATOR")) && !Objects.equals(u.departmentId,departmentId)) throw new ApiException(403,"Record outside your department");
    }
    public void owner(Long userId,Long departmentId) {
        User u=required(users,userId);
        if(!u.active || u.role.equals("MANAGER") || (u.departmentId!=null && !u.departmentId.equals(departmentId))) throw new ApiException(400,"Choose an active staff owner in the department");
    }
    public void audit(String action,String type,Long id) {
        AuditLog a=new AuditLog(); a.userId=actor().id; a.action=action; a.entityType=type; a.entityId=id; a.details="Synthetic CRM workflow event"; audits.save(a);
    }
    public ResourceDto patient(Long id,PatientInput r) {
        Patient p=id==null?new Patient():required(patients,id);
        if(id!=null) scope(p.departmentId); scope(r.departmentId()); required(departments,r.departmentId());
        String email=r.email().toLowerCase(Locale.ROOT);
        if(patients.exists((root,q,cb)->cb.and(cb.or(cb.equal(root.get("email"),email),cb.equal(root.get("phone"),r.phone())),id==null?cb.conjunction():cb.notEqual(root.get("id"),id)))) throw new ApiException(409,"A patient with this email or phone already exists");
        p.fullName=r.fullName().trim(); p.age=r.age(); p.gender=r.gender(); p.phone=r.phone(); p.email=email; p.city=r.city(); p.departmentId=r.departmentId(); p.status=r.status();
        patients.saveAndFlush(p); audit(id==null?"PATIENT_CREATED":"PATIENT_UPDATED","Patient",p.id); return ResourceMapper.dto(p);
    }
    public ResourceDto enquiry(Long id,EnquiryInput r) {
        Enquiry e=id==null?new Enquiry():required(enquiries,id); if(id!=null) scope(e.departmentId);
        String oldStatus=e.status;
        Patient p=required(patients,r.patientId()); scope(p.departmentId); scope(r.departmentId()); required(departments,r.departmentId()); owner(r.assignedUserId(),r.departmentId());
        if(id!=null && !e.patientId.equals(r.patientId())) throw new ApiException(400,"Enquiry patient cannot be changed");
        if(r.status().equals("APPOINTMENT_SCHEDULED") && (id==null || !appointments.exists((root,q,cb)->cb.equal(root.get("enquiryId"),id)))) throw new ApiException(400,"Use conversion to schedule an appointment");
        e.patientId=r.patientId(); e.source=r.source(); e.reason=r.reason(); e.departmentId=r.departmentId(); e.assignedUserId=r.assignedUserId(); e.priority=r.priority(); e.status=r.status(); e.notes=r.notes();
        e.closedAt=Set.of("CLOSED","CANCELLED").contains(e.status)?BaseEntity.now():null;
        enquiries.saveAndFlush(e); audit(id==null?"ENQUIRY_CREATED":!Objects.equals(oldStatus,e.status)?"ENQUIRY_STATUS_CHANGED":"ENQUIRY_UPDATED","Enquiry",e.id); return ResourceMapper.dto(e);
    }
    public ResourceDto appointment(Long id,AppointmentInput r) { return ResourceMapper.dto(saveAppointment(id,r,null)); }
    private Appointment saveAppointment(Long id,AppointmentInput r,Long enquiryId) {
        Appointment a=id==null?new Appointment():required(appointments,id); if(id!=null) scope(a.departmentId);
        boolean rescheduled=id!=null&&!Objects.equals(a.startsAt,r.startsAt());
        Patient p=required(patients,r.patientId()); scope(p.departmentId); scope(r.departmentId());
        Doctor d=required(doctors,r.doctorId()); if(!d.departmentId.equals(r.departmentId())) throw new ApiException(400,"Doctor belongs to another department");
        if(r.startsAt().getMinute()%30!=0 || r.startsAt().getSecond()!=0 || r.startsAt().getNano()!=0) throw new ApiException(400,"Choose a half-hour appointment slot");
        if(!r.status().equals("CANCELLED") && appointments.exists((root,q,cb)->cb.and(cb.equal(root.get("startsAt"),r.startsAt()),cb.notEqual(root.get("status"),"CANCELLED"),cb.or(cb.equal(root.get("doctorId"),r.doctorId()),cb.equal(root.get("patientId"),r.patientId())),id==null?cb.conjunction():cb.notEqual(root.get("id"),id)))) throw new ApiException(409,"Doctor or patient already booked in this slot");
        if(id!=null && !a.patientId.equals(r.patientId())) throw new ApiException(400,"Appointment patient cannot be changed");
        a.patientId=r.patientId(); a.doctorId=r.doctorId(); a.departmentId=r.departmentId(); a.startsAt=r.startsAt(); a.type=r.type(); a.status=r.status(); a.notes=r.notes(); if(enquiryId!=null) a.enquiryId=enquiryId;
        appointments.saveAndFlush(a); audit(id==null?"APPOINTMENT_CREATED":r.status().equals("CANCELLED")?"APPOINTMENT_CANCELLED":rescheduled?"APPOINTMENT_RESCHEDULED":"APPOINTMENT_UPDATED","Appointment",a.id); return a;
    }
    public ResourceDto convert(Long id,AppointmentInput r) {
        // The unique enquiry_id constraint prevents concurrent duplicate conversions.
        Enquiry e=required(enquiries,id); scope(e.departmentId);
        if(Set.of("CLOSED","CANCELLED","APPOINTMENT_SCHEDULED").contains(e.status)) throw new ApiException(409,"Enquiry is not eligible for conversion");
        if(!e.patientId.equals(r.patientId()) || !e.departmentId.equals(r.departmentId())) throw new ApiException(400,"Conversion must preserve enquiry patient and department");
        if(!Set.of("SCHEDULED","CONFIRMED").contains(r.status())) throw new ApiException(400,"Conversion requires a scheduled or confirmed appointment");
        Appointment a=saveAppointment(null,r,id); e.status="APPOINTMENT_SCHEDULED"; enquiries.save(e); audit("ENQUIRY_CONVERTED","Enquiry",id); return ResourceMapper.dto(a);
    }
    public void cancel(Long id) {
        Appointment a=required(appointments,id); scope(a.departmentId); a.status="CANCELLED"; appointments.saveAndFlush(a); audit("APPOINTMENT_CANCELLED","Appointment",id);
    }
    public ResourceDto followUp(Long id,FollowUpInput r) {
        FollowUp f=id==null?new FollowUp():required(followUps,id);
        if(id!=null) scope(required(patients,f.patientId).departmentId);
        Patient p=required(patients,r.patientId()); scope(p.departmentId); owner(r.assignedUserId(),p.departmentId);
        if(r.enquiryId()==null && r.appointmentId()==null) throw new ApiException(400,"An enquiry or appointment is required");
        if(r.enquiryId()!=null && !required(enquiries,r.enquiryId()).patientId.equals(p.id)) throw new ApiException(400,"Enquiry belongs to another patient");
        if(r.appointmentId()!=null && !required(appointments,r.appointmentId()).patientId.equals(p.id)) throw new ApiException(400,"Appointment belongs to another patient");
        f.patientId=p.id; f.enquiryId=r.enquiryId(); f.appointmentId=r.appointmentId(); f.assignedUserId=r.assignedUserId(); f.dueAt=r.dueAt(); f.communicationType=r.communicationType(); f.status=r.status(); f.notes=r.notes(); f.completedAt=r.status().equals("COMPLETED")?(f.completedAt==null?BaseEntity.now():f.completedAt):null;
        followUps.saveAndFlush(f); audit(r.status().equals("COMPLETED")?"FOLLOW_UP_COMPLETED":"FOLLOW_UP_SAVED","FollowUp",f.id); return ResourceMapper.dto(f);
    }
    public ResourceDto communication(CommunicationInput r) {
        Patient p=required(patients,r.patientId()); scope(p.departmentId);
        Communication c=new Communication(); c.patientId=p.id; c.userId=actor().id; c.type=r.type(); c.notes=r.notes(); communications.saveAndFlush(c); audit("COMMUNICATION_RECORDED","Patient",p.id); return ResourceMapper.dto(c);
    }
    public ResourceDto user(Long id,UserInput r) {
        User u=id==null?new User():required(users,id);
        if(id!=null && id.equals(actor().id) && (!r.role().equals("ADMIN") || !r.active())) throw new ApiException(400,"Cannot remove your own administrator access");
        if(Set.of("DOCTOR","COORDINATOR").contains(r.role()) && r.departmentId()==null) throw new ApiException(400,"Department required for this role");
        if(r.departmentId()!=null) required(departments,r.departmentId());
        if(id==null && r.password()==null) throw new ApiException(400,"Password required for a new user");
        u.fullName=r.fullName(); u.email=r.email().toLowerCase(Locale.ROOT); u.role=r.role(); u.departmentId=r.departmentId(); u.active=r.active(); if(r.password()!=null) u.passwordHash=encoder.encode(r.password());
        users.saveAndFlush(u); audit(id==null?"USER_CREATED":"USER_ROLE_UPDATED","User",u.id); return ResourceMapper.dto(u);
    }
    public <T extends BaseEntity> Page<ResourceDto> list(JpaSpecificationExecutor<T> repo, Class<T> type, Map<String,String> params) {
        int page=Integer.parseInt(params.getOrDefault("page","0")), size=Integer.parseInt(params.getOrDefault("size","20"));
        if(page<0 || size<1 || size>100) throw new ApiException(400,"Page must be nonnegative and size between 1 and 100");
        Set<String> fields=new HashSet<>(Set.of("id","createdAt","updatedAt")); for(var f:type.getFields()) fields.add(f.getName());
        String sort=params.getOrDefault("sort","id"); if(!fields.contains(sort) || sort.equals("passwordHash")) throw new ApiException(400,"Unsupported sort field");
        return repo.findAll((root,q,cb)->{
            List<Predicate> predicates=new ArrayList<>();
            for(String key:List.of("status","departmentId","patientId","assignedUserId","doctorId")) if(params.containsKey(key) && fields.contains(key)) predicates.add(cb.equal(root.get(key),key.endsWith("Id")?Long.valueOf(params.get(key)):params.get(key)));
            if(params.containsKey("search")) {
                String term="%"+params.get("search").toLowerCase(Locale.ROOT)+"%";
                var searchable=List.of("fullName","email","phone","reason","notes").stream().filter(fields::contains).map(f->cb.like(cb.lower(root.get(f)),term)).toArray(Predicate[]::new);
                predicates.add(cb.or(searchable));
            }
            if(type==FollowUp.class) {
                if("true".equals(params.get("overdue"))) predicates.add(cb.and(cb.equal(root.get("status"),"PENDING"),cb.lessThan(root.get("dueAt"),BaseEntity.now())));
                if("true".equals(params.get("today"))) predicates.add(cb.and(cb.greaterThanOrEqualTo(root.get("dueAt"),BaseEntity.now().toLocalDate().atStartOfDay()),cb.lessThan(root.get("dueAt"),BaseEntity.now().toLocalDate().plusDays(1).atStartOfDay())));
            }
            if(type==Appointment.class) {
                if(params.containsKey("from")) predicates.add(cb.greaterThanOrEqualTo(root.get("startsAt"),LocalDate.parse(params.get("from")).atStartOfDay()));
                if(params.containsKey("to")) predicates.add(cb.lessThan(root.get("startsAt"),LocalDate.parse(params.get("to")).plusDays(1).atStartOfDay()));
            }
            User u=actor(); if(Set.of("DOCTOR","COORDINATOR").contains(u.role)) {
                if(fields.contains("departmentId")) predicates.add(cb.equal(root.get("departmentId"),u.departmentId));
                else if(fields.contains("patientId")) { var sub=q.subquery(Long.class); var p=sub.from(Patient.class); sub.select(p.get("id")).where(cb.equal(p.get("departmentId"),u.departmentId)); predicates.add(root.get("patientId").in(sub)); }
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        },PageRequest.of(page,size,Sort.by("desc".equals(params.get("direction"))?Sort.Direction.DESC:Sort.Direction.ASC,sort))).map(ResourceMapper::dto);
    }
}
