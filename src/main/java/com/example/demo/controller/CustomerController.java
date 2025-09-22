package com.example.demo.controller;

import com.example.demo.model.Customer;
import com.example.demo.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
@CrossOrigin(origins = "http://localhost:5173")
public class CustomerController {

    @Autowired
    private CustomerRepository customerRepository;

    // ➕ Create or reuse customer (prevent duplicate mobile)
    @PostMapping
    public Customer createOrGetCustomer(@RequestBody Customer customer) {
        // Check if a customer already exists with same mobile
        return customerRepository.findByMobile(customer.getMobile())
                .orElseGet(() -> customerRepository.save(customer));
    }

    // 📋 Get all customers
    @GetMapping
    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    // 🔎 Get single customer by ID
    @GetMapping("/{id}")
    public Customer getCustomerById(@PathVariable int id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("❌ Customer not found with id " + id));
    }

    // 🔎 Search by mobile number
    @GetMapping("/search")
    public Customer searchByMobile(@RequestParam String mobile) {
        return customerRepository.findByMobile(mobile)
                .orElseThrow(() -> new RuntimeException("❌ Customer not found with mobile: " + mobile));
    }

    // ✏️ Update customer
    @PutMapping("/{id}")
    public Customer updateCustomer(@PathVariable int id, @RequestBody Customer updated) {
        return customerRepository.findById(id).map(c -> {
            c.setCustomerName(updated.getCustomerName());
            c.setMobile(updated.getMobile());
            return customerRepository.save(c);
        }).orElseThrow(() -> new RuntimeException("❌ Customer not found with id " + id));
    }

    // 🗑️ Delete customer
    @DeleteMapping("/{id}")
    public String deleteCustomer(@PathVariable int id) {
        customerRepository.deleteById(id);
        return "✅ Customer with ID " + id + " deleted successfully!";
    }
}