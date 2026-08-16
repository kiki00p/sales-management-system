package edu.zstu.service.impl;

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
                item.setOrderId(orderId);
                item.setSubTotal(item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
                totalAmount = totalAmount.add(item.getSubTotal());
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

            // 下单即扣减库存；某商品库存不足时抛出异常，事务回滚，订单不会落库
            for (OrderItem item : orderDTO.getItems()) {
                int result = productMapper.reduceStock(item.getProductId(), item.getQuantity(), LocalDateTime.now());
                if (result <= 0) {
                    throw new RuntimeException("商品[" + item.getProductName() + "]库存不足");
                }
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
        // 查询旧订单状态
        Order oldOrder = orderMapper.getById(order.getOrderId());
        if (oldOrder == null) {
            return Result.error("订单不存在");
        }

        int oldStatus = oldOrder.getOrderStatus() != null ? oldOrder.getOrderStatus() : 0;
        int newStatus = order.getOrderStatus() != null ? order.getOrderStatus() : oldStatus;

        order.setUpdateTime(LocalDateTime.now());
        int rows = orderMapper.update(order);
        if (rows <= 0) {
            return Result.error("更新失败");
        }

        // 订单状态：0待确认 1已确认 2已发货 3已完成 4已取消
        // 库存在下单时已扣减（见 createOrder），这里只处理"订单取消时恢复库存"
        if (newStatus == 4 && oldStatus != 4) {
            List<OrderItem> items = orderItemMapper.listByOrderId(order.getOrderId());
            for (OrderItem item : items) {
                productMapper.increaseStock(item.getProductId(), item.getQuantity(), LocalDateTime.now());
            }
        }

        return Result.success("更新成功", null);
    }
}