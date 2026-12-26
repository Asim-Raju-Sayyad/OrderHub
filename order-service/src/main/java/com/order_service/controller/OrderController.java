package com.order_service.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.order_service.dto.*;
import com.order_service.entity.OrderStatus;
import com.order_service.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/order")
public class OrderController {

    @Autowired
    OrderService orderService;

    @PostMapping("/place-order")
    public ResponseEntity<ResponseDTO<?>> placeOrder(@RequestBody OrderRequest request) throws JsonProcessingException {
        return ResponseEntity.ok(new ResponseDTO<>(orderService.placeOrder(request)));
    }

    @PostMapping("/confirm-order")
    public ResponseEntity<ResponseDTO<?>> confirmOrder(@RequestBody OrderConfirmationDTO confirmationDTO) throws JsonProcessingException {
        return ResponseEntity.ok(new ResponseDTO<>(orderService.confirmOrder(confirmationDTO)));
    }

    @PostMapping("/cancel-order")
    public ResponseEntity<ResponseDTO<?>> cancelOrder(@RequestBody OrderConfirmationDTO confirmationDTO) throws JsonProcessingException {
        return ResponseEntity.ok(new ResponseDTO<>(orderService.cancelOrder(confirmationDTO)));
    }

    @GetMapping("/get/id")
    public ResponseEntity<ResponseDTO<?>> getOrderById(@RequestParam Long orderId) {
        return ResponseEntity.ok(new ResponseDTO<>(orderService.getOrderById(orderId)));
    }

    @GetMapping("/get/my-orders/customer")
    public ResponseEntity<ResponseDTO<?>> getMyOrder(@RequestParam(defaultValue = "0") int page,
                                                     @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(new ResponseDTO<>(orderService.getMyOrders(page, size)));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/get/all")
    public ResponseEntity<ResponseDTO<?>> getAllOrders(@RequestParam(defaultValue = "0") int page,
                                                       @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(new ResponseDTO<>(orderService.getAllOrders(page, size)));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/get/status")
    public ResponseEntity<ResponseDTO<?>> getOrdersByStatus(@RequestParam(defaultValue = "0") int page,
                                                            @RequestParam(defaultValue = "10") int size,
                                                            @RequestParam OrderStatus orderStatus) {
        return ResponseEntity.ok(new ResponseDTO<>(orderService.getAllOrdersByStatus(page, size, orderStatus)));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/delete/order/id")
    public ResponseEntity<ResponseDTO<?>> deleteOrderById(@RequestParam Long orderId) {
        return ResponseEntity.ok(new ResponseDTO<>(orderService.deleteByOrderId(orderId)));
    }

    @PreAuthorize("hasAnyRole('ADMIN','SELLER')")
    @PostMapping("/product-delivery/id")
    public ResponseEntity<ResponseDTO<?>> productDeliveryComplete(@RequestParam Long orderId) throws JsonProcessingException {
        return ResponseEntity.ok(new ResponseDTO<>(orderService.deliveryComplete(orderId)));
    }
}
