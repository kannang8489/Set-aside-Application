package com.darts.web.dto;

/**
 * Request DTO for the {@code POST /api/v1/auth/login} endpoint.
 *
 * <p>Carries the username and raw (unhashed) password submitted by the
 * client. The password is verified against the BCrypt hash stored in
 * PostgreSQL and is never logged or persisted.
 */
public class LoginRequest {

    private String username;
    private String password;

    // -----------------------------------------------------------------------
    // Constructors
    // -----------------------------------------------------------------------

    public LoginRequest() {
    }

    public LoginRequest(String username, String password) {
        this.username = username;
        this.password = password;
    }

    // -----------------------------------------------------------------------
    // Accessors
    // -----------------------------------------------------------------------

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
