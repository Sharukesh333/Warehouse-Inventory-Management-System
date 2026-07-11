package com.warehouse.warehouse_management_system.order.service;

import com.warehouse.warehouse_management_system.enums.InventoryStatus;
import com.warehouse.warehouse_management_system.enums.OrderStatus;
import com.warehouse.warehouse_management_system.exception.BadRequestException;
import com.warehouse.warehouse_management_system.exception.ResourceNotFoundException;
import com.warehouse.warehouse_management_system.exception.StockException;
import com.warehouse.warehouse_management_system.inventory.entity.Inventory;
import com.warehouse.warehouse_management_system.inventory.repository.InventoryRepository;
import com.warehouse.warehouse_management_system.model.User;
import com.warehouse.warehouse_management_system.order.dto.OrderItemResponse;
import com.warehouse.warehouse_management_system.order.dto.OrderRequest;
import com.warehouse.warehouse_management_system.order.dto.OrderResponse;
import com.warehouse.warehouse_management_system.order.entity.Order;
import com.warehouse.warehouse_management_system.order.entity.OrderItem;
import com.warehouse.warehouse_management_system.order.repository.OrderRepository;
import com.warehouse.warehouse_management_system.product.entity.Product;
import com.warehouse.warehouse_management_system.product.repository.ProductRepository;
import com.warehouse.warehouse_management_system.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final InventoryRepository inventoryRepository;
    private final UserRepository userRepository;

    public OrderServiceImpl(OrderRepository orderRepository,
            ProductRepository productRepository,
            InventoryRepository inventoryRepository,
            UserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.inventoryRepository = inventoryRepository;
        this.userRepository = userRepository;
    }

    // -----------------------------------------------------------------------
    // CREATE ORDER — validates stock, reduces inventory, persists order
    // -----------------------------------------------------------------------
    @Override
    @Transactional
    public OrderResponse createOrder(OrderRequest request) {

        // 1. Resolve customer
        User customer = userRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer not found with id: " + request.getCustomerId()));

        // 2. Build order shell
        String orderNumber = generateOrderNumber();
        Order order = Order.builder()
                .orderNumber(orderNumber)
                .status(OrderStatus.PENDING)
                .customer(customer)
                .notes(request.getNotes())
                .totalAmount(BigDecimal.ZERO)
                .build();

        BigDecimal total = BigDecimal.ZERO;

        // 3. Process each line item
        for (OrderRequest.OrderItemRequest itemRequest : request.getItems()) {

            // Resolve product
            Product product = productRepository.findById(itemRequest.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Product not found with id: " + itemRequest.getProductId()));

            // Validate & reduce inventory
            Inventory inventory = inventoryRepository.findByProductId(product.getId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "No inventory record found for product: " + product.getName()));

            validateStock(inventory, product, itemRequest.getQuantity());
            reduceInventory(inventory, itemRequest.getQuantity());

            // Build order item
            BigDecimal unitPrice = product.getPrice();
            BigDecimal subtotal = unitPrice.multiply(BigDecimal.valueOf(itemRequest.getQuantity()));

            OrderItem orderItem = OrderItem.builder()
                    .product(product)
                    .quantity(itemRequest.getQuantity())
                    .unitPrice(unitPrice)
                    .subtotal(subtotal)
                    .build();

            order.addItem(orderItem);
            total = total.add(subtotal);
        }

        order.setTotalAmount(total);
        order.setStatus(OrderStatus.PROCESSING);

        Order savedOrder = orderRepository.save(order);
        return mapToResponse(savedOrder);
    }

    // -----------------------------------------------------------------------
    // CANCEL ORDER — restores inventory, changes status to CANCELLED
    // -----------------------------------------------------------------------
    @Override
    @Transactional
    public OrderResponse cancelOrder(Long orderId) {

        Order order = orderRepository.findByIdWithItems(orderId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Order not found with id: " + orderId));

        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new BadRequestException("Order " + order.getOrderNumber() + " is already cancelled.");
        }

        if (order.getStatus() == OrderStatus.COMPLETED || order.getStatus() == OrderStatus.SHIPPED) {
            throw new BadRequestException(
                    "Cannot cancel order " + order.getOrderNumber() +
                            " with status: " + order.getStatus());
        }

        // Restore inventory for every line item
        for (OrderItem item : order.getItems()) {
            Inventory inventory = inventoryRepository.findByProductId(item.getProduct().getId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "No inventory record found for product: " + item.getProduct().getName()));
            restoreInventory(inventory, item.getQuantity());
        }

        order.setStatus(OrderStatus.CANCELLED);
        Order savedOrder = orderRepository.save(order);
        return mapToResponse(savedOrder);
    }

    // -----------------------------------------------------------------------
    // VIEW ORDERS
    // -----------------------------------------------------------------------
    @Override
    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long orderId) {
        Order order = orderRepository.findByIdWithItems(orderId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Order not found with id: " + orderId));
        return mapToResponse(order);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse getOrderByOrderNumber(String orderNumber) {
        Order order = orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Order not found with order number: " + orderNumber));
        return mapToResponse(order);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getOrdersByCustomerId(Long customerId) {
        if (!userRepository.existsById(customerId)) {
            throw new ResourceNotFoundException("Customer not found with id: " + customerId);
        }
        return orderRepository.findAllByCustomerIdOrderByCreatedAtDesc(customerId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // -----------------------------------------------------------------------
    // PRIVATE HELPERS
    // -----------------------------------------------------------------------

    /**
     * Validates that there is sufficient stock in inventory for the requested
     * quantity.
     * Throws StockException if stock is insufficient or out of stock.
     */
    private void validateStock(Inventory inventory, Product product, int requestedQty) {
        if (inventory.getStatus() == InventoryStatus.OUT_OF_STOCK) {
            throw new StockException(
                    "Product '" + product.getName() + "' is currently out of stock.");
        }
        if (inventory.getQuantityInStock() < requestedQty) {
            throw new StockException(
                    "Insufficient stock for product '" + product.getName() +
                            "'. Requested: " + requestedQty +
                            ", Available: " + inventory.getQuantityInStock());
        }
    }

    /**
     * Reduces inventory quantity and updates status if stock reaches zero.
     */
    private void reduceInventory(Inventory inventory, int qty) {
        int newQty = inventory.getQuantityInStock() - qty;
        inventory.setQuantityInStock(newQty);
        if (newQty <= 0) {
            inventory.setStatus(InventoryStatus.OUT_OF_STOCK);
        } else if (newQty <= inventory.getReorderLevel()) {
            inventory.setStatus(InventoryStatus.RESERVED);
        }
        inventoryRepository.save(inventory);
    }

    /**
     * Restores inventory quantity when an order is cancelled.
     */
    private void restoreInventory(Inventory inventory, int qty) {
        int newQty = inventory.getQuantityInStock() + qty;
        inventory.setQuantityInStock(newQty);
        if (newQty > 0) {
            inventory.setStatus(InventoryStatus.IN_STOCK);
        }
        inventoryRepository.save(inventory);
    }

    /**
     * Generates a unique order number using UUID prefix.
     */
    private String generateOrderNumber() {
        return "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    /**
     * Maps an Order entity to OrderResponse DTO.
     */
    private OrderResponse mapToResponse(Order order) {
        OrderResponse response = new OrderResponse();
        response.setId(order.getId());
        response.setOrderNumber(order.getOrderNumber());
        response.setStatus(order.getStatus());
        response.setTotalAmount(order.getTotalAmount());
        response.setNotes(order.getNotes());
        response.setCreatedAt(order.getCreatedAt());
        response.setUpdatedAt(order.getUpdatedAt());

        if (order.getCustomer() != null) {
            response.setCustomerId(order.getCustomer().getId());
            response.setCustomerUsername(order.getCustomer().getUsername());
        }

        List<OrderItemResponse> itemResponses = order.getItems()
                .stream()
                .map(this::mapItemToResponse)
                .collect(Collectors.toList());
        response.setItems(itemResponses);

        return response;
    }

    /**
     * Maps an OrderItem entity to OrderItemResponse DTO.
     */
    private OrderItemResponse mapItemToResponse(OrderItem item) {
        return new OrderItemResponse(
                item.getId(),
                item.getProduct().getId(),
                item.getProduct().getName(),
                item.getProduct().getSku(),
                item.getQuantity(),
                item.getUnitPrice(),
                item.getSubtotal());
    }
}
