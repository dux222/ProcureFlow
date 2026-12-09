package com.procureflow.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity @Table(name="purchase_orders")
public class PurchaseOrder {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,unique=true) private String orderNumber;
 @ManyToOne(optional=false) private PurchaseRequest purchaseRequest;
 @ManyToOne(optional=false) private Vendor vendor;
 @Column(nullable=false,precision=14,scale=2) private BigDecimal total;
 @Enumerated(EnumType.STRING) @Column(nullable=false) private Status status=Status.ISSUED;
 private LocalDate expectedDelivery;
 private LocalDateTime createdAt=LocalDateTime.now();
 public enum Status { ISSUED, ACKNOWLEDGED, PARTIALLY_RECEIVED, RECEIVED, CANCELLED }
 public Long getId(){return id;} public String getOrderNumber(){return orderNumber;} public PurchaseRequest getPurchaseRequest(){return purchaseRequest;}
 public Vendor getVendor(){return vendor;} public BigDecimal getTotal(){return total;} public Status getStatus(){return status;} public LocalDate getExpectedDelivery(){return expectedDelivery;} public LocalDateTime getCreatedAt(){return createdAt;}
 public void setOrderNumber(String v){orderNumber=v;} public void setPurchaseRequest(PurchaseRequest v){purchaseRequest=v;} public void setVendor(Vendor v){vendor=v;} public void setTotal(BigDecimal v){total=v;} public void setStatus(Status v){status=v;} public void setExpectedDelivery(LocalDate v){expectedDelivery=v;}
}
