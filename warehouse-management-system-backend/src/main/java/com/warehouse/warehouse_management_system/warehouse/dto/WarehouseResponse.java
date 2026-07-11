package com.warehouse.warehouse_management_system.warehouse.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WarehouseResponse {
    private Long id;
    private String name;
    private String location;
    private Integer capacity;
    private String managerName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
