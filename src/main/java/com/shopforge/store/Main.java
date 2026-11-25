package com.shopforge.store;

import com.shopforge.store.auth.AuthService;
import com.shopforge.store.auth.dto.LoginRequest;
import com.shopforge.store.auth.dto.AuthResponse;
import com.shopforge.store.exception.InsufficientFundsException;
import com.shopforge.store.model.Product;
import com.shopforge.store.model.User;
import com.shopforge.store.service.CartService;
import com.shopforge.store.service.OrderService;
import com.shopforge.store.service.ProductService;
import com.shopforge.store.service.UserService;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

@SpringBootApplication
public class Main {
    public static void main(String[] args) throws InsufficientFundsException {
        ConfigurableApplicationContext context = SpringApplication.run(Main.class, args);
        UserService userService = context.getBean(UserService.class);
        ProductService productService = context.getBean(ProductService.class);
        OrderService orderService = context.getBean(OrderService.class);
        CartService cartService = context.getBean(CartService.class);
        AuthService authService = context.getBean(AuthService.class);
        List<Product> cartProducts = new ArrayList<>();
        Scanner scanner = new Scanner(System.in);

        boolean running = true;
        Optional<User> currentUser = Optional.empty();
        System.out.println("DB_URL=" + System.getenv("DB_URL"));

        while (running) {
            if (currentUser.isEmpty()) {
                System.out.println("0. Login");
            } else {
                System.out.println("You are logged in as " + currentUser.get().getUsername());
            }
            System.out.println("1. View Balance");
            System.out.println("2. Add money");
            System.out.println("3. Take out money");
            System.out.println("4. Buy products");
            System.out.println("5. Checkout");
            System.out.println("6. Create product");
            System.out.println("7. Register");
            System.out.println("8. Exit");

            int choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 0:
                    System.out.println("Enter your username");
                    String loginUsername = scanner.nextLine();
                    System.out.println("Enter your password");
                    String loginPassword = scanner.nextLine();
                    LoginRequest loginRequest = new LoginRequest(loginUsername, loginPassword);
                    try {
                        AuthResponse authResponse = userService.login(loginRequest);
                        System.out.println(authResponse.message() + authResponse.username());
                        currentUser = userService.getUserByUsername(loginUsername);
                    } catch (IllegalArgumentException e) {
                        System.out.println(e.getMessage());
                    }
                    break;
                case 1:
                    if (currentUser.isEmpty()) {
                        System.out.println("You have to login first");
                    } else {
                        System.out.println("Current balance is: " + userService.getBalance(currentUser.get().getId()));
                    }
                    break;
                case 2:
                    if (currentUser.isEmpty()) {
                        System.out.println("You have to login first");
                    } else {
                        try {
                            Long currentUserId = currentUser.get().getId();
                            System.out.println("Enter the amount to deposit:");
                            BigDecimal depositAmount = scanner.nextBigDecimal();
                            userService.depositMoney(currentUserId, depositAmount);
                        } catch (RuntimeException e) {
                            System.out.println("Transaction failed!: " + e.getMessage());
                        }
                    }
                    break;
                case 3:
                    if (currentUser.isEmpty()) {
                        System.out.println("You have to login first");
                    } else {
                        try {
                            Long currentUserId = currentUser.get().getId();
                            System.out.println("Enter withdraw amount: ");
                            BigDecimal withdrawAmount = scanner.nextBigDecimal();
                            userService.withdrawMoney(currentUserId, withdrawAmount);
                        } catch (RuntimeException e) {
                            System.out.println("Transaction failed! " + e.getMessage());
                        }
                    }
                    break;
                case 4:
                    if (currentUser.isEmpty()) {
                        System.out.println("You have to login first");
                    } else {
                        System.out.println("Product list:");
                        System.out.println("====================");
                        List<Product> allProducts = productService.getProducts();
                        for (int index = 0; index < allProducts.size(); index++) {
                            Product product = allProducts.get(index);
                            System.out.println(index + 1 + ". " + product.getName() + " " + product.getPrice() + "$ " + product.getQuantity());
                        }
                        System.out.println("====================");

                        System.out.println("Which number?");
                        int selectedProductNumber = scanner.nextInt();
                        System.out.println("how many");
                        int selectedQuantity = scanner.nextInt();
                        Product selectedProduct = allProducts.get(selectedProductNumber - 1);
                        selectedProduct.setQuantity(selectedQuantity);
                        cartProducts.add(selectedProduct);
                    }
                    break;
                case 5:
                    if (currentUser.isEmpty() || cartProducts.isEmpty()) {
                        System.out.println("You have to be logged in and have items in the cart");
                    } else {
                        orderService.checkOut(currentUser.get().getId(), cartProducts);
                    }
                    break;
                case 6:
                    System.out.println("Enter product name");
                    String productName = scanner.nextLine();

                    System.out.println("Enter product price");
                    BigDecimal productPrice = scanner.nextBigDecimal();

                    System.out.println("How many of these products do you want to create?");
                    int productQuantity = scanner.nextInt();
                    try {
                        productService.createProduct(productName, productPrice, productQuantity);
                    } catch (RuntimeException e) {
                        System.out.println("Product creation failed: " + e.getMessage());
                    }
                    break;
                case 7:
                    System.out.println("Enter your username:");
                    String registerUsername = scanner.nextLine();
                    System.out.println("Enter balance:");
                    BigDecimal registerBalance = scanner.nextBigDecimal();
                    scanner.nextLine();
                    System.out.println("Enter password:");
                    String registerPassword = scanner.nextLine();
                    userService.createUser(registerUsername, registerPassword, registerBalance);
                    break;
                case 8:
                    running = false;
                    break;
                default:
                    System.out.println("Invalid option");
            }
        }
        scanner.close();
    }
}