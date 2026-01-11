package com.ngovantai.example909.service;

import com.ngovantai.example909.dto.OrderItemDto;
import com.ngovantai.example909.entity.OrderItem;
import java.util.List;

public interface OrderItemService {

    List<OrderItem> getItemsByOrder(Long orderId);

    OrderItem createItem(OrderItemDto dto);

    void deleteItem(Long id);
}
