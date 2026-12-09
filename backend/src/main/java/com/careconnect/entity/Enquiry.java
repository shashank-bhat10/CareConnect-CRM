package com.careconnect.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="enquiries")
public class Enquiry extends BaseEntity {
    public Long patientId;
    public String source;
    public String reason;
    public Long departmentId;
    public Long assignedUserId;
    public String priority;
    public String status;
    public String notes;
    public LocalDateTime closedAt;
}
