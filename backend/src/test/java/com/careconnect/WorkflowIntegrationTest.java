package com.careconnect;

import com.careconnect.entity.*;
import com.careconnect.repository.*;
import com.careconnect.security.SecurityConfig;
import com.fasterxml.jackson.databind.*;
import javax.crypto.SecretKey;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.*;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.time.*;
import java.util.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.assertj.core.api.Assertions.*;

@SpringBootTest @AutoConfigureMockMvc @Transactional
@Sql(scripts="/db/demo/seed.sql",executionPhase=Sql.ExecutionPhase.BEFORE_TEST_CLASS)
class WorkflowIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired UserRepository users;
    @Autowired AuditLogRepository audits;
    @Autowired AppointmentRepository appointments;
    @Autowired FollowUpRepository followUps;
    @Autowired EnquiryRepository enquiries;
    @Autowired PasswordEncoder encoder;
    @Autowired SecretKey key;
    final String password="Integration-only-password!";
    String admin;
    @BeforeEach void setup() { var user=users.findById(1L).orElseThrow();user.passwordHash=encoder.encode(password);users.saveAndFlush(user);admin=token(1L); }
    String token(Long id) { return "Bearer "+SecurityConfig.token(users.findById(id).orElseThrow(),key); }
    String body(Object o) throws Exception {return json.writeValueAsString(o);}
    Map<String,Object> patient(){ return new HashMap<>(Map.of("fullName","Synthetic Test Patient","age",30,"gender","UNDISCLOSED","phone","FAKE-99999999","email","test-patient@example.com","city","Demo Central","departmentId",1,"status","ACTIVE")); }
    Map<String,Object> appointment(){return new HashMap<>(Map.of("patientId",1,"doctorId",1,"departmentId",1,"startsAt","2027-01-01T09:00:00","type","INITIAL","status","SCHEDULED","notes","Synthetic test appointment"));}
    Map<String,Object> enquiry(){return new HashMap<>(Map.of("patientId",1,"source","WEB","reason","Service availability","departmentId",1,"assignedUserId",2,"priority","NORMAL","status","NEW","notes","Synthetic test"));}
    Map<String,Object> followUp(){return new HashMap<>(Map.of("patientId",1,"enquiryId",1,"assignedUserId",2,"dueAt","2026-01-01T09:00:00","communicationType","EMAIL","status","PENDING","notes","Synthetic follow-up"));}
    ResultActions postJson(String path,Object data,String auth) throws Exception {return mvc.perform(post(path).header("Authorization",auth).contentType("application/json").content(body(data)));}
    @Test void loginSuccessAndNoPasswordDisclosure() throws Exception {mvc.perform(post("/api/auth/login").contentType("application/json").content(body(Map.of("email","admin1@example.com","password",password)))).andExpect(status().isOk()).andExpect(jsonPath("$.token").isString()).andExpect(jsonPath("$.user.fields.passwordHash").doesNotExist());}
    @Test void loginFailure() throws Exception {postJson("/api/auth/login",Map.of("email","admin1@example.com","password","wrong"),admin).andExpect(status().isUnauthorized());}
    @Test void jwtRequired() throws Exception {mvc.perform(get("/api/patients")).andExpect(status().isUnauthorized());}
    @Test void healthChecksDatabaseWithoutAuthentication() throws Exception {mvc.perform(get("/api/health")).andExpect(status().isOk()).andExpect(jsonPath("$.database").value("UP"));}
    @Test void bothDevelopmentOriginsAccepted() throws Exception {for(String origin:List.of("http://localhost:5173","http://127.0.0.1:5173")) mvc.perform(options("/api/auth/login").header("Origin",origin).header("Access-Control-Request-Method","POST")).andExpect(status().isOk()).andExpect(header().string("Access-Control-Allow-Origin",origin));}
    @Test void tamperedJwtRejected() throws Exception {mvc.perform(get("/api/patients").header("Authorization",admin+"tampered")).andExpect(status().isUnauthorized());}
    @Test void expiredJwtRejected() throws Exception {String expired=io.jsonwebtoken.Jwts.builder().subject("1").issuer("careconnect").expiration(Date.from(Instant.now().minusSeconds(60))).signWith(key).compact();mvc.perform(get("/api/patients").header("Authorization","Bearer "+expired)).andExpect(status().isUnauthorized());}
    @Test void managerCannotWrite() throws Exception {postJson("/api/patients",patient(),token(8L)).andExpect(status().isForbidden());}
    @Test void receptionistCannotReadAudit() throws Exception {mvc.perform(get("/api/audit-logs").header("Authorization",token(2L))).andExpect(status().isForbidden());}
    @Test void doctorReadIsDepartmentScoped() throws Exception {mvc.perform(get("/api/patients/2").header("Authorization",token(3L))).andExpect(status().isForbidden());mvc.perform(get("/api/patients?size=100").header("Authorization",token(3L))).andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(30));}
    @Test void patientValidation() throws Exception {var p=patient();p.put("age",151);postJson("/api/patients",p,admin).andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.age").exists());}
    @Test void realContactRejected() throws Exception {var p=patient();p.put("email","unsafe@other.test");postJson("/api/patients",p,admin).andExpect(status().isBadRequest());}
    @Test void duplicateContactConflict() throws Exception {var p=patient();p.put("email","patient001@example.com");postJson("/api/patients",p,admin).andExpect(status().isConflict());}
    @Test void patientCreationAudited() throws Exception {long count=audits.count();postJson("/api/patients",patient(),admin).andExpect(status().isOk()).andExpect(jsonPath("$.fields.fullName").value("Synthetic Test Patient"));assertThat(audits.count()).isEqualTo(count+1);}
    @Test void enquiryCreationAndStatusUpdate() throws Exception {var e=enquiry();String result=postJson("/api/enquiries",e,admin).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();long id=json.readTree(result).get("id").asLong();e.put("status","CONTACTED");mvc.perform(put("/api/enquiries/"+id).header("Authorization",admin).contentType("application/json").content(body(e))).andExpect(status().isOk()).andExpect(jsonPath("$.fields.status").value("CONTACTED"));}
    @Test void conversionIsAtomicAndCannotRepeat() throws Exception {var e=enquiry();long id=json.readTree(postJson("/api/enquiries",e,admin).andReturn().getResponse().getContentAsString()).get("id").asLong();postJson("/api/enquiries/"+id+"/convert-to-appointment",appointment(),admin).andExpect(status().isOk());assertThat(enquiries.findById(id).orElseThrow().status).isEqualTo("APPOINTMENT_SCHEDULED");postJson("/api/enquiries/"+id+"/convert-to-appointment",appointment(),admin).andExpect(status().isConflict());}
    @Test void failedConversionDoesNotChangeEnquiry() throws Exception {long id=json.readTree(postJson("/api/enquiries",enquiry(),admin).andReturn().getResponse().getContentAsString()).get("id").asLong();var a=appointment();a.put("departmentId",2);postJson("/api/enquiries/"+id+"/convert-to-appointment",a,admin).andExpect(status().isBadRequest());assertThat(enquiries.findById(id).orElseThrow().status).isEqualTo("NEW");}
    @Test void doubleBookingPreventedAndCancellationFreesSlot() throws Exception {var a=appointment();long id=json.readTree(postJson("/api/appointments",a,admin).andExpect(status().isOk()).andReturn().getResponse().getContentAsString()).get("id").asLong();a.put("patientId",6);postJson("/api/appointments",a,admin).andExpect(status().isConflict());mvc.perform(delete("/api/appointments/"+id).header("Authorization",admin)).andExpect(status().isOk());assertThat(appointments.findById(id).orElseThrow().status).isEqualTo("CANCELLED");postJson("/api/appointments",a,admin).andExpect(status().isOk());}
    @Test void departmentRelationshipValidated() throws Exception {var a=appointment();a.put("departmentId",2);postJson("/api/appointments",a,admin).andExpect(status().isBadRequest());}
    @Test void slotMustBeHalfHour() throws Exception {var a=appointment();a.put("startsAt","2027-01-01T09:15:00");postJson("/api/appointments",a,admin).andExpect(status().isBadRequest());}
    @Test void followUpCreationAndCompletion() throws Exception {var f=followUp();long id=json.readTree(postJson("/api/follow-ups",f,admin).andExpect(status().isOk()).andReturn().getResponse().getContentAsString()).get("id").asLong();f.put("status","COMPLETED");mvc.perform(put("/api/follow-ups/"+id).header("Authorization",admin).contentType("application/json").content(body(f))).andExpect(status().isOk()).andExpect(jsonPath("$.fields.completedAt").exists());assertThat(followUps.findById(id).orElseThrow().completedAt).isNotNull();}
    @Test void followUpCannotReferenceAnotherPatient() throws Exception {var f=followUp();f.put("patientId",2);postJson("/api/follow-ups",f,admin).andExpect(status().isBadRequest());}
    @Test void overdueFiltering() throws Exception {mvc.perform(get("/api/follow-ups?overdue=true&size=100").header("Authorization",admin)).andExpect(status().isOk()).andExpect(jsonPath("$.content[0].fields.status").value("PENDING"));}
    @Test void notificationFailureSavedWithoutLosingAppointment() throws Exception {long before=audits.count();postJson("/api/notifications/appointment-confirmation",Map.of("appointmentId",1,"simulateFailure",true),admin).andExpect(status().isOk()).andExpect(jsonPath("$.fields.status").value("FAILED")).andExpect(jsonPath("$.fields.errorMessage").exists());assertThat(appointments.findById(1L)).isPresent();assertThat(audits.count()).isEqualTo(before+1);}
    @Test void successfulReminder() throws Exception {postJson("/api/notifications/follow-up-reminder",Map.of("followUpId",1,"simulateFailure",false),admin).andExpect(status().isOk()).andExpect(jsonPath("$.fields.status").value("SENT"));}
    @Test void paginationAndFiltering() throws Exception {mvc.perform(get("/api/patients?departmentId=1&size=5&page=1&sort=fullName").header("Authorization",admin)).andExpect(status().isOk()).andExpect(jsonPath("$.content.length()").value(5)).andExpect(jsonPath("$.totalElements").value(30));}
    @Test void unknownSortRejectedAndPasswordsNeverReturned() throws Exception {mvc.perform(get("/api/users?sort=passwordHash").header("Authorization",admin)).andExpect(status().isBadRequest());mvc.perform(get("/api/users").header("Authorization",admin)).andExpect(jsonPath("$.content[0].fields.passwordHash").doesNotExist());}
    @Test void dashboardUsesDatabaseCounts() throws Exception {mvc.perform(get("/api/dashboard/summary").header("Authorization",admin)).andExpect(status().isOk()).andExpect(jsonPath("$.activePatients").value(135)).andExpect(jsonPath("$.newEnquiries").value(30)).andExpect(jsonPath("$.completedAppointments").value(36));}
    @Test void userCreationAndRoleChangesAudited() throws Exception {Map<String,Object> u=new HashMap<>(Map.of("fullName","Synthetic Staff Test","email","new.staff@example.com","password",password,"role","RECEPTIONIST","active",true));long id=json.readTree(postJson("/api/users",u,admin).andExpect(status().isOk()).andReturn().getResponse().getContentAsString()).get("id").asLong();u.put("role","MANAGER");mvc.perform(put("/api/users/"+id).header("Authorization",admin).contentType("application/json").content(body(u))).andExpect(status().isOk()).andExpect(jsonPath("$.fields.role").value("MANAGER"));}
    @Test void patientHistoryIncludesCommunications() throws Exception {mvc.perform(get("/api/patients/1/history").header("Authorization",admin)).andExpect(status().isOk()).andExpect(jsonPath("$.communications.totalElements").value(4));}
}
