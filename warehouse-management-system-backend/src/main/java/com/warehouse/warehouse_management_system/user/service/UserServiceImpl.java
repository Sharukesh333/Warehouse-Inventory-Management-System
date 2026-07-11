package com.warehouse.warehouse_management_system.user.service;

import com.warehouse.warehouse_management_system.exception.BadRequestException;
import com.warehouse.warehouse_management_system.model.Role;
import com.warehouse.warehouse_management_system.repository.RoleRepository;
import com.warehouse.warehouse_management_system.user.dto.UserPageResponse;
import com.warehouse.warehouse_management_system.user.dto.UserRequest;
import com.warehouse.warehouse_management_system.user.dto.UserResponse;
import com.warehouse.warehouse_management_system.user.entity.User;
import com.warehouse.warehouse_management_system.user.repository.UserRepository;
import org.springframework.beans.factory.annotation.Qualifier;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final ModelMapper modelMapper;

    public UserServiceImpl(@Qualifier("userFeatureRepository") UserRepository userRepository,
                           RoleRepository roleRepository,
                           PasswordEncoder passwordEncoder,
                           ModelMapper modelMapper) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.modelMapper = modelMapper;
    }

    @Override
    public UserResponse createUser(UserRequest userRequest) {
        if (userRepository.existsByUsername(userRequest.getUsername())) {
            throw new BadRequestException("Username " + userRequest.getUsername() + " already exists");
        }
        if (userRepository.existsByEmail(userRequest.getEmail())) {
            throw new BadRequestException("Email " + userRequest.getEmail() + " already exists");
        }

        Set<Role> roles = new HashSet<>();
        if (userRequest.getRoleIds() != null) {
            for (Long roleId : userRequest.getRoleIds()) {
                Role r = roleRepository.findById(roleId)
                        .orElseThrow(() -> new BadRequestException("Role not found with id: " + roleId));
                roles.add(r);
            }
        }
        if (userRequest.getRole() != null && !userRequest.getRole().isEmpty()) {
            String roleNameStr = userRequest.getRole().replace("ROLE_", "");
            com.warehouse.warehouse_management_system.enums.RoleType roleType = com.warehouse.warehouse_management_system.enums.RoleType.valueOf(roleNameStr);
            Role r = roleRepository.findByName(roleType)
                    .orElseThrow(() -> new BadRequestException("Role not found: " + userRequest.getRole()));
            roles.add(r);
        }

        com.warehouse.warehouse_management_system.enums.UserStatus userStatus = com.warehouse.warehouse_management_system.enums.UserStatus.ACTIVE;
        if (userRequest.getStatus() != null && !userRequest.getStatus().isEmpty()) {
            userStatus = com.warehouse.warehouse_management_system.enums.UserStatus.valueOf(userRequest.getStatus().toUpperCase());
        }

        User user = User.builder()
                .username(userRequest.getUsername())
                .email(userRequest.getEmail())
                .password(passwordEncoder.encode(userRequest.getPassword()))
                .status(userStatus)
                .roles(roles)
                .build();

        User savedUser = userRepository.save(user);
        return mapToResponse(savedUser);
    }

    @Override
    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new BadRequestException("User not found with id: " + id));
        return mapToResponse(user);
    }

    @Override
    public UserPageResponse getAllUsers(int pageNo, int pageSize, String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(pageNo, pageSize, sort);
        Page<User> users = userRepository.findAll(pageable);
        return mapToPageResponse(users);
    }

    @Override
    public UserPageResponse searchUsers(String query, int pageNo, int pageSize, String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(pageNo, pageSize, sort);
        Page<User> users = userRepository.searchUsers(query, pageable);
        return mapToPageResponse(users);
    }

    @Override
    public UserResponse updateUser(Long id, UserRequest userRequest) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new BadRequestException("User not found with id: " + id));

        if (!user.getUsername().equals(userRequest.getUsername()) && userRepository.existsByUsername(userRequest.getUsername())) {
            throw new BadRequestException("Username " + userRequest.getUsername() + " already exists");
        }
        if (!user.getEmail().equals(userRequest.getEmail()) && userRepository.existsByEmail(userRequest.getEmail())) {
            throw new BadRequestException("Email " + userRequest.getEmail() + " already exists");
        }

        Set<Role> roles = new HashSet<>();
        if (userRequest.getRoleIds() != null) {
            for (Long roleId : userRequest.getRoleIds()) {
                Role r = roleRepository.findById(roleId)
                        .orElseThrow(() -> new BadRequestException("Role not found with id: " + roleId));
                roles.add(r);
            }
        }
        if (userRequest.getRole() != null && !userRequest.getRole().isEmpty()) {
            String roleNameStr = userRequest.getRole().replace("ROLE_", "");
            com.warehouse.warehouse_management_system.enums.RoleType roleType = com.warehouse.warehouse_management_system.enums.RoleType.valueOf(roleNameStr);
            Role r = roleRepository.findByName(roleType)
                    .orElseThrow(() -> new BadRequestException("Role not found: " + userRequest.getRole()));
            roles.add(r);
        }

        user.setUsername(userRequest.getUsername());
        user.setEmail(userRequest.getEmail());
        if (userRequest.getPassword() != null && !userRequest.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(userRequest.getPassword()));
        }
        if (userRequest.getStatus() != null && !userRequest.getStatus().isEmpty()) {
            user.setStatus(com.warehouse.warehouse_management_system.enums.UserStatus.valueOf(userRequest.getStatus().toUpperCase()));
        }
        if (!roles.isEmpty()) {
            user.setRoles(roles);
        }

        User updatedUser = userRepository.save(user);
        return mapToResponse(updatedUser);
    }

    @Override
    public void deleteUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new BadRequestException("User not found with id: " + id));
        userRepository.delete(user);
    }

    private UserResponse mapToResponse(User user) {
        UserResponse response = modelMapper.map(user, UserResponse.class);
        Set<String> roleNames = user.getRoles().stream().map(role -> role.getName().name()).collect(Collectors.toSet());
        response.setRoles(roleNames);
        if (!roleNames.isEmpty()) {
            response.setRole(roleNames.iterator().next());
        }
        response.setStatus(user.getStatus());
        return response;
    }

    private UserPageResponse mapToPageResponse(Page<User> users) {
        UserPageResponse response = new UserPageResponse();
        response.setContent(users.getContent().stream().map(this::mapToResponse).collect(Collectors.toList()));
        response.setPageNo(users.getNumber());
        response.setPageSize(users.getSize());
        response.setTotalElements(users.getTotalElements());
        response.setTotalPages(users.getTotalPages());
        response.setLast(users.isLast());
        return response;
    }
}
