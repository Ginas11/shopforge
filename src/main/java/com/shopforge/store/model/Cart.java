package com.shopforge.store.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.List;

@Entity
@Table(name = "order_items")
public class Cart {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "order_id")
    private Order order;

    @ManyToOne
    @JoinColumn(name = "product_id")
    private Product product;

    @Column(nullable = false, precision = 6)
    private int quantity;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    public Cart() {}

    public Cart(Order order, List<Product> products) {
        this.order = order;
    }

    public Long getId() {return id;}

    public void setId(Long id) {this.id = id;}

    public Order getOrderId() {return order;}

    public void setOrderId(Order order) {this.order = order;}

    public Product getProductId() {return product;}

    public void setProductId(Product product) {this.product = product;}

    public int getQuantity() {return quantity;}

    public void setQuantity(int quantity) {this.quantity = quantity;}

    public BigDecimal getPrice() {return price;}

    public void setPrice(BigDecimal price) {this.price = price;}
}
