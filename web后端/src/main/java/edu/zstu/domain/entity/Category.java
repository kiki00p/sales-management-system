package edu.zstu.domain.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Category {
    private Long categoryId;
    private String categoryName;
    private Long parentId;
    private LocalDateTime createTime;
}