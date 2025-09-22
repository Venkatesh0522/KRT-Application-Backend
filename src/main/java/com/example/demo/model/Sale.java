package com.example.demo.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Entity
@Table(name = "sales")
public class Sale {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    // 🔗 Each sale is linked to a product
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(nullable = false)
    private int qty;

    @Column(name = "total_amount", nullable = false)
    private double totalAmount;

    @Column(name = "sale_date", nullable = false)
    private LocalDateTime saleDate = LocalDateTime.now();

    @Column(name = "expiry_date")
    private LocalDate expiryDate;

    // 🔗 User who created this sale (employee/admin)
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "created_by", nullable = false)
    private User createdBy;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    // ✅ Bill ID (auto-generated if not provided)
    @Column(name = "bill_id", nullable = false)
    private String billId;

    // ========================
    // 🔹 Extra fields for UI (Not stored in DB)
    // ========================
    @Transient
    private String staffName;

    @Transient
    private String productName;

    @Transient
    private String customerName;

    @Transient
    private String date; // formatted saleDate

    @Transient
    private String invoiceNo; // mapped from billId

    @Transient
    private double unitPrice; // ✅ actual product price

    // ========================
    // 🔹 Auto-generate billId before persisting
    // ========================
    @PrePersist
    public void generateBillId() {
        if (this.billId == null || this.billId.trim().isEmpty()) {
            String datePart = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE); // yyyyMMdd
            String uniquePart = String.valueOf(System.currentTimeMillis()).substring(8); // last 5 digits
            this.billId = "BILL-" + datePart + "-" + uniquePart;
        }
    }

    // ========================
    // 🔹 Getters & Setters
    // ========================
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }

    public int getQty() { return qty; }
    public void setQty(int qty) { this.qty = qty; }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

    public LocalDateTime getSaleDate() { return saleDate; }
    public void setSaleDate(LocalDateTime saleDate) { this.saleDate = saleDate; }

    public LocalDate getExpiryDate() { return expiryDate; }
    public void setExpiryDate(LocalDate expiryDate) { this.expiryDate = expiryDate; }

    public User getCreatedBy() { return createdBy; }
    public void setCreatedBy(User createdBy) { this.createdBy = createdBy; }

    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { this.customer = customer; }

    public String getBillId() { return billId; }
    public void setBillId(String billId) { this.billId = billId; }

    // 🔹 Extra fields
    public String getStaffName() { return staffName; }
    public void setStaffName(String staffName) { this.staffName = staffName; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getInvoiceNo() { return invoiceNo; }
    public void setInvoiceNo(String invoiceNo) { this.invoiceNo = invoiceNo; }

    public double getUnitPrice() { return unitPrice; }
    public void setUnitPrice(double unitPrice) { this.unitPrice = unitPrice; }
}
