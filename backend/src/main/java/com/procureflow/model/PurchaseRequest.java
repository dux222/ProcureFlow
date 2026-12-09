package com.procureflow.model;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
@Entity @Table(name="purchase_requests")
public class PurchaseRequest {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false) private String title;
 @Column(length=1500) private String description;
 @Column(nullable=false) private Integer quantity;
 @Column(nullable=false,precision=12,scale=2) private BigDecimal estimatedCost;
 @Column(nullable=false) private String department="General";
 @Column(nullable=false) private String priority="NORMAL";
 @Enumerated(EnumType.STRING) @Column(nullable=false) private RequestStatus status=RequestStatus.PENDING;
 @ManyToOne(optional=false) private AppUser requestedBy;
 private String decisionNote;
 private LocalDateTime createdAt=LocalDateTime.now(); private LocalDateTime updatedAt=LocalDateTime.now();
 @PreUpdate void beforeUpdate(){updatedAt=LocalDateTime.now();}
 public Long getId(){return id;} public String getTitle(){return title;} public String getDescription(){return description;} public Integer getQuantity(){return quantity;}
 public BigDecimal getEstimatedCost(){return estimatedCost;} public String getDepartment(){return department;} public String getPriority(){return priority;} public RequestStatus getStatus(){return status;} public AppUser getRequestedBy(){return requestedBy;}
 public String getDecisionNote(){return decisionNote;} public LocalDateTime getCreatedAt(){return createdAt;} public LocalDateTime getUpdatedAt(){return updatedAt;}
 public void setTitle(String v){title=v;} public void setDescription(String v){description=v;} public void setQuantity(Integer v){quantity=v;} public void setEstimatedCost(BigDecimal v){estimatedCost=v;}
 public void setDepartment(String v){department=v;} public void setPriority(String v){priority=v;} public void setStatus(RequestStatus v){status=v;} public void setRequestedBy(AppUser v){requestedBy=v;} public void setDecisionNote(String v){decisionNote=v;}
}
