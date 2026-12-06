package com.cms.service.impl;

import com.cms.dto.request.LoginRequest;
import com.cms.dto.request.RegisterRequest;
import com.cms.dto.response.AuthResponse;
import com.cms.entity.Customer;
import com.cms.entity.DeliveryAgent;
import com.cms.entity.User;
import com.cms.entity.enums.AgentAvailability;
import com.cms.entity.enums.Role;
import com.cms.exception.BadRequestException;
import com.cms.exception.DuplicateResourceException;
import com.cms.exception.InvalidTokenException;
import com.cms.repository.CustomerRepository;
import com.cms.repository.DeliveryAgentRepository;
import com.cms.repository.UserRepository;
import com.cms.security.CustomUserDetailsService;
import com.cms.security.JwtUtil;
import com.cms.service.AuthService;
import com.cms.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final DeliveryAgentRepository deliveryAgentRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;
    private final NotificationService notificationService;

    @Override
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new DuplicateResourceException("Username already taken");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email already registered");
        }

        if (request.getRole() == Role.ADMIN) {
            throw new BadRequestException("Admin accounts cannot be created through registration. " +
                    "An existing account must be promoted to Admin directly in the database.");
        }

        Role role = request.getRole() != null ? request.getRole() : Role.CUSTOMER;

        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .phone(request.getPhone())
                .role(role)
                .enabled(true)
                .build();
        user = userRepository.save(user);

        if (role == Role.AGENT) {
            DeliveryAgent agent = DeliveryAgent.builder()
                    .user(user)
                    .fullName(request.getFullName())
                    .vehicleNumber(request.getVehicleNumber())
                    .serviceArea(request.getCity())
                    .availability(AgentAvailability.AVAILABLE)
                    .registrationMessage(request.getRegistrationMessage())
                    .build();
            deliveryAgentRepository.save(agent);
        } else {
            Customer customer = Customer.builder()
                    .user(user)
                    .fullName(request.getFullName())
                    .defaultAddress(request.getAddress())
                    .city(request.getCity())
                    .state(request.getState())
                    .pincode(request.getPincode())
                    .registrationMessage(request.getRegistrationMessage())
                    .build();
            customerRepository.save(customer);
        }

        String welcomeMessage = "Welcome to CMS, " + request.getFullName() + "! Your "
                + (role == Role.AGENT ? "Delivery Person" : "Customer") + " account has been created successfully.";
        notificationService.create(user.getId(), welcomeMessage, "REGISTRATION");

        return buildAuthResponse(user, request.getFullName());
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));

        User user = userDetailsService.loadEntityByUsername(request.getUsername());

        if (request.getRole() != null && user.getRole() != request.getRole()) {
            throw new BadRequestException("This account is not registered as " + roleLabel(request.getRole())
                    + ". Please select the correct role and try again.");
        }

        String fullName = resolveFullName(user);
        return buildAuthResponse(user, fullName);
    }

    private String roleLabel(Role role) {
        return switch (role) {
            case ADMIN -> "Admin";
            case CUSTOMER -> "Customer";
            case AGENT -> "Delivery Person";
        };
    }

    @Override
    public AuthResponse refreshToken(String refreshToken) {
        String tokenType;
        String username;
        try {
            tokenType = jwtUtil.extractTokenType(refreshToken);
            username = jwtUtil.extractUsername(refreshToken);
        } catch (Exception ex) {
            throw new InvalidTokenException("Invalid or expired refresh token");
        }

        if (!"REFRESH".equals(tokenType)) {
            throw new InvalidTokenException("Provided token is not a refresh token");
        }

        User user = userDetailsService.loadEntityByUsername(username);
        UserDetails userDetails = userDetailsService.loadUserByUsername(username);

        if (!jwtUtil.isTokenValid(refreshToken, userDetails)) {
            throw new InvalidTokenException("Invalid or expired refresh token");
        }

        String fullName = resolveFullName(user);
        return buildAuthResponse(user, fullName);
    }

    @Override
    public void logout(String username) {
        // Stateless JWT: logout is handled client-side by discarding tokens.
        // Hook available here for token blacklisting if required in the future.
    }

    @Override
    public boolean emailExists(String email) {
        return userRepository.existsByEmail(email);
    }

    @Override
    public void resetPassword(String email, String newPassword) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new com.cms.exception.ResourceNotFoundException(
                        "No account found with that email address"));
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    private AuthResponse buildAuthResponse(User user, String fullName) {
        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getUsername());
        String accessToken = jwtUtil.generateAccessToken(userDetails, user.getId(), user.getRole().name());
        String refreshToken = jwtUtil.generateRefreshToken(userDetails, user.getId());

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .userId(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .role(user.getRole().name())
                .fullName(fullName)
                .build();
    }

    private String resolveFullName(User user) {
        return switch (user.getRole()) {
            case CUSTOMER -> customerRepository.findByUserId(user.getId())
                    .map(Customer::getFullName).orElse(user.getUsername());
            case ADMIN -> "Administrator";
            case AGENT -> deliveryAgentRepository.findByUserId(user.getId())
                    .map(agent -> agent.getFullName()).orElse(user.getUsername());
        };
    }
}
