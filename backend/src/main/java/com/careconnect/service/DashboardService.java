package com.careconnect.service;
import com.careconnect.entity.*;
import com.careconnect.repository.*;
import java.util.*;
import java.util.stream.Collectors;
import java.time.format.DateTimeFormatter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service @RequiredArgsConstructor
public class DashboardService {
    private final PatientRepository patients;
    private final EnquiryRepository enquiries;
    private final AppointmentRepository appointments;
    private final FollowUpRepository followUps;
    private final DepartmentRepository departments;
    private final CommunicationRepository communications;
    private final WorkflowService workflows;
    @Transactional(readOnly=true) public Map<String,Object> summary() {
        User u=workflows.actor(); boolean scoped=Set.of("DOCTOR","COORDINATOR").contains(u.role);
        var ps=patients.findAll().stream().filter(p->!scoped||Objects.equals(p.departmentId,u.departmentId)).toList();
        Set<Long> ids=ps.stream().map(p->p.id).collect(Collectors.toSet());
        var es=enquiries.findAll().stream().filter(e->!scoped||Objects.equals(e.departmentId,u.departmentId)).toList();
        var as=appointments.findAll().stream().filter(a->!scoped||Objects.equals(a.departmentId,u.departmentId)).toList();
        var fs=followUps.findAll().stream().filter(f->ids.contains(f.patientId)).toList();
        Map<String,Long> byDepartment=new LinkedHashMap<>(); departments.findAll().stream().filter(d->!scoped||d.id.equals(u.departmentId)).forEach(d->byDepartment.put(d.name,es.stream().filter(e->e.departmentId.equals(d.id)).count()));
        Map<String,Object> result=new LinkedHashMap<>();
        result.put("activePatients",ps.stream().filter(p->p.status.equals("ACTIVE")).count());
        result.put("newEnquiries",es.stream().filter(e->e.status.equals("NEW")).count());
        result.put("scheduledAppointments",as.stream().filter(a->Set.of("SCHEDULED","CONFIRMED").contains(a.status)).count());
        result.put("completedAppointments",as.stream().filter(a->a.status.equals("COMPLETED")).count());
        result.put("missedAppointments",as.stream().filter(a->a.status.equals("MISSED")).count());
        result.put("overdueFollowUps",fs.stream().filter(f->f.status.equals("PENDING")&&f.dueAt.isBefore(BaseEntity.now())).count());
        result.put("enquiriesByDepartment",byDepartment);
        result.put("appointmentStatuses",as.stream().collect(Collectors.groupingBy(a->a.status,TreeMap::new,Collectors.counting())));
        result.put("monthlyEnquiries",es.stream().collect(Collectors.groupingBy(e->e.createdAt.format(DateTimeFormatter.ofPattern("yyyy-MM")),TreeMap::new,Collectors.counting())));
        result.put("recentActivity",communications.findAll().stream().filter(c->ids.contains(c.patientId)).sorted(Comparator.comparing((Communication c)->c.createdAt).reversed()).limit(6).map(c->Map.of("patientId",c.patientId,"type",c.type,"notes",c.notes,"createdAt",c.createdAt)).toList());
        result.put("asOf",BaseEntity.now()); return result;
    }
}
