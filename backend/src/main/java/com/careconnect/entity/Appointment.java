package com.careconnect.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="appointments")
public class Appointment extends BaseEntity {
    public Long patientId;
    public Long doctorId;
    public Long departmentId;
    public Long enquiryId;
    public LocalDateTime startsAt;
    public String type;
    public String status;
    public String notes;
}
