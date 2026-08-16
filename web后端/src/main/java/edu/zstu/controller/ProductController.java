package edu.zstu.controller;

import edu.zstu.domain.PageResult;
import edu.zstu.domain.Result;
import edu.zstu.domain.entity.Product;
import edu.zstu.mapper.ProductMapper;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/product")
public class ProductController {
    private final ProductMapper productMapper;

    public ProductController(ProductMapper productMapper) {
        this.productMapper = productMapper;
    }

    // 查询单个商品
    @GetMapping("/{productId}")
    public Result<Product> getById(@PathVariable String productId) {
        Product product = productMapper.getById(productId);
        if (product == null) {
            return Result.error("商品不存在");
        }
        return Result.success(product);
    }

    // 分页查询商品列表（支持模糊查询）
    @GetMapping("/list")
    public Result<PageResult<Product>> list(
            @RequestParam(required = false) String productName,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        // 计算分页偏移量
        int offset = (pageNum - 1) * pageSize;
        // 查询列表
        List<Product> list = productMapper.list(productName, categoryId, status, offset, pageSize);
        // 查询总数
        int total = productMapper.count(productName, categoryId, status);
        return Result.success(new PageResult<>(list, (long) total));
    }

    // 新增商品
    @PostMapping
    public Result<Void> add(@RequestBody Product product) {
        // 生成32位UUID作为主键
        product.setProductId(UUID.randomUUID().toString().replace("-", ""));
        product.setCreateTime(LocalDateTime.now());
        product.setUpdateTime(LocalDateTime.now());
        int rows = productMapper.insert(product);
        if (rows > 0) {
            return Result.success("新增成功", null);
        }
        return Result.error("新增失败");
    }

    // 更新商品
    @PutMapping
    public Result<Void> update(@RequestBody Product product) {
        product.setUpdateTime(LocalDateTime.now());
        int rows = productMapper.update(product);
        if (rows > 0) {
            return Result.success("更新成功", null);
        }
        return Result.error("更新失败");
    }

    // 删除商品
    @DeleteMapping("/{productId}")
    public Result<Void> delete(@PathVariable String productId) {
        int rows = productMapper.deleteById(productId);
        if (rows > 0) {
            return Result.success("删除成功", null);
        }
        return Result.error("删除失败");
    }
}