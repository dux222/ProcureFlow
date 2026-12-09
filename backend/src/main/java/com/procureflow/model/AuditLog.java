package com.procureflow.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity @Table(name="audit_logs")
public class AuditLog {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false) private String actorEmail;
 @Column(nullable=false) private String action;
 @Column(nullable=false) private String entityType;
 private Long entityId;
 @Column(length=2000) private String details;
 @Column(nullable=false) private LocalDateTime createdAt=LocalDateTime.now();
 public Long getId(){return id;} public String getActorEmail(){return actorEmail;} public String getAction(){return action;} public String getEntityType(){return entityType;} public Long getEntityId(){return entityId;} public String getDetails(){return details;} public LocalDateTime getCreatedAt(){return createdAt;}
 public void setActorEmail(String v){actorEmail=v;} public void setAction(String v){action=v;} public void setEntityType(String v){entityType=v;} public void setEntityId(Long v){entityId=v;} public void setDetails(String v){details=v;}
}
