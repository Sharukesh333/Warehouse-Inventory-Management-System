package com.warehouse.warehouse_management_system.inventory.dto;

import com.warehouse.warehouse_management_system.enums.InventoryStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class InventoryResponse {

    private Long id;

    // Product details
    private Long productId;
    private String productName;
    private String productSku;

    // Warehouse details
    private Long warehouseId;
    private String warehouseName;
    private String warehouseLocation;

    // Stock details
    private Integer quantityInStock;
    private Integer reorderLevel;
    private Integer reservedQuantity;
    private Integer availableQuantity;
    private boolean lowStock;

    private InventoryStatus status;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
