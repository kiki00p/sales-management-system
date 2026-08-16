package edu.zstu.domain.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class Product {
    private String productId;
    private String productName;
    private Long categoryId;
    private BigDecimal price;
    private BigDecimal costPrice;
    private Integer stock;
    private String productImg;
    private String description;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}