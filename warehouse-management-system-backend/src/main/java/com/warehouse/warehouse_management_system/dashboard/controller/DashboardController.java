package com.warehouse.warehouse_management_system.dashboard.controller;

import com.warehouse.warehouse_management_system.dashboard.dto.DashboardResponse;
import com.warehouse.warehouse_management_system.dashboard.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/dashboard")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class DashboardController {

    private final DashboardService dashboardService;

    /**
     * GET /api/v1/dashboard/summary
     *
     * Returns a consolidated snapshot of the warehouse:
     *  - Total Products
     *  - Total Categories
     *  - Total Suppliers
     *  - Total Warehouses
     *  - Total Orders
     *  - Total Inventory Records
     *  - Low Stock Products (count + list)
     *  - Total Inventory Value
     *
     * Accessible to users with ADMIN or MANAGER roles.
     */
    @GetMapping("/summary")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<DashboardResponse> getDashboardSummary() {
        DashboardResponse response = dashboardService.getDashboardSummary();
        return ResponseEntity.ok(response);
    }
}
