package com.example.job_application_tracker.mapper;

import com.example.job_application_tracker.entity.User;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import java.util.List;

@Mapper
public interface UserMapper {

    @Select("SELECT id, username, password, created_at FROM t_user")
    List<User> findAll();

    @Select("SELECT id, username, password, created_at FROM t_user WHERE username = #{username}")
    User findByUsername(String username);

    @Select("SELECT id, username, password, created_at FROM t_user WHERE id = #{id}")
    User findById(Long id);

    @Insert("INSERT INTO t_user (username, password) VALUES (#{username}, #{password})")
    void insert(String username, String password);

    @Update("UPDATE t_user SET password = #{password} WHERE id = #{id}")
    void updatePassword(@Param("id") Long id, @Param("password") String password);
}
