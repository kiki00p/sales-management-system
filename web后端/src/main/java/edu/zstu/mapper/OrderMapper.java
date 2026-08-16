package edu.zstu.mapper;

import edu.zstu.domain.entity.Order;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface OrderMapper {

    // 根据订单主键查询单条
    @Select("SELECT * FROM `order` WHERE order_id = #{orderId}")
    Order getById(String orderId);

    // 查询所有订单（支持模糊查询）
    @Select("<script>" +
            "SELECT * FROM `order` " +
            "<where>" +
            "<if test='customerId != null and customerId != \"\"'>" +
            "AND customer_id = #{customerId} " +
            "</if>" +
            "<if test='userId != null'>" +
            "AND user_id = #{userId} " +
            "</if>" +
            "<if test='payStatus != null'>" +
            "AND pay_status = #{payStatus} " +
            "</if>" +
            "<if test='orderStatus != null'>" +
            "AND order_status = #{orderStatus} " +
            "</if>" +
            "</where>" +
            "ORDER BY create_time DESC " +
            "LIMIT #{offset}, #{pageSize}" +
            "</script>")
    List<Order> list(@Param("customerId") String customerId,
                     @Param("userId") Long userId,
                     @Param("payStatus") Integer payStatus,
                     @Param("orderStatus") Integer orderStatus,
                     @Param("offset") Integer offset,
                     @Param("pageSize") Integer pageSize);

    // 查询总数（用于分页）
    @Select("<script>" +
            "SELECT COUNT(*) FROM `order` " +
            "<where>" +
            "<if test='customerId != null and customerId != \"\"'>" +
            "AND customer_id = #{customerId} " +
            "</if>" +
            "<if test='userId != null'>" +
            "AND user_id = #{userId} " +
            "</if>" +
            "<if test='payStatus != null'>" +
            "AND pay_status = #{payStatus} " +
            "</if>" +
            "<if test='orderStatus != null'>" +
            "AND order_status = #{orderStatus} " +
            "</if>" +
            "</where>" +
            "</script>")
    int count(@Param("customerId") String customerId,
              @Param("userId") Long userId,
              @Param("payStatus") Integer payStatus,
              @Param("orderStatus") Integer orderStatus);

    // 新增订单
    @Insert("INSERT INTO `order`(order_id, customer_id, user_id, order_time, total_amount, pay_status, order_status, remark, create_time, update_time) " +
            "VALUES(#{orderId}, #{customerId}, #{userId}, #{orderTime}, #{totalAmount}, #{payStatus}, #{orderStatus}, #{remark}, #{createTime}, #{updateTime})")
    int insert(Order order);

    // 更新订单
    @Update("<script>" +
            "UPDATE `order` " +
            "<set>" +
            "<if test='customerId != null'>customer_id = #{customerId}, </if>" +
            "<if test='userId != null'>user_id = #{userId}, </if>" +
            "<if test='orderTime != null'>order_time = #{orderTime}, </if>" +
            "<if test='totalAmount != null'>total_amount = #{totalAmount}, </if>" +
            "<if test='payStatus != null'>pay_status = #{payStatus}, </if>" +
            "<if test='orderStatus != null'>order_status = #{orderStatus}, </if>" +
            "<if test='remark != null'>remark = #{remark}, </if>" +
            "update_time = #{updateTime}" +
            "</set>" +
            "WHERE order_id = #{orderId}" +
            "</script>")
    int update(Order order);

    // 删除订单
    @Delete("DELETE FROM `order` WHERE order_id = #{orderId}")
    int deleteById(String orderId);
}