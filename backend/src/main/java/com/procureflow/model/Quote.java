package com.procureflow.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity @Table(name="vendor_quotes")
public class Quote {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false) private PurchaseRequest purchaseRequest;
 @ManyToOne(optional=false) private Vendor vendor;
 @Column(nullable=false, precision=14,scale=2) private BigDecimal amount;
 @Column(length=1200) private String terms;
 private Integer deliveryDays;
 @Column(nullable=false) private LocalDateTime submittedAt=LocalDateTime.now();
 public Long getId(){return id;} public PurchaseRequest getPurchaseRequest(){return purchaseRequest;} public Vendor getVendor(){return vendor;}
 public BigDecimal getAmount(){return amount;} public String getTerms(){return terms;} public Integer getDeliveryDays(){return deliveryDays;} public LocalDateTime getSubmittedAt(){return submittedAt;}
 public void setPurchaseRequest(PurchaseRequest v){purchaseRequest=v;} public void setVendor(Vendor v){vendor=v;} public void setAmount(BigDecimal v){amount=v;} public void setTerms(String v){terms=v;} public void setDeliveryDays(Integer v){deliveryDays=v;}
}
