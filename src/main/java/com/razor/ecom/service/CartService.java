package com.razor.ecom.service;

import com.razor.ecom.dto.AddToCartRequest;
import com.razor.ecom.model.CartItem;
import com.razor.ecom.model.Product;
import com.razor.ecom.repository.CartItemRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class CartService {
    
    private final CartItemRepository cartItemRepository;
    private final ProductService productService;
    
    @Transactional
    public CartItem addToCart(AddToCartRequest request) {
        log.info("Adding to cart: userId={}, productId={}, quantity={}", 
                request.getUserId(), request.getProductId(), request.getQuantity());
        
        // Validate product exists and has sufficient stock
        Product product = productService.getProductById(request.getProductId());
        
        // Check if item already exists in cart
        Optional<CartItem> existingItem = cartItemRepository
                .findByUserIdAndProductId(request.getUserId(), request.getProductId());
        
        if (existingItem.isPresent()) {
            // Update quantity
            CartItem cartItem = existingItem.get();
            int newQuantity = cartItem.getQuantity() + request.getQuantity();
            
            // Validate stock
            if (newQuantity > product.getStock()) {
                throw new RuntimeException("Insufficient stock. Available: " + product.getStock());
            }
            
            cartItem.setQuantity(newQuantity);
            log.info("Updated cart item quantity to {}", newQuantity);
            return cartItemRepository.save(cartItem);
        } else {
            // Validate stock
            if (request.getQuantity() > product.getStock()) {
                throw new RuntimeException("Insufficient stock. Available: " + product.getStock());
            }
            
            // Create new cart item
            CartItem cartItem = new CartItem();
            cartItem.setUserId(request.getUserId());
            cartItem.setProductId(request.getProductId());
            cartItem.setQuantity(request.getQuantity());
            log.info("Created new cart item");
            return cartItemRepository.save(cartItem);
        }
    }
    
    public List<CartItem> getCartItems(String userId) {
        log.info("Fetching cart items for user: {}", userId);
        return cartItemRepository.findByUserId(userId);
    }
    
    @Transactional
    public void clearCart(String userId) {
        log.info("Clearing cart for user: {}", userId);
        cartItemRepository.deleteByUserId(userId);
    }
}
