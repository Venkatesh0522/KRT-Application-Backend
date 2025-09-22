package com.example.demo.controller;

import com.example.demo.model.Product;
import com.example.demo.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    @Autowired
    private ProductRepository productRepository;

    // ✅ Add Product
    @PostMapping
    public Product addProduct(@RequestBody Product product) {
        // 🔎 check duplicate partNo
        productRepository.findByPartNo(product.getPartNo()).ifPresent(p -> {
            throw new RuntimeException("❌ Product with Part No " + product.getPartNo() + " already exists!");
        });

        // validations
        if (product.getName() == null || product.getName().isEmpty()) {
            throw new RuntimeException("❌ Product Name is required!");
        }
        if (product.getQty() <= 0) {
            throw new RuntimeException("❌ Quantity must be greater than 0");
        }
        if (product.getSalesPrice() <= 0) {
            throw new RuntimeException("❌ Sales Price must be greater than 0");
        }
        if (product.getPurchasePrice() <= 0) {
            throw new RuntimeException("❌ Purchase Price must be greater than 0");
        }
        if (product.getPurchasePrice() >= product.getSalesPrice()) {
            throw new RuntimeException("❌ Purchase Price must be less than Sales Price");
        }

        return productRepository.save(product);
    }

    // ✅ Get All Products
    @GetMapping
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    // ✅ Get Product by ID
    @GetMapping("/{id}")
    public Product getProductById(@PathVariable int id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("❌ Product not found with ID: " + id));
    }

    // ✅ Update Product
    @PutMapping("/{id}")
    public Product updateProduct(@PathVariable int id, @RequestBody Product updatedProduct) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("❌ Product not found with ID: " + id));

        product.setPartNo(updatedProduct.getPartNo());
        product.setName(updatedProduct.getName());
        product.setQty(updatedProduct.getQty());
        product.setSalesPrice(updatedProduct.getSalesPrice());
        product.setPurchasePrice(updatedProduct.getPurchasePrice());
        product.setLowStockAlert(updatedProduct.getLowStockAlert());
        product.setExpiryDurationMonths(updatedProduct.getExpiryDurationMonths());

        return productRepository.save(product);
    }

    // ✅ Delete Product
    @DeleteMapping("/{id}")
    public String deleteProduct(@PathVariable int id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("❌ Product not found with ID: " + id));

        productRepository.delete(product);
        return "✅ Product with ID " + id + " deleted!";
    }


}
