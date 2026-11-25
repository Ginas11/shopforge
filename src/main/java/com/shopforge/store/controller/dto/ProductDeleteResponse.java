package com.shopforge.store.controller.dto;

import com.shopforge.store.model.Product;

public class ProductDeleteResponse {
    private Product product;
    private String message;

    public ProductDeleteResponse(Product product, String message){
        this.product = product;
        this.message = message;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
