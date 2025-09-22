package com.example.demo.model;
import jakarta.persistence.*;
import com.example.demo.model.Sale;
import java.util.List;


public class Report {
    private double totalAmount;
    private int totalItems;
    private List<Sale> sales;

    public Report(double totalAmount, int totalItems, List<Sale> sales) {
        this.totalAmount = totalAmount;
        this.totalItems = totalItems;
        this.sales = sales;
    }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

    public int getTotalItems() { return totalItems; }
    public void setTotalItems(int totalItems) { this.totalItems = totalItems; }

    public List<Sale> getSales() { return sales; }
    public void setSales(List<Sale> sales) { this.sales = sales; }// getters & setters
}
