package com.example.demo.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "part_no", nullable = false, unique = true)
    private String partNo;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "qty", nullable = false)
    private int qty;

    @Column(name = "sales_price", nullable = false)
    private double salesPrice;

    @Column(name = "purchase_price", nullable = false)
    private double purchasePrice;

    @Column(name = "purchase_date")
    private LocalDate purchaseDate;

    @Column(name = "low_stock_alert")
    private int lowStockAlert;

    @Column(name = "expiry_duration_months")
    private int expiryDurationMonths;

    // Getters & Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getPartNo() { return partNo; }
    public void setPartNo(String partNo) { this.partNo = partNo; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getQty() { return qty; }
    public void setQty(int qty) { this.qty = qty; }

    public double getSalesPrice() { return salesPrice; }
    public void setSalesPrice(double salesPrice) { this.salesPrice = salesPrice; }

    public double getPurchasePrice() { return purchasePrice; }
    public void setPurchasePrice(double purchasePrice) { this.purchasePrice = purchasePrice; }

    public LocalDate getPurchaseDate() { return purchaseDate; }
    public void setPurchaseDate(LocalDate purchaseDate) { this.purchaseDate = purchaseDate; }

    public int getLowStockAlert() { return lowStockAlert; }
    public void setLowStockAlert(int lowStockAlert) { this.lowStockAlert = lowStockAlert; }

    public Integer getExpiryDurationMonths() { return expiryDurationMonths; }
    public void setExpiryDurationMonths(int expiryDurationMonths) { this.expiryDurationMonths = expiryDurationMonths; }
}
