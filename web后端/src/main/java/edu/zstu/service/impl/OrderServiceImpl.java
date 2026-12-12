package edu.zstu.service.impl;

import edu.zstu.domain.entity.Product;
import edu.zstu.dto.OrderDTO;
import edu.zstu.domain.Result;
import edu.zstu.domain.entity.Order;
import edu.zstu.domain.entity.OrderItem;
import edu.zstu.mapper.OrderItemMapper;
import edu.zstu.mapper.OrderMapper;
import edu.zstu.mapper.ProductMapper;
import edu.zstu.service.OrderService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class OrderServiceImpl implements OrderService {
    private static final int CANCELLED_STATUS = 4;


    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final ProductMapper productMapper;

    public OrderServiceImpl(OrderMapper orderMapper, OrderItemMapper orderItemMapper,
                            ProductMapper productMapper) {
        this.orderMapper = orderMapper;
        this.orderItemMapper = orderItemMapper;
        this.productMapper = productMapper;
    }

    @Override
    @Transactional
    public Result<Void> createOrder(OrderDTO orderDTO) {
        if (orderDTO.getItems() == null || orderDTO.getItems().isEmpty()) {
       return Result.error("请至少选择一件商品");
}
        String orderId = UUID.randomUUID().toString().replace("-", "");
        
        Order order = new Order();
        order.setOrderId(orderId);
        order.setCustomerId(orderDTO.getCustomerId());
        order.setUserId(orderDTO.getUserId());
        order.setOrderTime(orderDTO.getOrderTime() != null ? orderDTO.getOrderTime() : LocalDateTime.now());
        order.setPayStatus(orderDTO.getPayStatus() != null ? orderDTO.getPayStatus() : 0);
        order.setOrderStatus(orderDTO.getOrderStatus() != null ? orderDTO.getOrderStatus() : 0);
        order.setRemark(orderDTO.getRemark());
        order.setCreateTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());

        BigDecimal totalAmount = BigDecimal.ZERO;
        if (orderDTO.getItems() != null && !orderDTO.getItems().isEmpty()) {
            for (OrderItem item : orderDTO.getItems()) {
                Integer quantity = item.getQuantity();
                if (quantity == null || quantity <= 0) {
                    return Result.error("商品数量必须大于 0");
                }

                Product product = productMapper.getById(item.getProductId());
                if (product == null) {
                    return Result.error("商品不存在");
                }

                BigDecimal unitPrice = product.getPrice();
                BigDecimal subtotal = unitPrice.multiply(BigDecimal.valueOf(quantity));

                item.setOrderId(orderId);
                item.setUnitPrice(unitPrice);
                item.setSubTotal(subtotal);
                totalAmount = totalAmount.add(subtotal);
            }
        }
        order.setTotalAmount(totalAmount);

        int orderRows = orderMapper.insert(order);
        if (orderRows <= 0) {
            return Result.error("订单创建失败");
        }

        if (orderDTO.getItems() != null && !orderDTO.getItems().isEmpty()) {
            for (OrderItem item : orderDTO.getItems()) {
                orderItemMapper.insert(item);
            }

            if (order.getOrderStatus() != CANCELLED_STATUS) {
                deductStock(orderDTO.getItems());
            }
        }

        return Result.success("订单创建成功", null);
    }

    @Override
    public Result<OrderDTO> getOrderDetail(String orderId) {
        Order order = orderMapper.getById(orderId);
        if (order == null) {
            return Result.error("订单不存在");
        }

        OrderDTO dto = new OrderDTO();
        dto.setOrderId(order.getOrderId());
        dto.setCustomerId(order.getCustomerId());
        dto.setUserId(order.getUserId());
        dto.setOrderTime(order.getOrderTime());
        dto.setTotalAmount(order.getTotalAmount());
        dto.setPayStatus(order.getPayStatus());
        dto.setOrderStatus(order.getOrderStatus());
        dto.setRemark(order.getRemark());
        dto.setCreateTime(order.getCreateTime());
        dto.setUpdateTime(order.getUpdateTime());

        List<OrderItem> items = orderItemMapper.listByOrderId(orderId);
        dto.setItems(items);

        return Result.success(dto);
    }

    @Override
    @Transactional
    public Result<Void> updateOrder(Order order) {
        // 锁住订单，避免并发编辑根据同一个旧状态重复增减库存。
        Order oldOrder = orderMapper.getByIdForUpdate(order.getOrderId());
        if (oldOrder == null) {
            return Result.error("订单不存在");
        }

        boolean wasCancelled = Integer.valueOf(CANCELLED_STATUS).equals(oldOrder.getOrderStatus());
        boolean isCancelled = order.getOrderStatus() == null
                ? wasCancelled : order.getOrderStatus() == CANCELLED_STATUS;

        order.setUpdateTime(LocalDateTime.now());
        int rows = orderMapper.update(order);
        if (rows <= 0) {
            return Result.error("更新失败");
        }

        if (wasCancelled != isCancelled) {
            List<OrderItem> items = orderItemMapper.listByOrderId(order.getOrderId());
            if (isCancelled) {
                for (OrderItem item : items) {
                    productMapper.increaseStock(item.getProductId(), item.getQuantity(), LocalDateTime.now());
                }
            } else {
                deductStock(items);
            }
        }

        return Result.success("更新成功", null);
    }

    private void deductStock(List<OrderItem> items) {
        for (OrderItem item : items) {
            int rows = productMapper.reduceStock(item.getProductId(), item.getQuantity(), LocalDateTime.now());
            if (rows <= 0) {
                throw new IllegalStateException("商品[" + item.getProductName() + "]库存不足");
            }
        }
    }
}
