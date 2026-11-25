package com.shopforge.store.controller.dto;

import com.shopforge.store.model.User;

public class UserDeleteResponse {
    private String message;
    private User user;

    public UserDeleteResponse(String message, User user) {
        this.message = message;
        this.user = user;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }
}
