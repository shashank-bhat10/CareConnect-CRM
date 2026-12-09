package com.careconnect.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="patients")
public class Patient extends BaseEntity {
    public String fullName;
    public Integer age;
    public String gender;
    public String phone;
    public String email;
    public String city;
    public Long departmentId;
    public String status;
}
