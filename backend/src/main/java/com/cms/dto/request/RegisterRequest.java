package com.cms.dto.request;

import com.cms.entity.enums.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterRequest {

    @NotBlank(message = "Username is required")
    @Size(min = 4, max = 50, message = "Username must be 4-50 characters")
    private String username;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;

    @NotBlank(message = "Full name is required")
    private String fullName;

    @NotBlank(message = "Phone number is required")
    private String phone;

    // Only CUSTOMER or AGENT (Delivery Person) may be selected at registration.
    // ADMIN accounts cannot be created through this endpoint.
    @NotNull(message = "Please select a role (Customer or Delivery Person)")
    private Role role;

    private String address;
    private String city;
    private String state;
    private String pincode;

    // Optional: only used when registering as a Delivery Person (AGENT)
    private String vehicleNumber;

    // Optional short message shown/stored at registration time
    // (e.g. "Looking forward to fast deliveries!")
    private String registrationMessage;
}
