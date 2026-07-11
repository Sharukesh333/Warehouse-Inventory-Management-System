package com.warehouse.warehouse_management_system.warehouse.repository;

import com.warehouse.warehouse_management_system.warehouse.entity.Warehouse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface WarehouseRepository extends JpaRepository<Warehouse, Long> {
    boolean existsByName(String name);

    @Query("SELECT w FROM Warehouse w WHERE LOWER(w.name) LIKE LOWER(CONCAT('%', :query, '%')) OR LOWER(w.location) LIKE LOWER(CONCAT('%', :query, '%'))")
    Page<Warehouse> searchWarehouses(@Param("query") String query, Pageable pageable);
}
