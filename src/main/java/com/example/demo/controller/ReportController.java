package com.example.demo.controller;

import com.example.demo.model.Report;
import com.example.demo.model.Sale;
import com.example.demo.model.User;
import com.example.demo.repository.SaleRepository;
import com.example.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    @Autowired
    private SaleRepository saleRepository;

    @Autowired
    private UserRepository userRepository;

    // ✅ Admin - Daily Report
    @GetMapping("/admin/daily")
    public Report getAdminDailyReport(@RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.plusDays(1).atStartOfDay();
        List<Sale> sales = saleRepository.findBySaleDateBetween(start, end);
        return buildReport(sales);
    }

    // ✅ Admin - Monthly Report
    @GetMapping("/admin/monthly")
    public Report getAdminMonthlyReport(@RequestParam("month") int month, @RequestParam("year") int year) {
        LocalDateTime start = LocalDate.of(year, month, 1).atStartOfDay();
        LocalDateTime end = start.plusMonths(1);
        List<Sale> sales = saleRepository.findBySaleDateBetween(start, end);
        return buildReport(sales);
    }

    // ✅ Admin - Custom Range Report
    @GetMapping("/admin/range")
    public Report getAdminRangeReport(@RequestParam("from") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                                      @RequestParam("to") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        List<Sale> sales = saleRepository.findBySaleDateBetween(from.atStartOfDay(), to.plusDays(1).atStartOfDay());
        return buildReport(sales);
    }

    // ✅ Admin - Expiry Report
    @GetMapping("/admin/expiry")
    public Report getAdminExpiryReport(@RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        List<Sale> sales = saleRepository.findByExpiryDateBefore(date);
        return buildReport(sales);
    }

    // ✅ Staff - Daily Report
    @GetMapping("/staff/daily")
    public Report getStaffDailyReport(@RequestParam("staffId") int staffId,
                                      @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        User staff = userRepository.findById(staffId).orElseThrow(() -> new RuntimeException("User not found!"));
        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.plusDays(1).atStartOfDay();
        List<Sale> sales = saleRepository.findByCreatedByAndSaleDateBetween(staff, start, end);
        return buildReport(sales);
    }

    // ✅ Staff - Monthly Report
    @GetMapping("/staff/monthly")
    public Report getStaffMonthlyReport(@RequestParam("staffId") int staffId,
                                        @RequestParam("month") int month,
                                        @RequestParam("year") int year) {
        User staff = userRepository.findById(staffId).orElseThrow(() -> new RuntimeException("User not found!"));
        LocalDateTime start = LocalDate.of(year, month, 1).atStartOfDay();
        LocalDateTime end = start.plusMonths(1);
        List<Sale> sales = saleRepository.findByCreatedByAndSaleDateBetween(staff, start, end);
        return buildReport(sales);
    }

    // ✅ Common function to build report
    private Report buildReport(List<Sale> sales) {
        double totalAmount = sales.stream().mapToDouble(Sale::getTotalAmount).sum();
        int totalItems = sales.stream().mapToInt(Sale::getQty).sum();

        // 🔹 Enrich each Sale with extra details
        for (Sale sale : sales) {
            if (sale.getCreatedBy() != null) {
                // StaffId + StaffName for dropdown clarity
                sale.setStaffName(sale.getCreatedBy().getId() + " - " + sale.getCreatedBy().getName());
            }
            if (sale.getProduct() != null) {
                sale.setProductName(sale.getProduct().getName());
                sale.setUnitPrice(sale.getProduct().getPurchasePrice()); // ✅ Actual product price
            }
            if (sale.getCustomer() != null) {
                sale.setCustomerName(sale.getCustomer().getCustomerName());
            }
            if (sale.getSaleDate() != null) {
                sale.setDate(sale.getSaleDate().toLocalDate().toString());
            }
            if (sale.getBillId() != null) {
                sale.setInvoiceNo(sale.getBillId());
            }
        }

        return new Report(totalAmount, totalItems, sales);
    }
}
