package com.warehouse.warehouse_management_system.inventory.service;

import com.warehouse.warehouse_management_system.inventory.dto.InventoryRequest;
import com.warehouse.warehouse_management_system.inventory.dto.InventoryResponse;
import com.warehouse.warehouse_management_system.inventory.dto.StockTransactionRequest;

import java.util.List;

/**
 * Contract for all inventory operations.
 * All mutating methods are expected to run inside a transaction.
 */
public interface InventoryService {

    // ── CRUD ─────────────────────────────────────────────────────────────────

    /** Create a new inventory record for a product in a warehouse. */
    InventoryResponse createInventory(InventoryRequest request);

    /** Retrieve a single inventory record by its ID. */
    InventoryResponse getInventoryById(Long id);

    /** Retrieve a single inventory record by product and warehouse. */
    InventoryResponse getInventoryByProductAndWarehouse(Long productId, Long warehouseId);

    /** Retrieve all inventory records. */
    List<InventoryResponse> getAllInventory();

    /** Retrieve all inventory records for a specific warehouse. */
    List<InventoryResponse> getInventoryByWarehouse(Long warehouseId);

    /** Retrieve all inventory records for a specific product across all warehouses. */
    List<InventoryResponse> getInventoryByProduct(Long productId);

    /** Update the metadata (reorderLevel, status) of an inventory record. */
    InventoryResponse updateInventory(Long id, InventoryRequest request);

    /** Delete an inventory record. */
    void deleteInventory(Long id);

    // ── Stock transactions ────────────────────────────────────────────────────

    /**
     * Receive stock into a warehouse (Stock-In).
     * Increments quantityInStock and refreshes InventoryStatus.
     */
    InventoryResponse stockIn(StockTransactionRequest request);

    /**
     * Dispatch stock from a warehouse (Stock-Out).
     * Decrements quantityInStock; throws StockException when insufficient stock.
     */
    InventoryResponse stockOut(StockTransactionRequest request);

    // ── Availability ──────────────────────────────────────────────────────────

    /** Returns the available (non-reserved) quantity for a product in a warehouse. */
    int getAvailableStock(Long productId, Long warehouseId);

    // ── Low stock alerts ──────────────────────────────────────────────────────

    /** Returns all inventory records where quantityInStock <= reorderLevel. */
    List<InventoryResponse> getLowStockAlerts();

    /** Returns low-stock records for a specific warehouse. */
    List<InventoryResponse> getLowStockAlertsByWarehouse(Long warehouseId);
}
