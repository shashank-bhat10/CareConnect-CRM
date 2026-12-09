package com.careconnect.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="communications")
public class Communication extends BaseEntity {
    public Long patientId;
    public Long userId;
    public String type;
    public String notes;
}
