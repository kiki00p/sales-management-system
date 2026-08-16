package edu.zstu.controller;

import edu.zstu.domain.PageResult;
import edu.zstu.domain.Result;
import edu.zstu.domain.entity.SysUser;
import edu.zstu.mapper.SysUserMapper;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/sys-user")
public class SysUserController {
    private final SysUserMapper sysUserMapper;

    public SysUserController(SysUserMapper sysUserMapper) {
        this.sysUserMapper = sysUserMapper;
    }

    @GetMapping("/{userId}")
    public Result<SysUser> getById(@PathVariable Long userId) {
        SysUser sysUser = sysUserMapper.getById(userId);
        if (sysUser == null) {
            return Result.error("用户不存在");
        }
        return Result.success(sysUser);
    }

    @GetMapping("/username/{username}")
    public Result<SysUser> getByUsername(@PathVariable String username) {
        SysUser sysUser = sysUserMapper.getByUsername(username);
        if (sysUser == null) {
            return Result.error("用户不存在");
        }
        return Result.success(sysUser);
    }

    @GetMapping("/list")
    public Result<PageResult<SysUser>> list(
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String nickname,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        int offset = (pageNum - 1) * pageSize;
        List<SysUser> list = sysUserMapper.list(username, nickname, role, status, offset, pageSize);
        int total = sysUserMapper.count(username, nickname, role, status);
        return Result.success(new PageResult<>(list, (long) total));
    }

    @PostMapping
    public Result<Void> add(@RequestBody SysUser sysUser) {
        sysUser.setCreateTime(LocalDateTime.now());
        sysUser.setUpdateTime(LocalDateTime.now());
        int rows = sysUserMapper.insert(sysUser);
        if (rows > 0) {
            return Result.success("新增成功", null);
        }
        return Result.error("新增失败");
    }

    @PutMapping
    public Result<Void> update(@RequestBody SysUser sysUser) {
        sysUser.setUpdateTime(LocalDateTime.now());
        int rows = sysUserMapper.update(sysUser);
        if (rows > 0) {
            return Result.success("更新成功", null);
        }
        return Result.error("更新失败");
    }

    @DeleteMapping("/{userId}")
    public Result<Void> delete(@PathVariable Long userId) {
        int rows = sysUserMapper.deleteById(userId);
        if (rows > 0) {
            return Result.success("删除成功", null);
        }
        return Result.error("删除失败");
    }
}