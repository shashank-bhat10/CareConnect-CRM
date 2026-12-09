package com.careconnect.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="notifications")
public class Notification extends BaseEntity {
    public String recipient;
    public String type;
    public Long appointmentId;
    public Long followUpId;
    public String status;
    public String provider;
    public String errorMessage;
}
