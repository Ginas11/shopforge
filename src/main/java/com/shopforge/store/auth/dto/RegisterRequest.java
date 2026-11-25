package com.shopforge.store.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank
        @Size(max = 20, min = 3)
        String username,

        @NotBlank
        @Size(max = 72, min = 4)
        String password
) {}
