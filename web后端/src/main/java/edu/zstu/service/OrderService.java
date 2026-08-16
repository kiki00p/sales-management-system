package edu.zstu.service;

import edu.zstu.dto.OrderDTO;
import edu.zstu.domain.Result;
import edu.zstu.domain.entity.Order;

public interface OrderService {
    Result<Void> createOrder(OrderDTO orderDTO);
    Result<OrderDTO> getOrderDetail(String orderId);
    Result<Void> updateOrder(Order order);
}