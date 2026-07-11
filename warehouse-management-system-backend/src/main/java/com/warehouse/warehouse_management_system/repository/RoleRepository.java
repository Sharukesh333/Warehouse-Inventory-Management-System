package com.warehouse.warehouse_management_system.repository;

import com.warehouse.warehouse_management_system.model.Role;
import com.warehouse.warehouse_management_system.enums.RoleType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByName(RoleType name);
}
