package com.shopforge.store.service;

import com.shopforge.store.model.Cart;
import com.shopforge.store.model.Order;
import com.shopforge.store.model.Product;
import com.shopforge.store.repository.CartItemRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class CartService {
    private final CartItemRepository cartRepository;

    public CartService(CartItemRepository cartRepository) {
        this.cartRepository = cartRepository;
    }

    public BigDecimal getCartTotalPrice(List<Product> products) {
        BigDecimal total = BigDecimal.ZERO;
        for (Product product : products) {
            total = total.add(product.getPrice().multiply(BigDecimal.valueOf(product.getQuantity())));
            System.out.println(total);
        }
        return total;
    }

    @Transactional
    public void createCart(Order order, List<Product> products) {
        for (Product product : products) {
            Cart cart = new Cart();
            cart.setOrderId(order);
            cart.setPrice(product.getPrice());
            cart.setQuantity(product.getQuantity());
            cart.setProductId(product);
            cartRepository.save(cart);
        }
    }
}
