package com.re.btvn.controller;

import com.re.btvn.dto.AuthRequest;
import com.re.btvn.dto.AuthResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/api/auth")
public class  AuthController {

    private final PasswordEncoder passwordEncoder;
    
    // In-memory user database: key = username, value = hashed password
    private static final Map<String, String> userDatabase = new ConcurrentHashMap<>();

    @Autowired
    public AuthController(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
        // Pre-populate with a default user for testing if needed
        userDatabase.put("admin", passwordEncoder.encode("password123"));
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@RequestBody AuthRequest request) {
        String username = request.getUsername();
        String password = request.getPassword();

        if (username == null || username.trim().isEmpty() || password == null || password.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new AuthResponse("Username and password cannot be empty", null));
        }

        if (userDatabase.containsKey(username)) {
            return ResponseEntity.status(HttpStatus.CONFLICT) // HTTP 409
                    .body(new AuthResponse("Username already exists", username));
        }

        // Encrypt the password and save to the system database
        String encodedPassword = passwordEncoder.encode(password);
        userDatabase.put(username, encodedPassword);

        return ResponseEntity.status(HttpStatus.CREATED) // HTTP 201
                .body(new AuthResponse("Registration successful", username));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody AuthRequest request) {
        String username = request.getUsername();
        String password = request.getPassword();

        if (username == null || password == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new AuthResponse("Username and password are required", null));
        }

        String storedEncodedPassword = userDatabase.get(username);
        // Verify credentials with the hashed password
        if (storedEncodedPassword == null || !passwordEncoder.matches(password, storedEncodedPassword)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED) // HTTP 401
                    .body(new AuthResponse("Invalid username or password", null));
        }

        return ResponseEntity.ok() // HTTP 200
                .body(new AuthResponse("Login successful", username));
    }
}
