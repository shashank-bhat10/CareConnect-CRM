package com.careconnect.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.time.ZoneId;
@MappedSuperclass
public abstract class BaseEntity {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    public LocalDateTime createdAt;
    public LocalDateTime updatedAt;
    @PrePersist public void insert() { if(createdAt==null) createdAt=now(); updatedAt=createdAt; }
    @PreUpdate public void update() { updatedAt=now(); }
    public static LocalDateTime now() { return LocalDateTime.now(ZoneId.of("Asia/Kolkata")); }
}
