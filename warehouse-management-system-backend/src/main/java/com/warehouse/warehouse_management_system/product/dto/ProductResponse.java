package com.warehouse.warehouse_management_system.product.dto;

import com.warehouse.warehouse_management_system.category.dto.CategoryResponse;
import com.warehouse.warehouse_management_system.supplier.dto.SupplierResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductResponse {
    private Long id;
    private String name;
    private String sku;
    private String description;
    private BigDecimal price;
    private Integer quantity;
    private CategoryResponse category;
    private SupplierResponse supplier;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
