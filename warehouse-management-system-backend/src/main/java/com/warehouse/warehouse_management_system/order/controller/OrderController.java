package com.warehouse.warehouse_management_system.order.controller;

import com.warehouse.warehouse_management_system.order.dto.OrderRequest;
import com.warehouse.warehouse_management_system.order.dto.OrderResponse;
import com.warehouse.warehouse_management_system.order.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // -----------------------------------------------------------------------
    // POST /api/orders — Create a new order
    // -----------------------------------------------------------------------
    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@Valid @RequestBody OrderRequest request) {
        OrderResponse response = orderService.createOrder(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // -----------------------------------------------------------------------
    // GET /api/orders — Retrieve all orders
    // -----------------------------------------------------------------------
    @GetMapping
    public ResponseEntity<List<OrderResponse>> getAllOrders() {
        List<OrderResponse> orders = orderService.getAllOrders();
        return ResponseEntity.ok(orders);
    }

    // -----------------------------------------------------------------------
    // GET /api/orders/{id} — Retrieve order by ID
    // -----------------------------------------------------------------------
    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrderById(@PathVariable Long id) {
        OrderResponse response = orderService.getOrderById(id);
        return ResponseEntity.ok(response);
    }

    // -----------------------------------------------------------------------
    // GET /api/orders/number/{orderNumber} — Retrieve order by order number
    // -----------------------------------------------------------------------
    @GetMapping("/number/{orderNumber}")
    public ResponseEntity<OrderResponse> getOrderByOrderNumber(@PathVariable String orderNumber) {
        OrderResponse response = orderService.getOrderByOrderNumber(orderNumber);
        return ResponseEntity.ok(response);
    }

    // -----------------------------------------------------------------------
    // GET /api/orders/customer/{customerId} — Retrieve all orders by customer
    // -----------------------------------------------------------------------
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<OrderResponse>> getOrdersByCustomerId(@PathVariable Long customerId) {
        List<OrderResponse> orders = orderService.getOrdersByCustomerId(customerId);
        return ResponseEntity.ok(orders);
    }

    // -----------------------------------------------------------------------
    // PUT /api/orders/{id}/cancel — Cancel an order
    // -----------------------------------------------------------------------
    @PutMapping("/{id}/cancel")
    public ResponseEntity<OrderResponse> cancelOrder(@PathVariable Long id) {
        OrderResponse response = orderService.cancelOrder(id);
        return ResponseEntity.ok(response);
    }
}
