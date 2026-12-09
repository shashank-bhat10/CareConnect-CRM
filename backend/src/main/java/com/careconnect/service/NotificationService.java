package com.careconnect.service;
import com.careconnect.entity.*;
import com.careconnect.repository.*;
import com.careconnect.dto.ResourceDto;
import com.careconnect.mapper.ResourceMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service @RequiredArgsConstructor
public class NotificationService {
    private final NotificationRepository notifications;
    private final AppointmentRepository appointments;
    private final FollowUpRepository followUps;
    private final PatientRepository patients;
    private final WorkflowService workflows;
    private final NotificationProvider provider;
    @Transactional public ResourceDto send(Long appointmentId,Long followUpId,boolean failure) {
        Long patientId=appointmentId!=null?workflows.required(appointments,appointmentId).patientId:workflows.required(followUps,followUpId).patientId;
        Patient p=workflows.required(patients,patientId); workflows.scope(p.departmentId);
        Notification n=new Notification(); n.recipient=p.email; n.type=appointmentId!=null?"APPOINTMENT_CONFIRMATION":"FOLLOW_UP_REMINDER"; n.appointmentId=appointmentId; n.followUpId=followUpId; n.provider=provider.name();
        try { provider.send(n.recipient,n.type,failure); n.status="SENT"; }
        catch(RuntimeException e) { n.status="FAILED"; n.errorMessage="Provider delivery failed; retry manually"; }
        notifications.saveAndFlush(n); workflows.audit("NOTIFICATION_"+n.status,"Notification",n.id); return ResourceMapper.dto(n);
    }
}
