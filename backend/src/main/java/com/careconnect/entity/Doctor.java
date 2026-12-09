package com.careconnect.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="doctors")
public class Doctor extends BaseEntity {
    public String fullName;
    public Long departmentId;
    public Long userId;
}
