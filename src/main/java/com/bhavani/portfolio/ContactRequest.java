package com.bhavani.portfolio;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ContactRequest(
        @NotBlank(message = "Please enter your name") @Size(max = 100) String name,
        @NotBlank(message = "Please enter your email") @Email(message = "Please enter a valid email") @Size(max = 150) String email,
        @NotBlank(message = "Please write a message") @Size(min = 10, max = 2000, message = "Message must be 10-2000 characters") String message,
        String website // honeypot field: real visitors leave it empty
) {}
