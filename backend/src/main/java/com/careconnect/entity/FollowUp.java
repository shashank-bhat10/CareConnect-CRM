package com.careconnect.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="follow_ups")
public class FollowUp extends BaseEntity {
    public Long patientId;
    public Long enquiryId;
    public Long appointmentId;
    public Long assignedUserId;
    public LocalDateTime dueAt;
    public String communicationType;
    public String status;
    public String notes;
    public LocalDateTime completedAt;
}
