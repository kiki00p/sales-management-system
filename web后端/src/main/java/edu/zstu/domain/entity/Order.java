package edu.zstu.domain.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class Order {
    private String orderId;
    private String customerId;
    private Long userId;
    private LocalDateTime orderTime;
    private BigDecimal totalAmount;
    private Integer payStatus;
    private Integer orderStatus;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}