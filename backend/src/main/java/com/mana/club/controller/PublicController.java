package com.mana.club.controller;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/public")
public class PublicController {
    
    private final PasswordEncoder passwordEncoder;
    
    public PublicController(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }
    
    @PostMapping("/encode")
    public Map<String, String> encode(@RequestBody Map<String, String> body) {
        String raw = body.get("password");
        String encoded = passwordEncoder.encode(raw);
        Map<String, String> result = new HashMap<>();
        result.put("raw", raw);
        result.put("encoded", encoded);
        result.put("matches", String.valueOf(passwordEncoder.matches(raw, encoded)));
        return result;
    }
    
    @GetMapping("/health")
    public Map<String, Object> health() {
        Map<String, Object> result = new HashMap<>();
        result.put("status", "UP");
        result.put("service", "club-management-system");
        return result;
    }

    @PostMapping("/verify")
    public Map<String, Boolean> verify(@RequestBody Map<String, String> body) {
        String raw = body.get("raw");
        String hash = body.get("hash");
        Map<String, Boolean> result = new HashMap<>();
        result.put("matches", passwordEncoder.matches(raw, hash));
        return result;
    }
}
