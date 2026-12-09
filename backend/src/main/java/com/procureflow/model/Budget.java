package com.procureflow.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity @Table(name="department_budgets", uniqueConstraints=@UniqueConstraint(columnNames={"department","fiscalYear"}))
public class Budget {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false) private String department;
 @Column(nullable=false) private Integer fiscalYear;
 @Column(nullable=false, precision=14, scale=2) private BigDecimal allocated;
 @Column(nullable=false, precision=14, scale=2) private BigDecimal committed=BigDecimal.ZERO;
 private LocalDateTime updatedAt=LocalDateTime.now();
 public Long getId(){return id;} public String getDepartment(){return department;} public Integer getFiscalYear(){return fiscalYear;}
 public BigDecimal getAllocated(){return allocated;} public BigDecimal getCommitted(){return committed;} public BigDecimal getAvailable(){return allocated.subtract(committed);}
 public LocalDateTime getUpdatedAt(){return updatedAt;}
 public void setDepartment(String v){department=v;} public void setFiscalYear(Integer v){fiscalYear=v;} public void setAllocated(BigDecimal v){allocated=v;}
 public void setCommitted(BigDecimal v){committed=v;} @PreUpdate void touch(){updatedAt=LocalDateTime.now();}
}
