package com.warehouse.warehouse_management_system.inventory.service;

import com.warehouse.warehouse_management_system.enums.InventoryStatus;
import com.warehouse.warehouse_management_system.exception.BadRequestException;
import com.warehouse.warehouse_management_system.exception.ResourceNotFoundException;
import com.warehouse.warehouse_management_system.exception.StockException;
import com.warehouse.warehouse_management_system.inventory.dto.InventoryRequest;
import com.warehouse.warehouse_management_system.inventory.dto.InventoryResponse;
import com.warehouse.warehouse_management_system.inventory.dto.StockTransactionRequest;
import com.warehouse.warehouse_management_system.inventory.entity.Inventory;
import com.warehouse.warehouse_management_system.inventory.entity.InventoryTransaction;
import com.warehouse.warehouse_management_system.inventory.repository.InventoryRepository;
import com.warehouse.warehouse_management_system.inventory.repository.InventoryTransactionRepository;
import com.warehouse.warehouse_management_system.product.entity.Product;
import com.warehouse.warehouse_management_system.product.repository.ProductRepository;
import com.warehouse.warehouse_management_system.warehouse.entity.Warehouse;
import com.warehouse.warehouse_management_system.warehouse.repository.WarehouseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InventoryServiceImpl implements InventoryService {

    private final InventoryRepository inventoryRepository;
    private final InventoryTransactionRepository inventoryTransactionRepository;
    private final ProductRepository productRepository;
    private final WarehouseRepository warehouseRepository;

    @Override
    @Transactional
    public InventoryResponse createInventory(InventoryRequest request) {
        if (inventoryRepository.existsByProductIdAndWarehouseId(request.getProductId(), request.getWarehouseId())) {
            throw new BadRequestException("Inventory for product ID " + request.getProductId() + " in warehouse ID "
                    + request.getWarehouseId() + " already exists.");
        }

        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(
                        () -> new ResourceNotFoundException("Product not found with id: " + request.getProductId()));
        Warehouse warehouse = warehouseRepository.findById(request.getWarehouseId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Warehouse not found with id: " + request.getWarehouseId()));

        Inventory inventory = Inventory.builder()
                .product(product)
                .warehouse(warehouse)
                .quantityInStock(request.getQuantityInStock())
                .reorderLevel(request.getReorderLevel())
                .reservedQuantity(request.getReservedQuantity() != null ? request.getReservedQuantity() : 0)
                .status(determineStatus(request.getQuantityInStock(), request.getReorderLevel()))
                .build();

        inventory = inventoryRepository.save(inventory);
        return mapToResponse(inventory);
    }

    @Override
    @Transactional(readOnly = true)
    public InventoryResponse getInventoryById(Long id) {
        Inventory inventory = inventoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory not found with id: " + id));
        return mapToResponse(inventory);
    }

    @Override
    @Transactional(readOnly = true)
    public InventoryResponse getInventoryByProductAndWarehouse(Long productId, Long warehouseId) {
        Inventory inventory = inventoryRepository.findByProductIdAndWarehouseId(productId, warehouseId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Inventory not found for product: " + productId + " and warehouse: " + warehouseId));
        return mapToResponse(inventory);
    }

    @Override
    @Transactional(readOnly = true)
    public List<InventoryResponse> getAllInventory() {
        return inventoryRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<InventoryResponse> getInventoryByWarehouse(Long warehouseId) {
        return inventoryRepository.findAllByWarehouseId(warehouseId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<InventoryResponse> getInventoryByProduct(Long productId) {
        return inventoryRepository.findAllByProductId(productId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public InventoryResponse updateInventory(Long id, InventoryRequest request) {
        Inventory inventory = inventoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory not found with id: " + id));

        if (!inventory.getProduct().getId().equals(request.getProductId())
                || !inventory.getWarehouse().getId().equals(request.getWarehouseId())) {
            if (inventoryRepository.existsByProductIdAndWarehouseId(request.getProductId(), request.getWarehouseId())) {
                throw new BadRequestException("Inventory already exists for product/warehouse combination.");
            }
            Product product = productRepository.findById(request.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Product not found with id: " + request.getProductId()));
            Warehouse warehouse = warehouseRepository.findById(request.getWarehouseId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Warehouse not found with id: " + request.getWarehouseId()));
            inventory.setProduct(product);
            inventory.setWarehouse(warehouse);
        }

        inventory.setQuantityInStock(request.getQuantityInStock());
        inventory.setReorderLevel(request.getReorderLevel());
        inventory.setReservedQuantity(request.getReservedQuantity() != null ? request.getReservedQuantity() : 0);
        inventory.setStatus(determineStatus(inventory.getQuantityInStock(), inventory.getReorderLevel()));

        inventory = inventoryRepository.save(inventory);
        return mapToResponse(inventory);
    }

    @Override
    @Transactional
    public void deleteInventory(Long id) {
        if (!inventoryRepository.existsById(id)) {
            throw new ResourceNotFoundException("Inventory not found with id: " + id);
        }
        inventoryRepository.deleteById(id);
    }

    @Override
    @Transactional
    public InventoryResponse stockIn(StockTransactionRequest request) {
        Inventory inventory = inventoryRepository
                .findByProductIdAndWarehouseId(request.getProductId(), request.getWarehouseId())
                .orElseThrow(() -> new ResourceNotFoundException("Inventory not found for product: "
                        + request.getProductId() + " and warehouse: " + request.getWarehouseId()));

        Integer previousStock = inventory.getQuantityInStock();
        Integer newStock = previousStock + request.getQuantity();

        inventory.setQuantityInStock(newStock);
        inventory.setStatus(determineStatus(inventory.getQuantityInStock(), inventory.getReorderLevel()));

        inventory = inventoryRepository.save(inventory);

        InventoryTransaction transaction = InventoryTransaction.builder()
                .inventory(inventory)
                .transactionType("IN")
                .reason(request.getReason())
                .quantity(request.getQuantity())
                .previousStock(previousStock)
                .newStock(newStock)
                .build();
        inventoryTransactionRepository.save(transaction);

        return mapToResponse(inventory);
    }

    @Override
    @Transactional
    public InventoryResponse stockOut(StockTransactionRequest request) {
        Inventory inventory = inventoryRepository
                .findByProductIdAndWarehouseId(request.getProductId(), request.getWarehouseId())
                .orElseThrow(() -> new ResourceNotFoundException("Inventory not found for product: "
                        + request.getProductId() + " and warehouse: " + request.getWarehouseId()));

        if (inventory.getAvailableQuantity() < request.getQuantity()) {
            throw new StockException("Insufficient available stock for product ID: " + request.getProductId());
        }

        Integer previousStock = inventory.getQuantityInStock();
        Integer newStock = previousStock - request.getQuantity();

        inventory.setQuantityInStock(newStock);
        inventory.setStatus(determineStatus(inventory.getQuantityInStock(), inventory.getReorderLevel()));

        inventory = inventoryRepository.save(inventory);

        InventoryTransaction transaction = InventoryTransaction.builder()
                .inventory(inventory)
                .transactionType("OUT")
                .reason(request.getReason())
                .quantity(request.getQuantity())
                .previousStock(previousStock)
                .newStock(newStock)
                .build();
        inventoryTransactionRepository.save(transaction);

        return mapToResponse(inventory);
    }

    @Override
    @Transactional(readOnly = true)
    public int getAvailableStock(Long productId, Long warehouseId) {
        Inventory inventory = inventoryRepository.findByProductIdAndWarehouseId(productId, warehouseId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Inventory not found for product: " + productId + " and warehouse: " + warehouseId));
        return inventory.getAvailableQuantity();
    }

    @Override
    @Transactional(readOnly = true)
    public List<InventoryResponse> getLowStockAlerts() {
        return inventoryRepository.findAllLowStockItems().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<InventoryResponse> getLowStockAlertsByWarehouse(Long warehouseId) {
        return inventoryRepository.findLowStockByWarehouseId(warehouseId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private InventoryStatus determineStatus(int quantityInStock, int reorderLevel) {
        if (quantityInStock <= 0)
            return InventoryStatus.OUT_OF_STOCK;
        if (quantityInStock <= reorderLevel)
            return InventoryStatus.RESERVED;
        return InventoryStatus.IN_STOCK;
    }

    private InventoryResponse mapToResponse(Inventory inventory) {
        return InventoryResponse.builder()
                .id(inventory.getId())
                .productId(inventory.getProduct().getId())
                .productName(inventory.getProduct().getName())
                .productSku(inventory.getProduct().getSku())
                .warehouseId(inventory.getWarehouse().getId())
                .warehouseName(inventory.getWarehouse().getName())
                .warehouseLocation(inventory.getWarehouse().getLocation())
                .quantityInStock(inventory.getQuantityInStock())
                .reorderLevel(inventory.getReorderLevel())
                .reservedQuantity(inventory.getReservedQuantity())
                .availableQuantity(inventory.getAvailableQuantity())
                .lowStock(inventory.isLowStock())
                .status(inventory.getStatus())
                .createdAt(inventory.getCreatedAt())
                .updatedAt(inventory.getUpdatedAt())
                .build();
    }
}
