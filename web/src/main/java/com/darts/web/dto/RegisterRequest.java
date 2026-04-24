package com.darts.web.dto;

/**
 * Request DTO for the {@code POST /api/v1/auth/register} endpoint.
 *
 * <p>The raw {@code password} field is hashed with BCrypt in the controller
 * before being persisted; it is never stored or logged in plain text.
 */
public class RegisterRequest {

    private String username;
    private String password;
    private String fullName;
    private String email;

    // -----------------------------------------------------------------------
    // Constructors
    // -----------------------------------------------------------------------

    public RegisterRequest() {
    }

    public RegisterRequest(String username, String password, String fullName, String email) {
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.email = email;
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

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
