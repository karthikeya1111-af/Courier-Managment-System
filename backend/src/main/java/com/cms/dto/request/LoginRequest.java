package com.cms.dto.request;

import com.cms.entity.enums.Role;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class LoginRequest {

    @NotBlank(message = "Username or email is required")
    private String username;

    @NotBlank(message = "Password is required")
    private String password;

    @NotNull(message = "Please select a role (Customer, Admin, or Delivery Person)")
    private Role role;
}
