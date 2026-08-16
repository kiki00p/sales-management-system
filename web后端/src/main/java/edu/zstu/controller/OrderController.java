package edu.zstu.controller;

import edu.zstu.dto.OrderDTO;
import edu.zstu.domain.PageResult;
import edu.zstu.domain.Result;
import edu.zstu.domain.entity.Order;
import edu.zstu.mapper.OrderMapper;
import edu.zstu.service.OrderService;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/order")
public class OrderController {
    private final OrderMapper orderMapper;
    private final OrderService orderService;

    public OrderController(OrderMapper orderMapper, OrderService orderService) {
        this.orderMapper = orderMapper;
        this.orderService = orderService;
    }

    @GetMapping("/{orderId}")
    public Result<OrderDTO> getById(@PathVariable String orderId) {
        return orderService.getOrderDetail(orderId);
    }

    @GetMapping("/list")
    public Result<PageResult<Order>> list(
            @RequestParam(required = false) String customerId,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Integer payStatus,
            @RequestParam(required = false) Integer orderStatus,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        int offset = (pageNum - 1) * pageSize;
        List<Order> list = orderMapper.list(customerId, userId, payStatus, orderStatus, offset, pageSize);
        int total = orderMapper.count(customerId, userId, payStatus, orderStatus);
        return Result.success(new PageResult<>(list, (long) total));
    }

    @PostMapping
    public Result<Void> add(@RequestBody OrderDTO orderDTO) {
        return orderService.createOrder(orderDTO);
    }

    @PutMapping
    public Result<Void> update(@RequestBody Order order) {
        return orderService.updateOrder(order);
    }

    @DeleteMapping("/{orderId}")
    public Result<Void> delete(@PathVariable String orderId) {
        int rows = orderMapper.deleteById(orderId);
        if (rows > 0) {
            return Result.success("删除成功", null);
        }
        return Result.error("删除失败");
    }
}