package com.Medical.Pharmacy.Dto;

import jakarta.validation.constraints.*;
import lombok.Data;
@Data
public class RegisterRequest {
    @NotBlank
    @Size(min = 3, max = 20)
    private String username;

    @NotBlank
    @Size(min = 6)

    private String password;

    @Pattern(regexp = "ROLE_(USER|ADMIN)")
    private String role = "ROLE_USER";

    // Custom setter to trim whitespace
    public void setPassword(String password) {
        this.password = password.trim();
    }
}
