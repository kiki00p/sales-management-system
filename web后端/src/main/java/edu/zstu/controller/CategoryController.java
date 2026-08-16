package edu.zstu.controller;

import edu.zstu.domain.PageResult;
import edu.zstu.domain.Result;
import edu.zstu.domain.entity.Category;
import edu.zstu.mapper.CategoryMapper;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/category")
public class CategoryController {
    private final CategoryMapper categoryMapper;

    public CategoryController(CategoryMapper categoryMapper) {
        this.categoryMapper = categoryMapper;
    }

    // 查询单个分类
    @GetMapping("/{categoryId}")
    public Result<Category> getById(@PathVariable Long categoryId) {
        Category category = categoryMapper.getById(categoryId);
        if (category == null) {
            return Result.error("分类不存在");
        }
        return Result.success(category);
    }

    // 分页查询分类列表（支持模糊查询）
    @GetMapping("/list")
    public Result<PageResult<Category>> list(
            @RequestParam(required = false) String categoryName,
            @RequestParam(required = false) Long parentId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        // 计算分页偏移量
        int offset = (pageNum - 1) * pageSize;
        // 查询列表
        List<Category> list = categoryMapper.list(categoryName, parentId, offset, pageSize);
        // 查询总数
        int total = categoryMapper.count(categoryName, parentId);
        return Result.success(new PageResult<>(list, (long) total));
    }

    // 新增分类
    @PostMapping
    public Result<Void> add(@RequestBody Category category) {
        category.setCreateTime(LocalDateTime.now());
        int rows = categoryMapper.insert(category);
        if (rows > 0) {
            return Result.success("新增成功", null);
        }
        return Result.error("新增失败");
    }

    // 更新分类
    @PutMapping
    public Result<Void> update(@RequestBody Category category) {
        int rows = categoryMapper.update(category);
        if (rows > 0) {
            return Result.success("更新成功", null);
        }
        return Result.error("更新失败");
    }

    // 删除分类
    @DeleteMapping("/{categoryId}")
    public Result<Void> delete(@PathVariable Long categoryId) {
        int rows = categoryMapper.deleteById(categoryId);
        if (rows > 0) {
            return Result.success("删除成功", null);
        }
        return Result.error("删除失败");
    }
}