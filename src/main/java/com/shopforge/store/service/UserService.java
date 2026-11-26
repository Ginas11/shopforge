package com.shopforge.store.service;

import com.shopforge.store.auth.dto.LoginRequest;
import com.shopforge.store.auth.dto.RegisterResponse;
import com.shopforge.store.model.User;
import com.shopforge.store.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public Optional<User> getUserById(long id) {
        return userRepository.findById(id);
    }

    public Optional<User> getUserByUsername(String username) {
        return userRepository.findUserByUsername(username);
    }

    @Transactional
    public User createUser(String username, String password, BigDecimal balance) {
        User newUser = new User(username, password, "email@email");
        newUser.setPassword(passwordEncoder.encode(newUser.getPassword()));
        return userRepository.save(newUser);
    }

    public BigDecimal getBalance(Long id) {
        User user = userRepository.findById(id).orElseThrow(() -> new RuntimeException("User not found!"));
        return user.getBalance();
    }

    @Transactional
    public void depositMoney(Long id, BigDecimal amount) {
        User user = userRepository.findById(id).orElseThrow(() -> new RuntimeException("User not found!"));
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Amount must be greater than 0");
        }
        BigDecimal newBalance = user.getBalance().add(amount);
        user.setBalance(newBalance);
        userRepository.save(user);
    }

    @Transactional
    public void withdrawMoney(Long userId, BigDecimal amount) {
        User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found!"));
        if (user.getBalance().compareTo(amount) >= 0) {
            BigDecimal newAmount = user.getBalance().subtract(amount);
            user.setBalance(newAmount);
            userRepository.save(user);
        }
        throw new RuntimeException("Insufficient funds");
    }

    @Transactional
    public Optional<User> updateUserFields(Long id, User userUpdates) {
        return userRepository.findById(id).map(existingUser -> {
            if (userUpdates.getUsername() != null) {
                existingUser.setUsername(userUpdates.getUsername());
            }
            if (userUpdates.getBalance() != null) {
                existingUser.setBalance(userUpdates.getBalance());
            }
            return userRepository.save(existingUser);
        });
    }

    @Transactional
    public Optional<User> deleteUser(Long id) {
        return userRepository.findById(id).map(user -> {
            userRepository.delete(user);
            return user;
        });
    }

    public RegisterResponse login(LoginRequest loginRequest) {
        return userRepository.findUserByUsername(loginRequest.username())
                .filter(user -> passwordEncoder.matches(loginRequest.password(), user.getPassword()))
                .map(user -> new RegisterResponse("Success, logged in as ", user.getUsername()))
                .orElseThrow(() -> new IllegalArgumentException("Invalid username or password"));
    }
}
