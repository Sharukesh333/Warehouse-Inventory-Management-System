package com.warehouse.warehouse_management_system.auth.service;

import com.warehouse.warehouse_management_system.auth.dto.RegisterRequest;

public interface AuthService {
    void register(RegisterRequest registerRequest);
}
