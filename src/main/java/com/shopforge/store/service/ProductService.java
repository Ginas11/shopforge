package com.shopforge.store.service;

import com.shopforge.store.model.Product;
import com.shopforge.store.repository.ProductRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ProductService {
    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<Product> getProducts() {
        return productRepository.findAll();
    }

    public Product getProductsById(Long id) {
        return productRepository.findById(id).orElse(null);
    }

    @Transactional
    public Product createProduct(String name, BigDecimal price, int quantity) {
        Product product = new Product();
        product.setName(name);
        product.setPrice(price);
        product.setQuantity(quantity);
        return productRepository.save(product);
    }

    @Transactional
    public Product deleteProductById(Long id) {
        Product product = productRepository.findById(id).orElse(null);
        if (product != null) {
            productRepository.deleteById(id);
            return product;
        }
        return null;
    }

    @Transactional
    public void reduceProductQuantity(List<Product> products) {
        if (products == null || products.isEmpty()) {
            throw new RuntimeException("Empty product list");
        }
        for (Product product : products) {
            Product databaseProduct =
                    productRepository.findById(product.getId()).orElseThrow(() -> new IllegalArgumentException("Product was " + "not" + " found"));
            databaseProduct.setQuantity(databaseProduct.getQuantity() - product.getQuantity());
            System.out.println(product.getName());
        }
    }

    @Transactional
    public Product updateProduct(Long id, Product product) {
        Product currentProduct = productRepository.findById(id).orElse(null);
        if (currentProduct == null) {
            return null;
        }
        if (product.getName() != null) {
            currentProduct.setName(product.getName());
        }
        if (product.getPrice() != null && product.getPrice().compareTo(BigDecimal.ZERO) >= 0) {
            currentProduct.setPrice(product.getPrice());
        }
        if (product.getQuantity() != null) {
            currentProduct.setQuantity(product.getQuantity());
        }
        return productRepository.save(currentProduct);
    }
}
