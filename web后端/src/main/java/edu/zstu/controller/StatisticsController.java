package edu.zstu.controller;

import edu.zstu.dto.OrderDTO;
import edu.zstu.dto.SalesStatistics;
import edu.zstu.domain.PageResult;
import edu.zstu.domain.Result;
import edu.zstu.domain.entity.Order;
import edu.zstu.domain.entity.OrderItem;
import edu.zstu.mapper.*;
import edu.zstu.service.OrderService;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final ProductMapper productMapper;
    private final CustomerMapper customerMapper;
    private final CategoryMapper categoryMapper;

    public StatisticsController(OrderMapper orderMapper, OrderItemMapper orderItemMapper,
                                ProductMapper productMapper, CustomerMapper customerMapper,
                                CategoryMapper categoryMapper) {
        this.orderMapper = orderMapper;
        this.orderItemMapper = orderItemMapper;
        this.productMapper = productMapper;
        this.customerMapper = customerMapper;
        this.categoryMapper = categoryMapper;
    }

    @GetMapping("/overview")
    public Result<SalesStatistics> getOverview(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {

        final LocalDateTime startTime;
        final LocalDateTime endTime;

        if (startDate != null && !startDate.isEmpty()) {
            startTime = LocalDate.parse(startDate).atStartOfDay();
        } else {
            startTime = null;
        }
        if (endDate != null && !endDate.isEmpty()) {
            endTime = LocalDate.parse(endDate).plusDays(1).atStartOfDay();
        } else {
            endTime = null;
        }

        SalesStatistics stats = new SalesStatistics();

        List<Order> orders = orderMapper.list(null, null, null, null, 0, Integer.MAX_VALUE);
        if (startTime != null) {
            orders = orders.stream().filter(o -> o.getOrderTime().isAfter(startTime)).toList();
        }
        if (endTime != null) {
            orders = orders.stream().filter(o -> o.getOrderTime().isBefore(endTime)).toList();
        }

        stats.setTotalOrders(orders.size());
        stats.setTotalAmount(orders.stream().map(Order::getTotalAmount).reduce(BigDecimal.ZERO, BigDecimal::add));

        int totalProducts = 0;
        for (Order order : orders) {
            List<OrderItem> items = orderItemMapper.listByOrderId(order.getOrderId());
            totalProducts += items.stream().mapToInt(OrderItem::getQuantity).sum();
        }
        stats.setTotalProducts(totalProducts);

        Set<String> customerIds = new HashSet<>();
        for (Order order : orders) {
            customerIds.add(order.getCustomerId());
        }
        stats.setTotalCustomers(customerIds.size());

        stats.setCategorySales(getCategorySales(orders));
        stats.setDailySales(getDailySales(orders));
        stats.setProductSales(getProductSales(orders));
        stats.setCustomerSales(getCustomerSales(orders));

        return Result.success(stats);
    }

    private List<SalesStatistics.CategorySales> getCategorySales(List<Order> orders) {
        Map<String, SalesStatistics.CategorySales> categoryMap = new HashMap<>();

        for (Order order : orders) {
            List<OrderItem> items = orderItemMapper.listByOrderId(order.getOrderId());
            for (OrderItem item : items) {
                var product = productMapper.getById(item.getProductId());
                if (product != null && product.getCategoryId() != null) {
                    var category = categoryMapper.getById(product.getCategoryId());
                    if (category != null) {
                        String name = category.getCategoryName();
                        categoryMap.computeIfAbsent(name, k -> {
                            SalesStatistics.CategorySales cs = new SalesStatistics.CategorySales();
                            cs.setCategoryName(name);
                            cs.setTotalAmount(BigDecimal.ZERO);
                            cs.setTotalQuantity(0);
                            return cs;
                        });
                        SalesStatistics.CategorySales cs = categoryMap.get(name);
                        cs.setTotalAmount(cs.getTotalAmount().add(item.getSubTotal()));
                        cs.setTotalQuantity(cs.getTotalQuantity() + item.getQuantity());
                    }
                }
            }
        }

        List<SalesStatistics.CategorySales> result = new ArrayList<>(categoryMap.values());
        result.sort((a, b) -> b.getTotalAmount().compareTo(a.getTotalAmount()));
        return result;
    }

    private List<SalesStatistics.DailySales> getDailySales(List<Order> orders) {
        Map<String, SalesStatistics.DailySales> dailyMap = new HashMap<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        for (Order order : orders) {
            String date = order.getOrderTime().format(formatter);
            dailyMap.computeIfAbsent(date, k -> {
                SalesStatistics.DailySales ds = new SalesStatistics.DailySales();
                ds.setDate(k);
                ds.setTotalAmount(BigDecimal.ZERO);
                ds.setOrderCount(0);
                return ds;
            });
            SalesStatistics.DailySales ds = dailyMap.get(date);
            ds.setTotalAmount(ds.getTotalAmount().add(order.getTotalAmount()));
            ds.setOrderCount(ds.getOrderCount() + 1);
        }

        List<SalesStatistics.DailySales> result = new ArrayList<>(dailyMap.values());
        result.sort(Comparator.comparing(SalesStatistics.DailySales::getDate));
        return result;
    }

    private List<SalesStatistics.ProductSales> getProductSales(List<Order> orders) {
        Map<String, SalesStatistics.ProductSales> productMap = new HashMap<>();

        for (Order order : orders) {
            List<OrderItem> items = orderItemMapper.listByOrderId(order.getOrderId());
            for (OrderItem item : items) {
                String name = item.getProductName();
                productMap.computeIfAbsent(name, k -> {
                    SalesStatistics.ProductSales ps = new SalesStatistics.ProductSales();
                    ps.setProductName(k);
                    ps.setTotalAmount(BigDecimal.ZERO);
                    ps.setTotalQuantity(0);
                    return ps;
                });
                SalesStatistics.ProductSales ps = productMap.get(name);
                ps.setTotalAmount(ps.getTotalAmount().add(item.getSubTotal()));
                ps.setTotalQuantity(ps.getTotalQuantity() + item.getQuantity());
            }
        }

        List<SalesStatistics.ProductSales> result = new ArrayList<>(productMap.values());
        result.sort((a, b) -> b.getTotalAmount().compareTo(a.getTotalAmount()));
        return result.size() > 10 ? result.subList(0, 10) : result;
    }

    private List<SalesStatistics.CustomerSales> getCustomerSales(List<Order> orders) {
        Map<String, SalesStatistics.CustomerSales> customerMap = new HashMap<>();

        for (Order order : orders) {
            var customer = customerMapper.getById(order.getCustomerId());
            String name = customer != null ? customer.getCustomerName() : order.getCustomerId();
            customerMap.computeIfAbsent(name, k -> {
                SalesStatistics.CustomerSales cs = new SalesStatistics.CustomerSales();
                cs.setCustomerName(k);
                cs.setTotalAmount(BigDecimal.ZERO);
                cs.setOrderCount(0);
                return cs;
            });
            SalesStatistics.CustomerSales cs = customerMap.get(name);
            cs.setTotalAmount(cs.getTotalAmount().add(order.getTotalAmount()));
            cs.setOrderCount(cs.getOrderCount() + 1);
        }

        List<SalesStatistics.CustomerSales> result = new ArrayList<>(customerMap.values());
        result.sort((a, b) -> b.getTotalAmount().compareTo(a.getTotalAmount()));
        return result.size() > 10 ? result.subList(0, 10) : result;
    }
}