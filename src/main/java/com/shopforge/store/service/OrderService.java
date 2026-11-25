package com.shopforge.store.service;

import com.shopforge.store.model.Order;
import com.shopforge.store.model.Product;
import com.shopforge.store.model.User;
import com.shopforge.store.repository.OrderRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class OrderService {
    private final UserService userService;
    private final CartService cartService;
    private final OrderRepository orderRepository;
    private final ProductService productService;

    public OrderService(UserService userService, CartService cartService, OrderRepository orderRepository, ProductService productService) {
        this.userService = userService;
        this.cartService = cartService;
        this.orderRepository = orderRepository;
        this.productService = productService;
    }

    @Transactional
    public Order createOrder(User user, BigDecimal totalPrice) {
        Order order = new Order(user, totalPrice);
        orderRepository.save(order);
        return order;
    }

    @Transactional
    public void checkOut(Long userId, List<Product> cartProducts) {
        User user = userService.getUserById(userId).orElseThrow(() -> new RuntimeException("User not found!"));
        BigDecimal totalPrice = cartService.getCartTotalPrice(cartProducts);
        Order order = createOrder(user, totalPrice);
        cartService.createCart(order, cartProducts);
        productService.reduceProductQuantity(cartProducts);
        userService.withdrawMoney(user.getId(), totalPrice);
        System.out.println("Checkout successful");
    }
}