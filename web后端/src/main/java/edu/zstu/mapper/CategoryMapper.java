package edu.zstu.mapper;

import edu.zstu.domain.entity.Category;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface CategoryMapper {

    // 根据分类主键查询单条
    @Select("SELECT * FROM category WHERE category_id = #{categoryId}")
    Category getById(Long categoryId);

    // 查询所有分类（支持模糊查询）
    @Select("<script>" +
            "SELECT * FROM category " +
            "<where>" +
            "<if test='categoryName != null and categoryName != \"\"'>" +
            "AND category_name LIKE CONCAT('%', #{categoryName}, '%') " +
            "</if>" +
            "<if test='parentId != null'>" +
            "AND parent_id = #{parentId} " +
            "</if>" +
            "</where>" +
            "ORDER BY create_time DESC " +
            "LIMIT #{offset}, #{pageSize}" +
            "</script>")
    List<Category> list(@Param("categoryName") String categoryName,
                        @Param("parentId") Long parentId,
                        @Param("offset") Integer offset,
                        @Param("pageSize") Integer pageSize);

    // 查询总数（用于分页）
    @Select("<script>" +
            "SELECT COUNT(*) FROM category " +
            "<where>" +
            "<if test='categoryName != null and categoryName != \"\"'>" +
            "AND category_name LIKE CONCAT('%', #{categoryName}, '%') " +
            "</if>" +
            "<if test='parentId != null'>" +
            "AND parent_id = #{parentId} " +
            "</if>" +
            "</where>" +
            "</script>")
    int count(@Param("categoryName") String categoryName,
              @Param("parentId") Long parentId);

    // 新增分类（主键自增）
    @Insert("INSERT INTO category(category_name, parent_id, create_time) " +
            "VALUES(#{categoryName}, #{parentId}, #{createTime})")
    @Options(useGeneratedKeys = true, keyProperty = "categoryId")
    int insert(Category category);

    // 更新分类
    @Update("<script>" +
            "UPDATE category " +
            "<set>" +
            "<if test='categoryName != null'>category_name = #{categoryName}, </if>" +
            "<if test='parentId != null'>parent_id = #{parentId}, </if>" +
            "</set>" +
            "WHERE category_id = #{categoryId}" +
            "</script>")
    int update(Category category);

    // 删除分类
    @Delete("DELETE FROM category WHERE category_id = #{categoryId}")
    int deleteById(Long categoryId);
}