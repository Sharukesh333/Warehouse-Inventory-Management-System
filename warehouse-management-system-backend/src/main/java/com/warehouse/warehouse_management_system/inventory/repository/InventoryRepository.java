package com.warehouse.warehouse_management_system.inventory.repository;

import com.warehouse.warehouse_management_system.enums.InventoryStatus;
import com.warehouse.warehouse_management_system.inventory.entity.Inventory;
import com.warehouse.warehouse_management_system.product.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InventoryRepository extends JpaRepository<Inventory, Long> {

    // ── Basic lookups ─────────────────────────────────────────────────────────

    Optional<Inventory> findByProduct(Product product);

    Optional<Inventory> findByProductId(Long productId);

    Optional<Inventory> findByProductIdAndWarehouseId(Long productId, Long warehouseId);

    @Query("SELECT i FROM Inventory i WHERE i.product.id = :productId")
    Optional<Inventory> findInventoryByProductId(@Param("productId") Long productId);

    // ── Warehouse scoped ──────────────────────────────────────────────────────

    List<Inventory> findAllByWarehouseId(Long warehouseId);

    List<Inventory> findAllByProductId(Long productId);

    // ── Status ────────────────────────────────────────────────────────────────

    List<Inventory> findAllByStatus(InventoryStatus status);

    @Query("SELECT i FROM Inventory i WHERE i.warehouse.id = :warehouseId AND i.status = :status")
    List<Inventory> findByWarehouseIdAndStatus(@Param("warehouseId") Long warehouseId,
                                               @Param("status") InventoryStatus status);

    // ── Low stock alert ───────────────────────────────────────────────────────

    @Query("SELECT i FROM Inventory i WHERE i.quantityInStock <= i.reorderLevel")
    List<Inventory> findAllLowStockItems();

    @Query("SELECT i FROM Inventory i WHERE i.warehouse.id = :warehouseId AND i.quantityInStock <= i.reorderLevel")
    List<Inventory> findLowStockByWarehouseId(@Param("warehouseId") Long warehouseId);

    // ── Bulk stock update (used internally by service) ────────────────────────

    @Modifying
    @Query("UPDATE Inventory i SET i.quantityInStock = i.quantityInStock + :qty, i.updatedAt = CURRENT_TIMESTAMP " +
           "WHERE i.product.id = :productId AND i.warehouse.id = :warehouseId")
    int incrementStock(@Param("productId") Long productId,
                       @Param("warehouseId") Long warehouseId,
                       @Param("qty") int qty);

    @Modifying
    @Query("UPDATE Inventory i SET i.quantityInStock = i.quantityInStock - :qty, i.updatedAt = CURRENT_TIMESTAMP " +
           "WHERE i.product.id = :productId AND i.warehouse.id = :warehouseId AND i.quantityInStock >= :qty")
    int decrementStock(@Param("productId") Long productId,
                       @Param("warehouseId") Long warehouseId,
                       @Param("qty") int qty);

    // ── Existence checks ──────────────────────────────────────────────────────

    boolean existsByProductIdAndWarehouseId(Long productId, Long warehouseId);
}
