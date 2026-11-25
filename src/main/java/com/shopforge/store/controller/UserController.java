package com.shopforge.store.controller;

import com.shopforge.store.controller.dto.UserDeleteResponse;
import com.shopforge.store.model.User;
import com.shopforge.store.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/users")
public class UserController {
    @Autowired
    private UserService userService;

    @GetMapping
    public ResponseEntity<List<User>> getAllUsers() {
        List<User> userList = userService.getAllUsers();
        if (!userList.isEmpty()) {
            return ResponseEntity.ok(userList);
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
        return userService.getUserById(id).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<User> createUser(@RequestBody User user) {
        User createdUser = userService.createUser(user.getUsername(), user.getPassword(), user.getBalance());
        return ResponseEntity.ok(createdUser);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<User> updateUserFields(@PathVariable Long id, @RequestBody User userUpdates) {
        return userService.updateUserFields(id, userUpdates).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<UserDeleteResponse> deleteUser(@PathVariable Long id) {
        return userService.deleteUser(id).map(user -> ResponseEntity.ok(new UserDeleteResponse("Successfully deleted", user))).orElse(ResponseEntity.notFound().build());
    }
}
