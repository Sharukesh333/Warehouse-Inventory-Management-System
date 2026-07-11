package com.warehouse.warehouse_management_system.warehouse.service;

import com.warehouse.warehouse_management_system.warehouse.dto.WarehousePageResponse;
import com.warehouse.warehouse_management_system.warehouse.dto.WarehouseRequest;
import com.warehouse.warehouse_management_system.warehouse.dto.WarehouseResponse;

public interface WarehouseService {
    WarehouseResponse createWarehouse(WarehouseRequest warehouseRequest);
    WarehouseResponse getWarehouseById(Long id);
    WarehousePageResponse getAllWarehouses(int pageNo, int pageSize, String sortBy, String sortDir);
    WarehousePageResponse searchWarehouses(String query, int pageNo, int pageSize, String sortBy, String sortDir);
    WarehouseResponse updateWarehouse(Long id, WarehouseRequest warehouseRequest);
    void deleteWarehouse(Long id);
}
