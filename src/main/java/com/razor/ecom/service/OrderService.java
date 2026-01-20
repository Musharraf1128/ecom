package com.razor.ecom.service;

import com.razor.ecom.model.*;
import com.razor.ecom.repository.OrderItemRepository;
import com.razor.ecom.repository.OrderRepository;
import com.razor.ecom.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {
    
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final PaymentRepository paymentRepository;
    private final CartService cartService;
    private final ProductService productService;
    
    @Transactional
    public Order createOrder(String userId) {
        log.info("Creating order for user: {}", userId);
        
        // Get cart items
        List<CartItem> cartItems = cartService.getCartItems(userId);
        if (cartItems.isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }
        
        // Validate stock and calculate total
        double totalAmount = 0.0;
        List<OrderItem> orderItems = new ArrayList<>();
        
        for (CartItem cartItem : cartItems) {
            Product product = productService.getProductById(cartItem.getProductId());
            
            // Check stock
            if (product.getStock() < cartItem.getQuantity()) {
                throw new RuntimeException("Insufficient stock for product: " + product.getName() + 
                        ". Available: " + product.getStock() + ", Requested: " + cartItem.getQuantity());
            }
            
            // Calculate amount
            double itemTotal = product.getPrice() * cartItem.getQuantity();
            totalAmount += itemTotal;
            
            // Create order item (will be saved after order is created)
            OrderItem orderItem = new OrderItem();
            orderItem.setProductId(product.getId());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setPrice(product.getPrice()); // Capture current price
            orderItems.add(orderItem);
        }
        
        // Create order
        Order order = new Order();
        order.setUserId(userId);
        order.setTotalAmount(totalAmount);
        order.setStatus(Order.OrderStatus.CREATED);
        Order savedOrder = orderRepository.save(order);
        log.info("Created order: {} with total amount: {}", savedOrder.getId(), totalAmount);
        
        // Save order items
        for (OrderItem orderItem : orderItems) {
            orderItem.setOrderId(savedOrder.getId());
            orderItemRepository.save(orderItem);
            
            // Reduce stock
            productService.updateStock(orderItem.getProductId(), -orderItem.getQuantity());
        }
        
        // Clear cart
        cartService.clearCart(userId);
        log.info("Cart cleared for user: {}", userId);
        
        return savedOrder;
    }
    
    public Order getOrderById(String orderId) {
        log.info("Fetching order: {}", orderId);
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found with ID: " + orderId));
    }
    
    public List<OrderItem> getOrderItems(String orderId) {
        log.info("Fetching order items for order: {}", orderId);
        return orderItemRepository.findByOrderId(orderId);
    }
    
    public Payment getOrderPayment(String orderId) {
        log.info("Fetching payment for order: {}", orderId);
        return paymentRepository.findByOrderId(orderId).orElse(null);
    }
    
    @Transactional
    public void updateOrderStatus(String orderId, Order.OrderStatus status) {
        log.info("Updating order {} status to: {}", orderId, status);
        Order order = getOrderById(orderId);
        order.setStatus(status);
        orderRepository.save(order);
    }
    
    public List<Order> getUserOrders(String userId) {
        log.info("Fetching orders for user: {}", userId);
        return orderRepository.findByUserId(userId);
    }
}
