package edu.zstu.mapper;

import edu.zstu.domain.entity.Customer;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface CustomerMapper {

    // 根据客户主键查询单条
    @Select("SELECT * FROM customer WHERE customer_id = #{customerId}")
    Customer getById(String customerId);

    // 查询所有客户（支持模糊查询）
    @Select("<script>" +
            "SELECT * FROM customer " +
            "<where>" +
            "<if test='customerName != null and customerName != \"\"'>" +
            "AND customer_name LIKE CONCAT('%', #{customerName}, '%') " +
            "</if>" +
            "<if test='contact != null and contact != \"\"'>" +
            "AND contact LIKE CONCAT('%', #{contact}, '%') " +
            "</if>" +
            "<if test='phone != null and phone != \"\"'>" +
            "AND phone LIKE CONCAT('%', #{phone}, '%') " +
            "</if>" +
            "<if test='level != null and level != \"\"'>" +
            "AND level = #{level} " +
            "</if>" +
            "</where>" +
            "ORDER BY create_time DESC " +
            "LIMIT #{offset}, #{pageSize}" +
            "</script>")
    List<Customer> list(@Param("customerName") String customerName,
                        @Param("contact") String contact,
                        @Param("phone") String phone,
                        @Param("level") String level,
                        @Param("offset") Integer offset,
                        @Param("pageSize") Integer pageSize);

    // 查询总数（用于分页）
    @Select("<script>" +
            "SELECT COUNT(*) FROM customer " +
            "<where>" +
            "<if test='customerName != null and customerName != \"\"'>" +
            "AND customer_name LIKE CONCAT('%', #{customerName}, '%') " +
            "</if>" +
            "<if test='contact != null and contact != \"\"'>" +
            "AND contact LIKE CONCAT('%', #{contact}, '%') " +
            "</if>" +
            "<if test='phone != null and phone != \"\"'>" +
            "AND phone LIKE CONCAT('%', #{phone}, '%') " +
            "</if>" +
            "<if test='level != null and level != \"\"'>" +
            "AND level = #{level} " +
            "</if>" +
            "</where>" +
            "</script>")
    int count(@Param("customerName") String customerName,
              @Param("contact") String contact,
              @Param("phone") String phone,
              @Param("level") String level);

    // 新增客户
    @Insert("INSERT INTO customer(customer_id, customer_name, contact, phone, email, address, level, create_time, update_time) " +
            "VALUES(#{customerId}, #{customerName}, #{contact}, #{phone}, #{email}, #{address}, #{level}, #{createTime}, #{updateTime})")
    int insert(Customer customer);

    // 更新客户
    @Update("<script>" +
            "UPDATE customer " +
            "<set>" +
            "<if test='customerName != null'>customer_name = #{customerName}, </if>" +
            "<if test='contact != null'>contact = #{contact}, </if>" +
            "<if test='phone != null'>phone = #{phone}, </if>" +
            "<if test='email != null'>email = #{email}, </if>" +
            "<if test='address != null'>address = #{address}, </if>" +
            "<if test='level != null'>level = #{level}, </if>" +
            "update_time = #{updateTime}" +
            "</set>" +
            "WHERE customer_id = #{customerId}" +
            "</script>")
    int update(Customer customer);

    // 删除客户
    @Delete("DELETE FROM customer WHERE customer_id = #{customerId}")
    int deleteById(String customerId);
}