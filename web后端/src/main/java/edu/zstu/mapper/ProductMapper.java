package edu.zstu.mapper;

import edu.zstu.domain.entity.Product;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ProductMapper {

    // 根据商品主键查询单条
    @Select("SELECT * FROM product WHERE product_id = #{productId}")
    Product getById(String productId);

    // 查询所有商品（支持模糊查询）
    @Select("<script>" +
            "SELECT * FROM product " +
            "<where>" +
            "<if test='productName != null and productName != \"\"'>" +
            "AND product_name LIKE CONCAT('%', #{productName}, '%') " +
            "</if>" +
            "<if test='categoryId != null'>" +
            "AND category_id = #{categoryId} " +
            "</if>" +
            "<if test='status != null'>" +
            "AND status = #{status} " +
            "</if>" +
            "</where>" +
            "ORDER BY create_time DESC " +
            "LIMIT #{offset}, #{pageSize}" +
            "</script>")
    List<Product> list(@Param("productName") String productName,
                        @Param("categoryId") Long categoryId,
                        @Param("status") Integer status,
                        @Param("offset") Integer offset,
                        @Param("pageSize") Integer pageSize);

    // 查询总数（用于分页）
    @Select("<script>" +
            "SELECT COUNT(*) FROM product " +
            "<where>" +
            "<if test='productName != null and productName != \"\"'>" +
            "AND product_name LIKE CONCAT('%', #{productName}, '%') " +
            "</if>" +
            "<if test='categoryId != null'>" +
            "AND category_id = #{categoryId} " +
            "</if>" +
            "<if test='status != null'>" +
            "AND status = #{status} " +
            "</if>" +
            "</where>" +
            "</script>")
    int count(@Param("productName") String productName,
              @Param("categoryId") Long categoryId,
              @Param("status") Integer status);

    // 新增商品
    @Insert("INSERT INTO product(product_id, product_name, category_id, price, cost_price, stock, product_img, description, status, create_time, update_time) " +
            "VALUES(#{productId}, #{productName}, #{categoryId}, #{price}, #{costPrice}, #{stock}, #{productImg}, #{description}, #{status}, #{createTime}, #{updateTime})")
    int insert(Product product);

    // 更新商品
    @Update("<script>" +
            "UPDATE product " +
            "<set>" +
            "<if test='productName != null'>product_name = #{productName}, </if>" +
            "<if test='categoryId != null'>category_id = #{categoryId}, </if>" +
            "<if test='price != null'>price = #{price}, </if>" +
            "<if test='costPrice != null'>cost_price = #{costPrice}, </if>" +
            "<if test='stock != null'>stock = #{stock}, </if>" +
            "<if test='productImg != null'>product_img = #{productImg}, </if>" +
            "<if test='description != null'>description = #{description}, </if>" +
            "<if test='status != null'>status = #{status}, </if>" +
            "update_time = #{updateTime}" +
            "</set>" +
            "WHERE product_id = #{productId}" +
            "</script>")
    int update(Product product);

    // 删除商品
    @Delete("DELETE FROM product WHERE product_id = #{productId}")
    int deleteById(String productId);

    // 减库存（库存不足时返回0，不会变成负数）
    @Update("UPDATE product SET stock = stock - #{quantity}, update_time = #{updateTime} " +
            "WHERE product_id = #{productId} AND stock >= #{quantity}")
    int reduceStock(@Param("productId") String productId,
                    @Param("quantity") Integer quantity,
                    @Param("updateTime") java.time.LocalDateTime updateTime);

    // 恢复库存（订单取消时使用）
    @Update("UPDATE product SET stock = stock + #{quantity}, update_time = #{updateTime} " +
            "WHERE product_id = #{productId}")
    int increaseStock(@Param("productId") String productId,
                      @Param("quantity") Integer quantity,
                      @Param("updateTime") java.time.LocalDateTime updateTime);
}