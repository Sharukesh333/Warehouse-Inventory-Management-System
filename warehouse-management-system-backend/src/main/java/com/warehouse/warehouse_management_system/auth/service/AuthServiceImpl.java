package com.warehouse.warehouse_management_system.auth.service;

import com.warehouse.warehouse_management_system.auth.dto.RegisterRequest;
import com.warehouse.warehouse_management_system.model.Role;
import com.warehouse.warehouse_management_system.model.User;
import com.warehouse.warehouse_management_system.enums.RoleType;
import com.warehouse.warehouse_management_system.enums.UserStatus;
import com.warehouse.warehouse_management_system.exception.DuplicateResourceException;
import com.warehouse.warehouse_management_system.repository.RoleRepository;
import com.warehouse.warehouse_management_system.repository.UserRepository;
import org.modelmapper.ModelMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final ModelMapper modelMapper;

    public AuthServiceImpl(UserRepository userRepository,
                           RoleRepository roleRepository,
                           PasswordEncoder passwordEncoder,
                           ModelMapper modelMapper) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.modelMapper = modelMapper;
    }

    @Override
    @Transactional
    public void register(RegisterRequest registerRequest) {
        if (userRepository.existsByUsername(registerRequest.getUsername())) {
            throw new DuplicateResourceException("Username is already taken");
        }

        if (userRepository.existsByEmail(registerRequest.getEmail())) {
            throw new DuplicateResourceException("Email is already registered");
        }

        User user = modelMapper.map(registerRequest, User.class);
        user.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
        user.setStatus(UserStatus.ACTIVE);

        Set<Role> roles = new HashSet<>();
        if (registerRequest.getRoles() == null || registerRequest.getRoles().isEmpty()) {
            roles.add(getOrCreateRole(RoleType.OPERATOR));
        } else {
            for (String roleName : registerRequest.getRoles()) {
                try {
                    String cleanName = roleName.toUpperCase().replace("ROLE_", "");
                    RoleType roleType = RoleType.valueOf(cleanName);
                    roles.add(getOrCreateRole(roleType));
                } catch (IllegalArgumentException e) {
                    // Fallback to operator if invalid role string is passed
                    roles.add(getOrCreateRole(RoleType.OPERATOR));
                }
            }
        }
        user.setRoles(roles);
        userRepository.save(user);
    }

    private Role getOrCreateRole(RoleType name) {
        return roleRepository.findByName(name)
                .orElseGet(() -> {
                    Role role = new Role();
                    role.setName(name);
                    return roleRepository.save(role);
                });
    }
}
