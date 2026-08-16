package edu.zstu.util;

import edu.zstu.domain.entity.SysUser;
import edu.zstu.mapper.SysUserMapper;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@Component
public class TokenUtil {

    private final JwtUtils jwtUtils;
    private final SysUserMapper sysUserMapper;

    public TokenUtil(JwtUtils jwtUtils, SysUserMapper sysUserMapper) {
        this.jwtUtils = jwtUtils;
        this.sysUserMapper = sysUserMapper;
    }

    /**
     * 创建Token
     * @param userId 用户ID
     * @param username 用户名
     * @param role 用户角色
     * @return Token字符串
     */
    public String createToken(Long userId, String username, String role) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", role);
        return jwtUtils.generateToken(userId, username, claims);
    }

    /**
     * 验证Token并获取用户信息
     * @param token Token字符串
     * @return UserDetails对象，如果验证失败返回null
     */
    public UserDetails validateToken(String token) {
        // 先验证Token格式和签名
        if (!jwtUtils.validateToken(token)) {
            return null;
        }

        // 从Token中获取用户ID
        Long userId = jwtUtils.getUserIdFromToken(token);
        if (userId == null) {
            return null;
        }

        // 从数据库查询用户
        SysUser user = sysUserMapper.getById(userId);
        if (user == null) {
            return null;
        }

        // 检查账号是否启用
        if (user.getStatus() != 1) {
            return null;
        }

        // 检查Token是否匹配（可选：如果需要Token唯一性验证）
        // if (!token.equals(user.getToken())) {
        //     return null;
        // }

        // 返回UserDetails对象
        return new User(
                user.getUsername(),
                user.getPassword(),
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + user.getRole()))
        );
    }

    /**
     * 获取当前登录用户
     * @param token Token字符串
     * @return SysUser对象，如果获取失败返回null
     */
    public SysUser getCurrentUser(String token) {
        // 从Token中获取用户ID
        Long userId = jwtUtils.getUserIdFromToken(token);
        if (userId == null) {
            return null;
        }

        // 从数据库查询用户
        return sysUserMapper.getById(userId);
    }

    /**
     * 获取Token中的用户ID
     * @param token Token字符串
     * @return 用户ID，如果解析失败返回null
     */
    public Long getUserId(String token) {
        return jwtUtils.getUserIdFromToken(token);
    }

    /**
     * 获取Token中的用户名
     * @param token Token字符串
     * @return 用户名，如果解析失败返回null
     */
    public String getUsername(String token) {
        return jwtUtils.getUsernameFromToken(token);
    }
}