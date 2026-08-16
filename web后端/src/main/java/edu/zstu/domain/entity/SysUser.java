package edu.zstu.domain.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class SysUser {
    private Long userId;
    private String username;
    @JsonIgnore
    private String password;
    private String nickname;
    private String role;
    private String phone;
    private Integer status;
    @JsonIgnore
    private String token;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}