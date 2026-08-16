package edu.zstu.service.impl;

import edu.zstu.dto.LoginRequest;
import edu.zstu.dto.LoginResponse;
import edu.zstu.domain.Result;
import edu.zstu.domain.entity.SysUser;
import edu.zstu.mapper.SysUserMapper;
import edu.zstu.service.AuthService;
import edu.zstu.util.TokenUtil;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class AuthServiceImpl implements AuthService {

    private final SysUserMapper sysUserMapper;
    private final TokenUtil tokenUtil;

    public AuthServiceImpl(SysUserMapper sysUserMapper, TokenUtil tokenUtil) {
        this.sysUserMapper = sysUserMapper;
        this.tokenUtil = tokenUtil;
    }

    @Override
    public Result<LoginResponse> login(LoginRequest request) {
        SysUser user = sysUserMapper.getByUsername(request.getUsername());
        
        if (user == null) {
            return Result.error("用户名或密码错误");
        }

        if (user.getStatus() != 1) {
            return Result.error("账号已被禁用");
        }

        if (!request.getPassword().equals(user.getPassword())) {
            return Result.error("用户名或密码错误");
        }

        String token = tokenUtil.createToken(user.getUserId(), user.getUsername(), user.getRole());

        user.setToken(token);
        user.setUpdateTime(LocalDateTime.now());
        sysUserMapper.update(user);

        LoginResponse response = new LoginResponse();
        response.setToken(token);
        response.setUsername(user.getUsername());
        response.setNickname(user.getNickname());
        response.setRole(user.getRole());

        return Result.success(response);
    }
}