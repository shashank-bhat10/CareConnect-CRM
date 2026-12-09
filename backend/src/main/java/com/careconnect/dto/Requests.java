package com.careconnect.dto;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

public class Requests {
    public record Login(@NotBlank @Email String email,@NotBlank String password) {}
    public record UserInput(@NotBlank @Size(max=120) String fullName,@NotBlank @Email @Pattern(regexp="[a-zA-Z0-9._%+\\-]+@example\\.com",message="Use a reserved example.com address") String email,
        @Size(min=12,max=72) String password,@NotBlank @Pattern(regexp="ADMIN|RECEPTIONIST|DOCTOR|COORDINATOR|MANAGER") String role,Long departmentId,@NotNull Boolean active) {}
    public record PatientInput(@NotBlank @Size(max=120) String fullName,@NotNull @Min(0) @Max(120) Integer age,
        @NotBlank @Pattern(regexp="FEMALE|MALE|OTHER|UNDISCLOSED") String gender,
        @NotBlank @Pattern(regexp="FAKE-[0-9]{6,12}",message="Use FAKE- followed by 6 to 12 digits") String phone,
        @NotBlank @Email @Pattern(regexp="[a-zA-Z0-9._%+\\-]+@example\\.com",message="Use a reserved example.com address") String email,
        @NotBlank @Size(max=100) String city,@NotNull Long departmentId,@NotBlank @Pattern(regexp="ACTIVE|INACTIVE") String status) {}
    public record EnquiryInput(@NotNull Long patientId,@NotBlank @Pattern(regexp="PHONE|WEB|WALK_IN|EMAIL|REFERRAL") String source,
        @NotBlank @Size(max=1000) String reason,@NotNull Long departmentId,@NotNull Long assignedUserId,
        @NotBlank @Pattern(regexp="LOW|NORMAL|HIGH") String priority,
        @NotBlank @Pattern(regexp="NEW|CONTACTED|QUALIFIED|APPOINTMENT_SCHEDULED|CLOSED|CANCELLED") String status,@Size(max=2000) String notes) {}
    public record AppointmentInput(@NotNull Long patientId,@NotNull Long doctorId,@NotNull Long departmentId,
        @NotNull LocalDateTime startsAt,@NotBlank @Pattern(regexp="INITIAL|FOLLOW_UP") String type,
        @NotBlank @Pattern(regexp="SCHEDULED|CONFIRMED|COMPLETED|CANCELLED|MISSED") String status,@Size(max=2000) String notes) {}
    public record FollowUpInput(@NotNull Long patientId,Long enquiryId,Long appointmentId,@NotNull Long assignedUserId,
        @NotNull LocalDateTime dueAt,@NotBlank @Pattern(regexp="PHONE|EMAIL|IN_PERSON|SMS") String communicationType,
        @NotBlank @Pattern(regexp="PENDING|COMPLETED|CANCELLED") String status,@Size(max=2000) String notes) {}
    public record CommunicationInput(@NotNull Long patientId,@NotBlank @Pattern(regexp="PHONE|EMAIL|IN_PERSON|SMS") String type,@NotBlank @Size(max=2000) String notes) {}
    public record NotificationInput(@NotNull Long appointmentId, boolean simulateFailure) {}
    public record ReminderInput(@NotNull Long followUpId, boolean simulateFailure) {}
}
