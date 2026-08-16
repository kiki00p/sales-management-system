package edu.zstu.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class SalesStatistics {
    private BigDecimal totalAmount;
    private Integer totalOrders;
    private Integer totalProducts;
    private Integer totalCustomers;
    private List<CategorySales> categorySales;
    private List<DailySales> dailySales;
    private List<ProductSales> productSales;
    private List<CustomerSales> customerSales;

    @Data
    public static class CategorySales {
        private String categoryName;
        private BigDecimal totalAmount;
        private Integer totalQuantity;
    }

    @Data
    public static class DailySales {
        private String date;
        private BigDecimal totalAmount;
        private Integer orderCount;
    }

    @Data
    public static class ProductSales {
        private String productName;
        private BigDecimal totalAmount;
        private Integer totalQuantity;
    }

    @Data
    public static class CustomerSales {
        private String customerName;
        private BigDecimal totalAmount;
        private Integer orderCount;
    }
}