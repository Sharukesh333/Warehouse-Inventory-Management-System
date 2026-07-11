package com.warehouse.warehouse_management_system.auth.service;

import com.warehouse.warehouse_management_system.security.JwtTokenProvider;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
public class TokenServiceImpl implements TokenService {

    private final JwtTokenProvider jwtTokenProvider;

    public TokenServiceImpl(JwtTokenProvider jwtTokenProvider) {
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @Override
    public String generateToken(Authentication authentication) {
        return jwtTokenProvider.generateToken(authentication.getName());
    }
}
