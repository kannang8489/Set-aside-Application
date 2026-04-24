package com.darts.web.controller;

import com.darts.core.domain.AppUser;
import com.darts.core.domain.Role;
import com.darts.core.repository.AppUserRepository;
import com.darts.core.repository.RoleRepository;
import com.darts.metadata.dto.BaseResponseDto;
import com.darts.web.dto.LoginRequest;
import com.darts.web.dto.LoginResponse;
import com.darts.web.dto.RegisterRequest;
import com.darts.web.security.JwtTokenProvider;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

/**
 * REST controller that exposes user authentication and registration
 * endpoints under {@code /api/v1/auth}.
 *
 * <p>These endpoints are publicly accessible (no JWT required) and are
 * explicitly permitted in {@link com.darts.web.security.SecurityConfig}.
 *
 * <ul>
 *   <li>{@code POST /api/v1/auth/login}    — authenticate and receive a JWT.</li>
 *   <li>{@code POST /api/v1/auth/register} — create a new user account.</li>
 * </ul>
 */
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final AppUserRepository     userRepository;
    private final RoleRepository        roleRepository;
    private final PasswordEncoder       passwordEncoder;
    private final JwtTokenProvider      jwtTokenProvider;

    public AuthController(AuthenticationManager authenticationManager,
                          AppUserRepository userRepository,
                          RoleRepository roleRepository,
                          PasswordEncoder passwordEncoder,
                          JwtTokenProvider jwtTokenProvider) {
        this.authenticationManager = authenticationManager;
        this.userRepository        = userRepository;
        this.roleRepository        = roleRepository;
        this.passwordEncoder       = passwordEncoder;
        this.jwtTokenProvider      = jwtTokenProvider;
    }

    // -----------------------------------------------------------------------
    // Endpoints
    // -----------------------------------------------------------------------

    /**
     * Authenticates a user and returns a signed JWT.
     *
     * @param request login credentials
     * @return 200 OK with {@link LoginResponse} containing the token, or
     *         401 if credentials are invalid
     */
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String token = jwtTokenProvider.generateToken(authentication);

        List<String> roles = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());

        return ResponseEntity.ok(new LoginResponse(token, authentication.getName(), roles));
    }

    /**
     * Registers a new user account with the default {@code ROLE_USER} role.
     * The raw password is BCrypt-hashed before storage.
     *
     * @param request registration details
     * @return 201 Created with a success envelope, or 409 Conflict if the
     *         username is already taken
     */
    @PostMapping("/register")
    public ResponseEntity<BaseResponseDto<String>> register(
            @RequestBody RegisterRequest request) {

        if (userRepository.existsByUsername(request.getUsername())) {
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(BaseResponseDto.fail(
                            "Username '" + request.getUsername() + "' is already taken."));
        }

        Role userRole = roleRepository.findByName("ROLE_USER")
                .orElseGet(() -> roleRepository.save(new Role("ROLE_USER")));

        AppUser newUser = new AppUser(
                request.getUsername(),
                passwordEncoder.encode(request.getPassword()),
                request.getEmail(),
                request.getFullName()
        );
        newUser.addRole(userRole);
        userRepository.save(newUser);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(BaseResponseDto.ok(
                        request.getUsername(),
                        "User registered successfully."));
    }
}
