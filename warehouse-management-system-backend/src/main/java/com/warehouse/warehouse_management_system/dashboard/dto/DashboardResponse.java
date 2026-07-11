package com.warehouse.warehouse_management_system.dashboard.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardResponse {

    private long totalProducts;
    private long totalCategories;
    private long totalSuppliers;
    private long totalWarehouses;
    private long totalOrders;
    private long totalInventoryRecords;
    private long lowStockProducts;
    private BigDecimal totalInventoryValue;
    private List<LowStockProductDto> lowStockProductList;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LowStockProductDto {
        private Long productId;
        private String productName;
        private String sku;
        private Integer quantityInStock;
        private Integer reorderLevel;
        private String status;
    }
}
