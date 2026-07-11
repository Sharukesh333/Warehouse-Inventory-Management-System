package com.warehouse.warehouse_management_system.dashboard.service;

import com.warehouse.warehouse_management_system.category.repository.CategoryRepository;
import com.warehouse.warehouse_management_system.dashboard.dto.DashboardResponse;
import com.warehouse.warehouse_management_system.inventory.entity.Inventory;
import com.warehouse.warehouse_management_system.inventory.repository.InventoryRepository;
import com.warehouse.warehouse_management_system.order.repository.OrderRepository;
import com.warehouse.warehouse_management_system.product.repository.ProductRepository;
import com.warehouse.warehouse_management_system.supplier.repository.SupplierRepository;
import com.warehouse.warehouse_management_system.warehouse.repository.WarehouseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardServiceImpl implements DashboardService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final SupplierRepository supplierRepository;
    private final WarehouseRepository warehouseRepository;
    private final OrderRepository orderRepository;
    private final InventoryRepository inventoryRepository;

    @Override
    public DashboardResponse getDashboardSummary() {

        // ── Counts ──────────────────────────────────────────────────────────
        long totalProducts   = productRepository.count();
        long totalCategories = categoryRepository.count();
        long totalSuppliers  = supplierRepository.count();
        long totalWarehouses = warehouseRepository.count();
        long totalOrders     = orderRepository.count();

        // ── Inventory analytics ─────────────────────────────────────────────
        List<Inventory> allInventory = inventoryRepository.findAll();
        long totalInventoryRecords   = allInventory.size();

        // Low-stock: items where quantity in stock is at or below the reorder level
        List<Inventory> lowStockItems = allInventory.stream()
                .filter(inv -> inv.getQuantityInStock() <= inv.getReorderLevel())
                .collect(Collectors.toList());

        long lowStockCount = lowStockItems.size();

        // Total inventory value = sum(product.price * quantityInStock) for all records
        BigDecimal totalInventoryValue = allInventory.stream()
                .map(inv -> {
                    BigDecimal price = inv.getProduct().getPrice();
                    BigDecimal qty   = BigDecimal.valueOf(inv.getQuantityInStock());
                    return price.multiply(qty);
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // ── Build low-stock DTO list ─────────────────────────────────────────
        List<DashboardResponse.LowStockProductDto> lowStockProductList = lowStockItems.stream()
                .map(inv -> DashboardResponse.LowStockProductDto.builder()
                        .productId(inv.getProduct().getId())
                        .productName(inv.getProduct().getName())
                        .sku(inv.getProduct().getSku())
                        .quantityInStock(inv.getQuantityInStock())
                        .reorderLevel(inv.getReorderLevel())
                        .status(inv.getStatus().name())
                        .build())
                .collect(Collectors.toList());

        // ── Assemble response ────────────────────────────────────────────────
        return DashboardResponse.builder()
                .totalProducts(totalProducts)
                .totalCategories(totalCategories)
                .totalSuppliers(totalSuppliers)
                .totalWarehouses(totalWarehouses)
                .totalOrders(totalOrders)
                .totalInventoryRecords(totalInventoryRecords)
                .lowStockProducts(lowStockCount)
                .totalInventoryValue(totalInventoryValue)
                .lowStockProductList(lowStockProductList)
                .build();
    }
}
