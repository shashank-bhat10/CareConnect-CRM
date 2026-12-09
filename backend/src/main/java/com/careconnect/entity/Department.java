package com.careconnect.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="departments")
public class Department extends BaseEntity {
    public String name;
}
