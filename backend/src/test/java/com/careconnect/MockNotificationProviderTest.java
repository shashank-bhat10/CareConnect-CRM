package com.careconnect;
import com.careconnect.service.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class MockNotificationProviderTest {
    @Test void mockFailureAndSuccess() {var provider=new MockNotificationProvider();assertDoesNotThrow(()->provider.send("synthetic@example.com","Test",false));assertThrows(IllegalStateException.class,()->provider.send("synthetic@example.com","Test",true));}
    @Test void mockRejectsExternalRecipients() {assertThrows(IllegalArgumentException.class,()->new MockNotificationProvider().send("unknown@invalid.test","Test",false));}
    @Test void servicePersistsProviderFailureAndAuditsAttempt() {
        var notifications=mock(com.careconnect.repository.NotificationRepository.class);
        var appointments=mock(com.careconnect.repository.AppointmentRepository.class);
        var followUps=mock(com.careconnect.repository.FollowUpRepository.class);
        var patients=mock(com.careconnect.repository.PatientRepository.class);
        var workflows=mock(WorkflowService.class); var provider=mock(NotificationProvider.class);
        var appointment=new com.careconnect.entity.Appointment();appointment.patientId=1L;
        var patient=new com.careconnect.entity.Patient();patient.departmentId=1L;patient.email="synthetic@example.com";
        when(workflows.required(appointments,1L)).thenReturn(appointment);when(workflows.required(patients,1L)).thenReturn(patient);
        when(provider.name()).thenReturn("MOCK");
        doThrow(new IllegalStateException("provider-private-details")).when(provider).send("synthetic@example.com","APPOINTMENT_CONFIRMATION",false);
        when(notifications.saveAndFlush(any())).thenAnswer(invocation->{com.careconnect.entity.Notification n=invocation.getArgument(0);n.id=99L;return n;});
        var result=new NotificationService(notifications,appointments,followUps,patients,workflows,provider).send(1L,null,false);
        assertEquals("FAILED",result.fields().get("status"));assertFalse(result.fields().get("errorMessage").toString().contains("private-details"));
        verify(workflows).audit("NOTIFICATION_FAILED","Notification",99L);verify(notifications).saveAndFlush(any());
    }
}
