package edu.zstu.dto;

import edu.zstu.domain.entity.OrderItem;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class OrderDTO {
    private String orderId;
    private String customerId;
    private String customerName;
    private Long userId;
    private LocalDateTime orderTime;
    private BigDecimal totalAmount;
    private Integer payStatus;
    private Integer orderStatus;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private List<OrderItem> items;
}