package com.warehouse.warehouse_management_system.supplier.service;

import com.warehouse.warehouse_management_system.supplier.dto.SupplierPageResponse;
import com.warehouse.warehouse_management_system.supplier.dto.SupplierRequest;
import com.warehouse.warehouse_management_system.supplier.dto.SupplierResponse;

public interface SupplierService {
    SupplierResponse createSupplier(SupplierRequest supplierRequest);
    SupplierResponse getSupplierById(Long id);
    SupplierPageResponse getAllSuppliers(int pageNo, int pageSize, String sortBy, String sortDir);
    SupplierPageResponse searchSuppliers(String query, int pageNo, int pageSize, String sortBy, String sortDir);
    SupplierResponse updateSupplier(Long id, SupplierRequest supplierRequest);
    void deleteSupplier(Long id);
}
