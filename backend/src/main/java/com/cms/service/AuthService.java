package com.cms.service;

import com.cms.dto.request.LoginRequest;
import com.cms.dto.request.RegisterRequest;
import com.cms.dto.response.AuthResponse;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
    AuthResponse refreshToken(String refreshToken);
    void logout(String username);

    /**
     * Returns true if a user is registered with the given email (used by the
     * "Forgot Password" flow to confirm the email before showing the
     * new-password form).
     */
    boolean emailExists(String email);

    /**
     * Resets the password for the account with the given email. Throws
     * ResourceNotFoundException if no account has that email.
     */
    void resetPassword(String email, String newPassword);
}
