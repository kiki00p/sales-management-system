package edu.zstu.controller;

import edu.zstu.domain.PageResult;
import edu.zstu.domain.Result;
import edu.zstu.domain.entity.OrderItem;
import edu.zstu.mapper.OrderItemMapper;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/order-item")
public class OrderItemController {
    private final OrderItemMapper orderItemMapper;

    public OrderItemController(OrderItemMapper orderItemMapper) {
        this.orderItemMapper = orderItemMapper;
    }

    // 查询单个订单项
    @GetMapping("/{itemId}")
    public Result<OrderItem> getById(@PathVariable Long itemId) {
        OrderItem orderItem = orderItemMapper.getById(itemId);
        if (orderItem == null) {
            return Result.error("订单项不存在");
        }
        return Result.success(orderItem);
    }

    // 分页查询订单项列表（支持模糊查询）
    @GetMapping("/list")
    public Result<PageResult<OrderItem>> list(
            @RequestParam(required = false) String orderId,
            @RequestParam(required = false) String productId,
            @RequestParam(required = false) String productName,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        // 计算分页偏移量
        int offset = (pageNum - 1) * pageSize;
        // 查询列表
        List<OrderItem> list = orderItemMapper.list(orderId, productId, productName, offset, pageSize);
        // 查询总数
        int total = orderItemMapper.count(orderId, productId, productName);
        return Result.success(new PageResult<>(list, (long) total));
    }

    // 新增订单项
    @PostMapping
    public Result<Void> add(@RequestBody OrderItem orderItem) {
        int rows = orderItemMapper.insert(orderItem);
        if (rows > 0) {
            return Result.success("新增成功", null);
        }
        return Result.error("新增失败");
    }

    // 更新订单项
    @PutMapping
    public Result<Void> update(@RequestBody OrderItem orderItem) {
        int rows = orderItemMapper.update(orderItem);
        if (rows > 0) {
            return Result.success("更新成功", null);
        }
        return Result.error("更新失败");
    }

    // 删除订单项
    @DeleteMapping("/{itemId}")
    public Result<Void> delete(@PathVariable Long itemId) {
        int rows = orderItemMapper.deleteById(itemId);
        if (rows > 0) {
            return Result.success("删除成功", null);
        }
        return Result.error("删除失败");
    }
}