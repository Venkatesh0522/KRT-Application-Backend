package com.example.demo.model;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonProperty;  // 🔹 Added for JSON mapping
import java.time.LocalDateTime;

@Entity
@Table(name = "customer_sales")
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "customer_name", nullable = false, length = 100)
    @JsonProperty("customer_name")   // 🔹 Maps JSON → customer_name
    private String customerName;

    @Column(name = "mobile_number", length = 15, unique = true)
    @JsonProperty("mobile_number")   // 🔹 Maps JSON → mobile_number
    private String mobile;

    @Column(name = "created_at")
    @JsonProperty("created_at")      // 🔹 Maps JSON → created_at
    private LocalDateTime createdAt = LocalDateTime.now();

    // 🔹 Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getMobile() { return mobile; }
    public void setMobile(String mobile) { this.mobile = mobile; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
