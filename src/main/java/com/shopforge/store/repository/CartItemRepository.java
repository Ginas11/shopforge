package com.shopforge.store.repository;

import com.shopforge.store.model.Cart;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CartItemRepository extends JpaRepository<Cart, Long> {}
