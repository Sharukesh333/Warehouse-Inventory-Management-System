package com.warehouse.warehouse_management_system.security;

import org.springframework.stereotype.Service;

@Service
public class JwtService {
    
    private final JwtTokenProvider jwtTokenProvider;

    public JwtService(JwtTokenProvider jwtTokenProvider) {
        this.jwtTokenProvider = jwtTokenProvider;
    }

    public String generateToken(String username) {
        return jwtTokenProvider.generateToken(username);
    }

    public String getUsernameFromToken(String token) {
        return jwtTokenProvider.getUsernameFromJWT(token);
    }

    public boolean validateToken(String token) {
        return jwtTokenProvider.validateToken(token);
    }
}
