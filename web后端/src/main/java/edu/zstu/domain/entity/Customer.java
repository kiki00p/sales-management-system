package edu.zstu.domain.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Customer {
    private String customerId;
    private String customerName;
    private String contact;
    private String phone;
    private String email;
    private String address;
    private String level;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}