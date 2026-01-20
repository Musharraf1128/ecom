package com.razor.ecom.service;

import com.razor.ecom.model.Product;
import com.razor.ecom.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductService {
    
    private final ProductRepository productRepository;
    
    @Transactional
    public Product createProduct(Product product) {
        log.info("Creating product: {}", product.getName());
        return productRepository.save(product);
    }
    
    public List<Product> getAllProducts() {
        log.info("Fetching all products");
        return productRepository.findAll();
    }
    
    public Product getProductById(String id) {
        log.info("Fetching product by ID: {}", id);
        return productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with ID: " + id));
    }
    
    @Transactional
    public void updateStock(String productId, int quantityChange) {
        log.info("Updating stock for product {}: change = {}", productId, quantityChange);
        Product product = getProductById(productId);
        int newStock = product.getStock() + quantityChange;
        
        if (newStock < 0) {
            throw new RuntimeException("Insufficient stock for product: " + product.getName());
        }
        
        product.setStock(newStock);
        productRepository.save(product);
        log.info("Updated stock for product {}: new stock = {}", productId, newStock);
    }
    
    public List<Product> searchProducts(String query) {
        log.info("Searching products with query: {}", query);
        return productRepository.findByNameContainingIgnoreCase(query);
    }
}
