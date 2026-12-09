package com.careconnect.mapper;
import com.careconnect.entity.*;
import com.careconnect.dto.ResourceDto;
import java.util.*;
public class ResourceMapper {
public static ResourceDto dto(BaseEntity entity) {
Map<String,Object> f=new LinkedHashMap<>();
f.put("createdAt",entity.createdAt); f.put("updatedAt",entity.updatedAt);
if(entity instanceof Department x) {
f.put("name",x.name);
}
if(entity instanceof User x) {
f.put("fullName",x.fullName);
f.put("email",x.email);
f.put("role",x.role);
f.put("departmentId",x.departmentId);
f.put("active",x.active);
}
if(entity instanceof Doctor x) {
f.put("fullName",x.fullName);
f.put("departmentId",x.departmentId);
f.put("userId",x.userId);
}
if(entity instanceof Patient x) {
f.put("fullName",x.fullName);
f.put("age",x.age);
f.put("gender",x.gender);
f.put("phone",x.phone);
f.put("email",x.email);
f.put("city",x.city);
f.put("departmentId",x.departmentId);
f.put("status",x.status);
}
if(entity instanceof Enquiry x) {
f.put("patientId",x.patientId);
f.put("source",x.source);
f.put("reason",x.reason);
f.put("departmentId",x.departmentId);
f.put("assignedUserId",x.assignedUserId);
f.put("priority",x.priority);
f.put("status",x.status);
f.put("notes",x.notes);
f.put("closedAt",x.closedAt);
}
if(entity instanceof Appointment x) {
f.put("patientId",x.patientId);
f.put("doctorId",x.doctorId);
f.put("departmentId",x.departmentId);
f.put("enquiryId",x.enquiryId);
f.put("startsAt",x.startsAt);
f.put("type",x.type);
f.put("status",x.status);
f.put("notes",x.notes);
}
if(entity instanceof FollowUp x) {
f.put("patientId",x.patientId);
f.put("enquiryId",x.enquiryId);
f.put("appointmentId",x.appointmentId);
f.put("assignedUserId",x.assignedUserId);
f.put("dueAt",x.dueAt);
f.put("communicationType",x.communicationType);
f.put("status",x.status);
f.put("notes",x.notes);
f.put("completedAt",x.completedAt);
}
if(entity instanceof Communication x) {
f.put("patientId",x.patientId);
f.put("userId",x.userId);
f.put("type",x.type);
f.put("notes",x.notes);
}
if(entity instanceof Notification x) {
f.put("recipient",x.recipient);
f.put("type",x.type);
f.put("appointmentId",x.appointmentId);
f.put("followUpId",x.followUpId);
f.put("status",x.status);
f.put("provider",x.provider);
f.put("errorMessage",x.errorMessage);
}
if(entity instanceof AuditLog x) {
f.put("userId",x.userId);
f.put("action",x.action);
f.put("entityType",x.entityType);
f.put("entityId",x.entityId);
f.put("details",x.details);
}
return new ResourceDto(entity.id,f);
}
}
