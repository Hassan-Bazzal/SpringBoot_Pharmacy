package com.Medical.Pharmacy.Controller;

import com.Medical.Pharmacy.Model.User;
import com.Medical.Pharmacy.Repository.UserRepository;
import com.Medical.Pharmacy.Security.JwtUtil;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${jwt.expirationMs}")
    private long expirationMs;

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@RequestBody Map<String, String> loginRequest) {
        try {
            System.out.println("Login attempt for: " + loginRequest.get("username"));

            Authentication auth = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.get("username"),
                            loginRequest.get("password")
                    )
            );
            System.out.println("Authentication successful");

            UserDetails ud = (UserDetails) auth.getPrincipal();
            String role = ud.getAuthorities().iterator().next().getAuthority();
            System.out.println("User role: " + role);

            String token = jwtUtil.generateToken(ud.getUsername(), role);
            System.out.println("Generated token: " + token);

            Map<String, String> resp = new HashMap<>();
            resp.put("token", token);
            resp.put("expires_in", String.valueOf(expirationMs));
            return ResponseEntity.ok(resp);

        } catch (Exception e) {
            System.out.println("Login failed: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(401).build();
        }
    }
    @GetMapping("/test-token")
    public ResponseEntity<?> testTokenGeneration() {
        try {
            String testToken = jwtUtil.generateToken("testuser", "ROLE_ADMIN");
            return ResponseEntity.ok(Collections.singletonMap("token", testToken));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Token generation failed: " + e.getMessage());
        }
    }
    @PostMapping("/test-auth")
    public ResponseEntity<?> testAuth(@RequestBody Map<String,String> credentials) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            credentials.get("username"),
                            credentials.get("password")
                    )
            );
            return ResponseEntity.ok("Authentication successful");
        } catch (Exception e) {
            return ResponseEntity.status(401).body("Authentication failed");
        }
    }

    @GetMapping("/test-jwt")
    public ResponseEntity<?> testJwt() {
        String token = jwtUtil.generateToken("testuser", "ROLE_ADMIN");
        return ResponseEntity.ok().body(Collections.singletonMap("token", token));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody User user) {
        // 1) Validation
        if (user.getUsername() == null || user.getUsername().isBlank()) {
            return ResponseEntity.badRequest().body("Username is required");
        }
        if (user.getPassword() == null || user.getPassword().length() < 6) {
            return ResponseEntity.badRequest().body("Password must be at least 6 characters");
        }

        // 2) Duplicate check
        if (userRepository.findByUsername(user.getUsername()).isPresent()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("User already exists");
        }

        // 3) Encode password
        String rawRole = user.getRole();
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // 4) Assign role
        if (rawRole == null || rawRole.isBlank()) {
            user.setRole("ROLE_USER");
        } else {
            String normalized = rawRole.toUpperCase();
            if (!"ROLE_USER".equals(normalized) && !"ROLE_ADMIN".equals(normalized)) {
                return ResponseEntity.badRequest()
                        .body("Invalid role: must be ROLE_USER or ROLE_ADMIN");
            }
            user.setRole(normalized);
        }

        // 5) Persist
        userRepository.save(user);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body("User registered successfully");
    }

    @PostMapping("/change-password")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<String> changePassword(@RequestBody Map<String, String> req, Principal principal) {
        String currentPassword = req.get("currentPassword");
        String newPassword = req.get("newPassword");
        String username = principal.getName(); // Get username from the token

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));

        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            return ResponseEntity.badRequest().body("Current password is incorrect");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        return ResponseEntity.ok("Password changed successfully");
    }

}
