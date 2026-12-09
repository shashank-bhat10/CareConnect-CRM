package com.careconnect.controller;

import com.careconnect.entity.*;
import com.careconnect.repository.*;
import com.careconnect.service.*;
import com.careconnect.security.SecurityConfig;
import com.careconnect.dto.Requests.*;
import com.careconnect.dto.ResourceDto;
import com.careconnect.mapper.ResourceMapper;
import com.careconnect.exception.ApiException;
import jakarta.validation.Valid;
import javax.crypto.SecretKey;
import lombok.RequiredArgsConstructor;
import java.util.*;
import org.springframework.data.domain.Page;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api") @RequiredArgsConstructor
public class ApiController {
    private final WorkflowService workflows;
    private final NotificationService notificationService;
    private final PatientRepository patients;
    private final EnquiryRepository enquiries;
    private final AppointmentRepository appointments;
    private final FollowUpRepository followUps;
    private final UserRepository users;
    private final DepartmentRepository departments;
    private final DoctorRepository doctors;
    private final AuditLogRepository audits;
    private final CommunicationRepository communications;
    private final NotificationRepository notifications;
    private final DashboardService dashboard;
    private final PasswordEncoder encoder;
    private final SecretKey key;
    private final org.springframework.jdbc.core.JdbcTemplate jdbc;

    @GetMapping("/health") public Map<String,String> health() {
        try { jdbc.queryForObject("SELECT 1",Integer.class); }
        catch(org.springframework.dao.DataAccessException ex) { throw new ApiException(503,"Database unavailable"); }
        return Map.of("status","UP","database","UP","data","SYNTHETIC_ONLY");
    }
    @PostMapping("/auth/login") public Map<String,Object> login(@Valid @RequestBody Login r) {
        User u=users.findOne((root,q,cb)->cb.equal(root.get("email"),r.email().toLowerCase(Locale.ROOT))).filter(x->x.active).orElseThrow(()->new ApiException(401,"Invalid credentials"));
        if(!encoder.matches(r.password(),u.passwordHash)) throw new ApiException(401,"Invalid credentials");
        return Map.of("token",SecurityConfig.token(u,key),"expiresIn",3600,"user",ResourceMapper.dto(u));
    }
    @GetMapping("/users/me") public ResourceDto me() { return ResourceMapper.dto(workflows.actor()); }
    @GetMapping("/users") public Page<ResourceDto> users(@RequestParam Map<String,String> p) { return workflows.list(users,User.class,p); }
    @PostMapping("/users") public ResourceDto user(@Valid @RequestBody UserInput r) { return workflows.user(null,r); }
    @PutMapping("/users/{id}") public ResourceDto user(@PathVariable Long id,@Valid @RequestBody UserInput r) { return workflows.user(id,r); }
    @GetMapping("/staff") public List<Map<String,Object>> staff() {
        User actor=workflows.actor(); return users.findAll().stream().filter(u->u.active&&!u.role.equals("MANAGER")&&(!Set.of("DOCTOR","COORDINATOR").contains(actor.role)||u.departmentId==null||u.departmentId.equals(actor.departmentId)))
            .map(u->{ Map<String,Object> m=new LinkedHashMap<>(); m.put("id",u.id);m.put("fullName",u.fullName);m.put("departmentId",u.departmentId);return m;}).toList();
    }
    @GetMapping("/departments") public List<ResourceDto> departments() { return departments.findAll().stream().map(ResourceMapper::dto).toList(); }
    @GetMapping("/doctors") public Page<ResourceDto> doctors(@RequestParam Map<String,String> p) { return workflows.list(doctors,Doctor.class,p); }
    @GetMapping("/patients") public Page<ResourceDto> patients(@RequestParam Map<String,String> p) { return workflows.list(patients,Patient.class,p); }
    @GetMapping("/patients/{id}") public ResourceDto patient(@PathVariable Long id) { Patient p=workflows.required(patients,id); workflows.scope(p.departmentId); return ResourceMapper.dto(p); }
    @PostMapping("/patients") public ResourceDto patient(@Valid @RequestBody PatientInput r) { return workflows.patient(null,r); }
    @PutMapping("/patients/{id}") public ResourceDto patient(@PathVariable Long id,@Valid @RequestBody PatientInput r) { return workflows.patient(id,r); }
    @GetMapping("/patients/{id}/history") public Map<String,Object> history(@PathVariable Long id) {
        patient(id); Map<String,String> filter=Map.of("patientId",id.toString(),"size","100","sort","createdAt","direction","desc");
        return Map.of("enquiries",workflows.list(enquiries,Enquiry.class,filter),"appointments",workflows.list(appointments,Appointment.class,filter),"followUps",workflows.list(followUps,FollowUp.class,filter),"communications",workflows.list(communications,Communication.class,filter));
    }
    @GetMapping("/enquiries") public Page<ResourceDto> enquiries(@RequestParam Map<String,String> p) { return workflows.list(enquiries,Enquiry.class,p); }
    @GetMapping("/enquiries/{id}") public ResourceDto enquiry(@PathVariable Long id) { Enquiry e=workflows.required(enquiries,id); workflows.scope(e.departmentId); return ResourceMapper.dto(e); }
    @PostMapping("/enquiries") public ResourceDto enquiry(@Valid @RequestBody EnquiryInput r) { return workflows.enquiry(null,r); }
    @PutMapping("/enquiries/{id}") public ResourceDto enquiry(@PathVariable Long id,@Valid @RequestBody EnquiryInput r) { return workflows.enquiry(id,r); }
    @PostMapping("/enquiries/{id}/convert-to-appointment") public ResourceDto convert(@PathVariable Long id,@Valid @RequestBody AppointmentInput r) { return workflows.convert(id,r); }
    @GetMapping("/appointments") public Page<ResourceDto> appointments(@RequestParam Map<String,String> p) { return workflows.list(appointments,Appointment.class,p); }
    @PostMapping("/appointments") public ResourceDto appointment(@Valid @RequestBody AppointmentInput r) { return workflows.appointment(null,r); }
    @PutMapping("/appointments/{id}") public ResourceDto appointment(@PathVariable Long id,@Valid @RequestBody AppointmentInput r) { return workflows.appointment(id,r); }
    @DeleteMapping("/appointments/{id}") public Map<String,String> cancel(@PathVariable Long id) { workflows.cancel(id); return Map.of("status","CANCELLED"); }
    @GetMapping("/follow-ups") public Page<ResourceDto> followUps(@RequestParam Map<String,String> p) { return workflows.list(followUps,FollowUp.class,p); }
    @PostMapping("/follow-ups") public ResourceDto followUp(@Valid @RequestBody FollowUpInput r) { return workflows.followUp(null,r); }
    @PutMapping("/follow-ups/{id}") public ResourceDto followUp(@PathVariable Long id,@Valid @RequestBody FollowUpInput r) { return workflows.followUp(id,r); }
    @GetMapping("/communications") public Page<ResourceDto> communications(@RequestParam Map<String,String> p) { return workflows.list(communications,Communication.class,p); }
    @PostMapping("/communications") public ResourceDto communication(@Valid @RequestBody CommunicationInput r) { return workflows.communication(r); }
    @GetMapping("/audit-logs") public Page<ResourceDto> audits(@RequestParam Map<String,String> p) { return workflows.list(audits,AuditLog.class,p); }
    @GetMapping("/notifications") public Page<ResourceDto> notifications(@RequestParam Map<String,String> p) {
        if(Set.of("DOCTOR","COORDINATOR").contains(workflows.actor().role)) throw new ApiException(403,"Notification registry is restricted to reception, managers and administrators");
        return workflows.list(notifications,Notification.class,p);
    }
    @PostMapping("/notifications/appointment-confirmation") public ResourceDto notify(@Valid @RequestBody NotificationInput r) { return notificationService.send(r.appointmentId(),null,r.simulateFailure()); }
    @PostMapping("/notifications/follow-up-reminder") public ResourceDto remind(@Valid @RequestBody ReminderInput r) { return notificationService.send(null,r.followUpId(),r.simulateFailure()); }
    @GetMapping("/dashboard/summary") public Map<String,Object> dashboard() { return dashboard.summary(); }
}
