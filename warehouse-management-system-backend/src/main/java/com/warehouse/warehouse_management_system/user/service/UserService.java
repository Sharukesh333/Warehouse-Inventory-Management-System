package com.warehouse.warehouse_management_system.user.service;

import com.warehouse.warehouse_management_system.user.dto.UserPageResponse;
import com.warehouse.warehouse_management_system.user.dto.UserRequest;
import com.warehouse.warehouse_management_system.user.dto.UserResponse;

public interface UserService {
    UserResponse createUser(UserRequest userRequest);
    UserResponse getUserById(Long id);
    UserPageResponse getAllUsers(int pageNo, int pageSize, String sortBy, String sortDir);
    UserPageResponse searchUsers(String query, int pageNo, int pageSize, String sortBy, String sortDir);
    UserResponse updateUser(Long id, UserRequest userRequest);
    void deleteUser(Long id);
}
