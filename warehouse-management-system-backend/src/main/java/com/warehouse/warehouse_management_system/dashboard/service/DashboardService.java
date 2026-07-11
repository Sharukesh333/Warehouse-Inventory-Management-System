package com.warehouse.warehouse_management_system.dashboard.service;

import com.warehouse.warehouse_management_system.dashboard.dto.DashboardResponse;

public interface DashboardService {

    /**
     * Returns an aggregated snapshot of key warehouse metrics:
     * total products, categories, suppliers, warehouses, orders,
     * inventory records, low-stock products, and total inventory value.
     */
    DashboardResponse getDashboardSummary();
}
