package edu.zstu.controller;

import edu.zstu.domain.PageResult;
import edu.zstu.domain.Result;
import edu.zstu.domain.entity.Customer;
import edu.zstu.mapper.CustomerMapper;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/customer")
public class CustomerController {
    private final CustomerMapper customerMapper;

    public CustomerController(CustomerMapper customerMapper) {
        this.customerMapper = customerMapper;
    }

    // 查询单个客户
    @GetMapping("/{customerId}")
    public Result<Customer> getById(@PathVariable String customerId) {
        Customer customer = customerMapper.getById(customerId);
        if (customer == null) {
            return Result.error("客户不存在");
        }
        return Result.success(customer);
    }

    // 分页查询客户列表（支持模糊查询）
    @GetMapping("/list")
    public Result<PageResult<Customer>> list(
            @RequestParam(required = false) String customerName,
            @RequestParam(required = false) String contact,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String level,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        // 计算分页偏移量
        int offset = (pageNum - 1) * pageSize;
        // 查询列表
        List<Customer> list = customerMapper.list(customerName, contact, phone, level, offset, pageSize);
        // 查询总数
        int total = customerMapper.count(customerName, contact, phone, level);
        return Result.success(new PageResult<>(list, (long) total));
    }

    // 新增客户
    @PostMapping
    public Result<Void> add(@RequestBody Customer customer) {
        // 生成32位UUID作为主键
        customer.setCustomerId(UUID.randomUUID().toString().replace("-", ""));
        customer.setCreateTime(LocalDateTime.now());
        customer.setUpdateTime(LocalDateTime.now());
        int rows = customerMapper.insert(customer);
        if (rows > 0) {
            return Result.success("新增成功", null);
        }
        return Result.error("新增失败");
    }

    // 更新客户
    @PutMapping
    public Result<Void> update(@RequestBody Customer customer) {
        customer.setUpdateTime(LocalDateTime.now());
        int rows = customerMapper.update(customer);
        if (rows > 0) {
            return Result.success("更新成功", null);
        }
        return Result.error("更新失败");
    }

    // 删除客户
    @DeleteMapping("/{customerId}")
    public Result<Void> delete(@PathVariable String customerId) {
        int rows = customerMapper.deleteById(customerId);
        if (rows > 0) {
            return Result.success("删除成功", null);
        }
        return Result.error("删除失败");
    }
}