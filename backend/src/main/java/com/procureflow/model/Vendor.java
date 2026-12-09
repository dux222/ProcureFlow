package com.procureflow.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class Vendor {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false) private String name;
    private String email;
    private String phone;
    private String category;
    @Column(nullable = false) private String status = "ACTIVE";
    private LocalDateTime createdAt = LocalDateTime.now();

    public Long getId(){return id;} public String getName(){return name;}
    public String getEmail(){return email;} public String getPhone(){return phone;}
    public String getCategory(){return category;} public String getStatus(){return status;}
    public LocalDateTime getCreatedAt(){return createdAt;}
    public void setName(String v){name=v;} public void setEmail(String v){email=v;}
    public void setPhone(String v){phone=v;} public void setCategory(String v){category=v;}
    public void setStatus(String v){status=v;}
}
