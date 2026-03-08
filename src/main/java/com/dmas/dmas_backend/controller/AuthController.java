package com.dmas.dmas_backend.controller;

import com.dmas.dmas_backend.model.User;
import com.dmas.dmas_backend.model.Role;
import com.dmas.dmas_backend.repository.UserRepository;
import com.dmas.dmas_backend.security.JwtUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "*")
public class AuthController {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    
    public AuthController(UserRepository userRepository, PasswordEncoder passwordEncoder,
                         AuthenticationManager authenticationManager, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
    }
    
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody User user) {
        if (userRepository.existsByEmail(user.getEmail())) {
            return ResponseEntity.badRequest().body(Map.of("error", "Email already exists"));
        }
         // Check if these fields are present
        if (user.getFullName() == null || user.getPhoneNumber() == null || user.getRegion() == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Missing required fields"));
        }
        // Sanitize role: never allow public registration to create ADMIN users
        Role requestedRole = user.getRole();
        if (requestedRole == null) {
            requestedRole = Role.CITIZEN;
        }
        if (requestedRole == Role.ADMIN) {
            requestedRole = Role.CITIZEN;
        }
        user.setRole(requestedRole);

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setCreatedAt(LocalDateTime.now());
        user.setActive(true);

        User savedUser = userRepository.save(user);
        
        return ResponseEntity.ok(Map.of(
            "message", "Registration successful",
            "userId", savedUser.getId()
        ));
    }
    
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> credentials) {
        String email = credentials.get("email");
        String password = credentials.get("password");
        
        try {
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, password));
            
            User user = userRepository.findByEmail(email).orElseThrow();
            user.setLastLogin(LocalDateTime.now());
            userRepository.save(user);
            
            String token = jwtUtil.generateToken(email);
            
            Map<String, Object> response = new HashMap<>();
            response.put("token", token);
            response.put("userId", user.getId());
            response.put("email", user.getEmail());
            response.put("role", user.getRole());
            response.put("fullName", user.getFullName());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", "Invalid credentials"));
        }
    }
    
    @GetMapping("/health")
    public String health() {
        return "DMAS API is running!";
    }
    
    
}