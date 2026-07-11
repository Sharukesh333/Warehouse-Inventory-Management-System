package com.warehouse.warehouse_management_system.security;

public class SecurityConstants {
    public static final String HEADER_STRING = "Authorization";
    public static final String TOKEN_PREFIX = "Bearer ";
    // 24 hours in milliseconds
    public static final long EXPIRATION_TIME = 86_400_000;
}
