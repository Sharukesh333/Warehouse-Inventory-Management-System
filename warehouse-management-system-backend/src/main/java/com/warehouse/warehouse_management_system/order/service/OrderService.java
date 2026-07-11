package com.warehouse.warehouse_management_system.order.service;

import com.warehouse.warehouse_management_system.order.dto.OrderRequest;
import com.warehouse.warehouse_management_system.order.dto.OrderResponse;

import java.util.List;

public interface OrderService {

    /**
     * Create a new order, validate stock, and reduce inventory automatically.
     */
    OrderResponse createOrder(OrderRequest request);

    /**
     * Cancel an existing order by ID, restoring inventory quantities.
     */
    OrderResponse cancelOrder(Long orderId);

    /**
     * Retrieve a single order by its ID.
     */
    OrderResponse getOrderById(Long orderId);

    /**
     * Retrieve a single order by its order number.
     */
    OrderResponse getOrderByOrderNumber(String orderNumber);

    /**
     * Retrieve all orders in the system.
     */
    List<OrderResponse> getAllOrders();

    /**
     * Retrieve all orders belonging to a specific customer.
     */
    List<OrderResponse> getOrdersByCustomerId(Long customerId);
}
