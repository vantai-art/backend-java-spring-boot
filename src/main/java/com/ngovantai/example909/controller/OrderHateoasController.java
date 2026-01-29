package com.ngovantai.example909.controller;

import com.ngovantai.example909.entity.Order;
import com.ngovantai.example909.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
// Truy vấn DashboardRepository.java Complex @Query annotations

import java.util.List;
import java.util.stream.Collectors;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping("/api/v2/orders") // Version 2 để không ảnh hưởng FE hiện tại
@RequiredArgsConstructor
public class OrderHateoasController {

        private final OrderService orderService;

        @GetMapping("/{id}")
        public ResponseEntity<EntityModel<Order>> getOrder(@PathVariable Long id) {
                Order order = orderService.getOrderById(id);

                EntityModel<Order> orderModel = EntityModel.of(order);

                // Self link
                orderModel.add(linkTo(methodOn(OrderHateoasController.class)
                                .getOrder(id)).withSelfRel());

                // Collection link
                orderModel.add(linkTo(methodOn(OrderHateoasController.class)
                                .getAllOrders()).withRel("all-orders"));

                // Action links
                orderModel.add(linkTo(methodOn(OrderController.class)
                                .update(id, null)).withRel("update-order"));

                orderModel.add(linkTo(methodOn(BillController.class)
                                .getByOrderId(id)).withRel("bill"));

                return ResponseEntity.ok(orderModel);
        }

        @GetMapping
        public ResponseEntity<CollectionModel<EntityModel<Order>>> getAllOrders() {
                List<EntityModel<Order>> orders = orderService.getAllOrders().stream()
                                .map(order -> EntityModel.of(order,
                                                linkTo(methodOn(OrderHateoasController.class)
                                                                .getOrder(order.getId())).withSelfRel()))
                                .collect(Collectors.toList());

                CollectionModel<EntityModel<Order>> collectionModel = CollectionModel.of(orders);

                collectionModel.add(linkTo(methodOn(OrderHateoasController.class)
                                .getAllOrders()).withSelfRel());

                collectionModel.add(linkTo(methodOn(OrderController.class)
                                .create(null, null)).withRel("create-order"));

                return ResponseEntity.ok(collectionModel);
        }
}