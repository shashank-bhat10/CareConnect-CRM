package com.careconnect.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="audit_logs")
public class AuditLog extends BaseEntity {
    public Long userId;
    public String action;
    public String entityType;
    public Long entityId;
    public String details;
}
