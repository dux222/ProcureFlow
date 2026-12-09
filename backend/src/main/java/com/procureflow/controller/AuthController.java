package com.procureflow.controller;

import com.procureflow.model.*;
import com.procureflow.repository.UserRepository;
import com.procureflow.security.JwtService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final UserRepository users; private final PasswordEncoder encoder; private final JwtService jwt;
    public AuthController(UserRepository users, PasswordEncoder encoder, JwtService jwt){
        this.users=users; this.encoder=encoder; this.jwt=jwt;
    }
    public record RegisterRequest(@NotBlank String name, @Email @NotBlank String email,
                                  @NotBlank @Size(min=8) String password) {}
    public record LoginRequest(@Email @NotBlank String email, @NotBlank String password) {}

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest body){
        if(users.existsByEmail(body.email().toLowerCase()))
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message","Email already registered"));
        AppUser user=new AppUser(); user.setName(body.name().trim());
        user.setEmail(body.email().toLowerCase()); user.setPassword(encoder.encode(body.password()));
        user.setRole(Role.EMPLOYEE); users.save(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("message","Account created. Please log in."));
    }
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest body){
        var user=users.findByEmail(body.email().toLowerCase()).orElse(null);
        if(user==null || !encoder.matches(body.password(),user.getPassword()))
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message","Invalid email or password"));
        return ResponseEntity.ok(Map.of("token",jwt.generate(user),"name",user.getName(),
                "email",user.getEmail(),"role",user.getRole().name()));
    }
}
