package edu.zstu.domain.entity;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class OrderItem {
    private Long itemId;
    private String orderId;
    private String productId;
    private String productName;
    private BigDecimal unitPrice;
    private Integer quantity;
    private BigDecimal subTotal;
}