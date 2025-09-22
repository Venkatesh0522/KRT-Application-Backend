package com.example.demo.controller;

import com.example.demo.model.Sale;
import com.example.demo.model.Product;
import com.example.demo.model.User;
import com.example.demo.model.Customer;

import com.example.demo.repository.SaleRepository;
import com.example.demo.repository.ProductRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.CustomerRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

@RestController
@RequestMapping("/api/sales")
public class SaleController {


    @Autowired
    private SaleRepository saleRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CustomerRepository customerRepository;

    // ✅ Create Sale
    @PostMapping
    public Sale createSale(@RequestBody Sale sale,
                           @RequestParam int userId,
                           @RequestParam int customerId) {

        Integer productId = (sale.getProduct() != null) ? sale.getProduct().getId() : null;
        if (productId == null) {
            throw new RuntimeException("❌ Product ID must be provided in request!");
        }

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("❌ Product not found with ID: " + productId));

        if (sale.getQty() <= 0) {
            throw new RuntimeException("❌ Sale quantity must be greater than 0!");
        }

        if (product.getQty() < sale.getQty()) {
            throw new RuntimeException("❌ Not enough stock available! Current stock: " + product.getQty());
        }

        // 🔹 Find User
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("❌ User not found with ID: " + userId));

        // 🔹 Find Customer
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("❌ Customer not found with ID: " + customerId));

        // Reduce stock
        product.setQty(product.getQty() - sale.getQty());
        productRepository.save(product);

        // Calculate total
        sale.setTotalAmount(product.getSalesPrice() * sale.getQty());

        // Attach product + user + customer
        sale.setProduct(product);
        sale.setCreatedBy(user);
        sale.setCustomer(customer);

        // 🔹 Ensure BillId is present
        if (sale.getBillId() == null || sale.getBillId().trim().isEmpty()) {
            String datePart = java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.BASIC_ISO_DATE);
            String uniquePart = String.valueOf(System.currentTimeMillis()).substring(8);
            sale.setBillId("BILL-" + datePart + "-" + uniquePart);
        }

        // Expiry
        if (product.getExpiryDurationMonths() != null && product.getExpiryDurationMonths() > 0) {
            sale.setExpiryDate(sale.getSaleDate().toLocalDate()
                    .plusMonths(product.getExpiryDurationMonths()));
        }

        return saleRepository.save(sale);
    }

    // ✅ Get all sales
    @GetMapping
    public List<Sale> getAllSales() {
        return saleRepository.findAll();
    }

    // ✅ Get sale by ID
    @GetMapping("/{id}")
    public Sale getSaleById(@PathVariable int id) {
        return saleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("❌ Sale not found with ID: " + id));
    }

    // ✅ Get all sales by Bill ID
    @GetMapping("/bill/{billId}")
    public List<Sale> getSalesByBillId(@PathVariable String billId) {
        return saleRepository.findByBillId(billId);
    }
    @GetMapping("/search")
    public List<Map<String, Object>> searchBills(@RequestParam String query) {
        List<Sale> sales = saleRepository
                .findByBillIdContainingOrCustomer_CustomerNameContainingIgnoreCaseOrCustomer_MobileContaining(
                        query, query, query);

        Map<String, Map<String, Object>> grouped = new HashMap<>();

        for (Sale s : sales) {
            grouped.putIfAbsent(s.getBillId(), new HashMap<>() {{
                put("billId", s.getBillId());
                put("customerId", s.getCustomer().getId());
                put("customerName", s.getCustomer().getCustomerName());
                put("mobile", s.getCustomer().getMobile());
                put("saleDate", s.getSaleDate());
                put("total", 0.0);
                put("products", new ArrayList<Map<String, Object>>());
            }});

            Map<String, Object> billData = grouped.get(s.getBillId());

            // ✅ Add product details
            List<Map<String, Object>> products = (List<Map<String, Object>>) billData.get("products");
            Map<String, Object> productData = new HashMap<>();
            productData.put("partNo", s.getProduct().getPartNo());
            productData.put("name", s.getProduct().getName());
            productData.put("qty", s.getQty());
            productData.put("price", s.getProduct().getSalesPrice());
            productData.put("amount", s.getTotalAmount());
            products.add(productData);

            // ✅ Update total
            double currentTotal = (double) billData.get("total");
            billData.put("total", currentTotal + s.getTotalAmount());
        }

        return new ArrayList<>(grouped.values());
    }
    // 📄 Get full bill by billId
    @GetMapping("/{billId}")
    public Sale getBillById(@PathVariable String billId) {
        return saleRepository.findAll()
                .stream()
                .filter(s -> s.getBillId().equalsIgnoreCase(billId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Bill not found: " + billId));
    }
}
