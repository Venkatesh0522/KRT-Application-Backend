package com.example.demo.repository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;
import com.example.demo.model.Sale;
import com.example.demo.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface SaleRepository  extends JpaRepository<Sale, Integer> {
    // All sales within a date range
    List<Sale> findBySaleDateBetween(LocalDateTime from, LocalDateTime to);

    List<Sale> findByBillId(String billId);

    // Expired sales
    List<Sale> findByExpiryDateBefore(LocalDate date);

    // Staff-specific sales within a date range
    List<Sale> findByCreatedByAndSaleDateBetween(User user, LocalDateTime from, LocalDateTime to);
    @Modifying
    @Transactional
    @Query("UPDATE Sale s SET s.createdBy = NULL WHERE s.createdBy.id = :userId")
    void clearCreatedByForUser(Long userId);


    // 🔹 Search by billId, customer name or mobile (case-insensitive)
    List<Sale> findByBillIdContainingOrCustomer_CustomerNameContainingIgnoreCaseOrCustomer_MobileContaining(
            String billId,
            String customerName,
            String mobile
    );
}
