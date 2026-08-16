package edu.zstu.mapper;

import edu.zstu.domain.entity.SysUser;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface SysUserMapper {

    // 根据用户主键查询单条
    @Select("SELECT * FROM sys_user WHERE user_id = #{userId}")
    SysUser getById(Long userId);

    // 根据用户名查询
    @Select("SELECT * FROM sys_user WHERE username = #{username}")
    SysUser getByUsername(String username);

    // 查询所有用户（支持模糊查询）
    @Select("<script>" +
            "SELECT * FROM sys_user " +
            "<where>" +
            "<if test='username != null and username != \"\"'>" +
            "AND username LIKE CONCAT('%', #{username}, '%') " +
            "</if>" +
            "<if test='nickname != null and nickname != \"\"'>" +
            "AND nickname LIKE CONCAT('%', #{nickname}, '%') " +
            "</if>" +
            "<if test='role != null and role != \"\"'>" +
            "AND role = #{role} " +
            "</if>" +
            "<if test='status != null'>" +
            "AND status = #{status} " +
            "</if>" +
            "</where>" +
            "ORDER BY create_time DESC " +
            "LIMIT #{offset}, #{pageSize}" +
            "</script>")
    List<SysUser> list(@Param("username") String username,
                       @Param("nickname") String nickname,
                       @Param("role") String role,
                       @Param("status") Integer status,
                       @Param("offset") Integer offset,
                       @Param("pageSize") Integer pageSize);

    // 查询总数（用于分页）
    @Select("<script>" +
            "SELECT COUNT(*) FROM sys_user " +
            "<where>" +
            "<if test='username != null and username != \"\"'>" +
            "AND username LIKE CONCAT('%', #{username}, '%') " +
            "</if>" +
            "<if test='nickname != null and nickname != \"\"'>" +
            "AND nickname LIKE CONCAT('%', #{nickname}, '%') " +
            "</if>" +
            "<if test='role != null and role != \"\"'>" +
            "AND role = #{role} " +
            "</if>" +
            "<if test='status != null'>" +
            "AND status = #{status} " +
            "</if>" +
            "</where>" +
            "</script>")
    int count(@Param("username") String username,
              @Param("nickname") String nickname,
              @Param("role") String role,
              @Param("status") Integer status);

    // 新增用户（主键自增）
    @Insert("INSERT INTO sys_user(username, password, nickname, role, phone, status, create_time, update_time) " +
            "VALUES(#{username}, #{password}, #{nickname}, #{role}, #{phone}, #{status}, #{createTime}, #{updateTime})")
    @Options(useGeneratedKeys = true, keyProperty = "userId")
    int insert(SysUser sysUser);

    // 更新用户
    @Update("<script>" +
            "UPDATE sys_user " +
            "<set>" +
            "<if test='username != null'>username = #{username}, </if>" +
            "<if test='password != null'>password = #{password}, </if>" +
            "<if test='nickname != null'>nickname = #{nickname}, </if>" +
            "<if test='role != null'>role = #{role}, </if>" +
            "<if test='phone != null'>phone = #{phone}, </if>" +
            "<if test='status != null'>status = #{status}, </if>" +
            "<if test='token != null'>token = #{token}, </if>" +
            "update_time = #{updateTime}" +
            "</set>" +
            "WHERE user_id = #{userId}" +
            "</script>")
    int update(SysUser sysUser);

    // 删除用户
    @Delete("DELETE FROM sys_user WHERE user_id = #{userId}")
    int deleteById(Long userId);
}