package edu.zstu;

import edu.zstu.domain.entity.Order;
import edu.zstu.domain.entity.OrderItem;
import edu.zstu.dto.OrderDTO;
import edu.zstu.service.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
class OrderStockTests {
    @Autowired private JdbcTemplate jdbc;
    @Autowired private OrderService orders;
    @Autowired private PlatformTransactionManager transactions;

    private String fixtureId;
    private Long userId;

    @BeforeEach
    void insertFixtures() {
        fixtureId = UUID.randomUUID().toString().replace("-", "");
        jdbc.update("INSERT INTO sys_user (username, password, status) VALUES (?, 'test', 0)", fixtureId);
        userId = jdbc.queryForObject("SELECT user_id FROM sys_user WHERE username = ?", Long.class, fixtureId);
        jdbc.update("INSERT INTO customer (customer_id, customer_name, phone) VALUES (?, '测试客户', '00000000000')",
                fixtureId);
        jdbc.update("INSERT INTO product (product_id, product_name, price, cost_price, stock) "
                + "VALUES (?, '测试商品', 2.00, 1.00, 3)", fixtureId);
    }

    @Test
    void repeatedCancellationAndReopeningKeepStockBalanced() {
        String orderId = createOrder(1, 2);
        assertEquals(1, stock());

        for (int round = 0; round < 2; round++) {
            assertEquals(200, orders.updateOrder(withStatus(orderId, 4)).getCode());
            assertEquals(3, stock());
            assertEquals(200, orders.updateOrder(withStatus(orderId, 4)).getCode());
            assertEquals(3, stock());
            assertEquals(200, orders.updateOrder(withStatus(orderId, 1)).getCode());
            assertEquals(1, stock());
            assertEquals(200, orders.updateOrder(withStatus(orderId, 1)).getCode());
            assertEquals(1, stock());
        }
    }

    @Test
    void reopeningWithoutEnoughStockMarksStatusUpdateForRollback() {
        String orderId = createOrder(4, 2);
        assertEquals(3, stock());
        jdbc.update("UPDATE product SET stock = 1 WHERE product_id = ?", fixtureId);

        new TransactionTemplate(transactions).executeWithoutResult(status -> {
            assertThrows(IllegalStateException.class, () -> orders.updateOrder(withStatus(orderId, 1)));
            assertTrue(status.isRollbackOnly());
        });
    }

    private String createOrder(int status, int quantity) {
        OrderItem item = new OrderItem();
        item.setProductId(fixtureId);
        item.setProductName("测试商品");
        item.setQuantity(quantity);

        OrderDTO request = new OrderDTO();
        request.setCustomerId(fixtureId);
        request.setUserId(userId);
        request.setOrderStatus(status);
        request.setItems(List.of(item));

        assertEquals(200, orders.createOrder(request).getCode());
        return jdbc.queryForObject("SELECT order_id FROM `order` WHERE customer_id = ?", String.class, fixtureId);
    }

    private Order withStatus(String orderId, int status) {
        Order order = new Order();
        order.setOrderId(orderId);
        order.setOrderStatus(status);
        return order;
    }

    private int stock() {
        return jdbc.queryForObject("SELECT stock FROM product WHERE product_id = ?", Integer.class, fixtureId);
    }
}
