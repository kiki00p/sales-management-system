package edu.zstu.mapper;

import edu.zstu.domain.entity.OrderItem;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface OrderItemMapper {

    // 根据订单项主键查询单条
    @Select("SELECT * FROM order_item WHERE item_id = #{itemId}")
    OrderItem getById(Long itemId);

    // 根据订单ID查询所有订单项
    @Select("SELECT * FROM order_item WHERE order_id = #{orderId} ORDER BY item_id ASC")
    List<OrderItem> listByOrderId(@Param("orderId") String orderId);

    // 查询所有订单项（支持模糊查询）
    @Select("<script>" +
            "SELECT * FROM order_item " +
            "<where>" +
            "<if test='orderId != null and orderId != \"\"'>" +
            "AND order_id = #{orderId} " +
            "</if>" +
            "<if test='productId != null and productId != \"\"'>" +
            "AND product_id = #{productId} " +
            "</if>" +
            "<if test='productName != null and productName != \"\"'>" +
            "AND product_name LIKE CONCAT('%', #{productName}, '%') " +
            "</if>" +
            "</where>" +
            "ORDER BY item_id DESC " +
            "LIMIT #{offset}, #{pageSize}" +
            "</script>")
    List<OrderItem> list(@Param("orderId") String orderId,
                         @Param("productId") String productId,
                         @Param("productName") String productName,
                         @Param("offset") Integer offset,
                         @Param("pageSize") Integer pageSize);

    // 查询总数（用于分页）
    @Select("<script>" +
            "SELECT COUNT(*) FROM order_item " +
            "<where>" +
            "<if test='orderId != null and orderId != \"\"'>" +
            "AND order_id = #{orderId} " +
            "</if>" +
            "<if test='productId != null and productId != \"\"'>" +
            "AND product_id = #{productId} " +
            "</if>" +
            "<if test='productName != null and productName != \"\"'>" +
            "AND product_name LIKE CONCAT('%', #{productName}, '%') " +
            "</if>" +
            "</where>" +
            "</script>")
    int count(@Param("orderId") String orderId,
              @Param("productId") String productId,
              @Param("productName") String productName);

    // 新增订单项（主键自增）
    @Insert("INSERT INTO order_item(order_id, product_id, product_name, unit_price, quantity, sub_total) " +
            "VALUES(#{orderId}, #{productId}, #{productName}, #{unitPrice}, #{quantity}, #{subTotal})")
    @Options(useGeneratedKeys = true, keyProperty = "itemId")
    int insert(OrderItem orderItem);

    // 更新订单项
    @Update("<script>" +
            "UPDATE order_item " +
            "<set>" +
            "<if test='orderId != null'>order_id = #{orderId}, </if>" +
            "<if test='productId != null'>product_id = #{productId}, </if>" +
            "<if test='productName != null'>product_name = #{productName}, </if>" +
            "<if test='unitPrice != null'>unit_price = #{unitPrice}, </if>" +
            "<if test='quantity != null'>quantity = #{quantity}, </if>" +
            "<if test='subTotal != null'>sub_total = #{subTotal}, </if>" +
            "</set>" +
            "WHERE item_id = #{itemId}" +
            "</script>")
    int update(OrderItem orderItem);

    // 删除订单项
    @Delete("DELETE FROM order_item WHERE item_id = #{itemId}")
    int deleteById(Long itemId);
}