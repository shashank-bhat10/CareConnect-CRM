package com.careconnect.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="users")
public class User extends BaseEntity {
    public String fullName;
    public String email;
    public String passwordHash;
    public String role;
    public Long departmentId;
    public Boolean active;
}
