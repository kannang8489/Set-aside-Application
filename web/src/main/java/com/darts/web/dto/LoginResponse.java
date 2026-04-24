package com.darts.web.dto;

import java.util.List;

/**
 * Response DTO returned by the {@code POST /api/v1/auth/login} endpoint
 * on a successful authentication.
 *
 * <p>Contains the signed JWT that the client must include in subsequent
 * requests as {@code Authorization: Bearer <token>}.
 */
public class LoginResponse {

    private String       tokenType = "Bearer";
    private String       accessToken;
    private String       username;
    private List<String> roles;

    // -----------------------------------------------------------------------
    // Constructors
    // -----------------------------------------------------------------------

    public LoginResponse() {
    }

    public LoginResponse(String accessToken, String username, List<String> roles) {
        this.accessToken = accessToken;
        this.username    = username;
        this.roles       = roles;
    }

    // -----------------------------------------------------------------------
    // Accessors
    // -----------------------------------------------------------------------

    public String getTokenType() {
        return tokenType;
    }

    public void setTokenType(String tokenType) {
        this.tokenType = tokenType;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public List<String> getRoles() {
        return roles;
    }

    public void setRoles(List<String> roles) {
        this.roles = roles;
    }
}
