package com.example.job_application_tracker.mapper;

import com.example.job_application_tracker.dto.StatusCount;
import com.example.job_application_tracker.entity.Application;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ApplicationMapper {

    @Insert("INSERT INTO t_application (user_id, company_name, position, location, channel, salary, status, applied_at, next_interview_time, note) " +
            "VALUES (#{userId}, #{companyName}, #{position}, #{location}, #{channel}, #{salary}, #{status}, #{appliedAt}, #{nextInterviewTime}, #{note})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(Application application);

    @Select("SELECT id, user_id, company_name, position, location, channel, salary, status, applied_at, next_interview_time, note, created_at, updated_at " +
            "FROM t_application WHERE id = #{id}")
    Application findById(Long id);

    @Select("<script>" +
            "SELECT id, user_id, company_name, position, location, channel, salary, status, applied_at, next_interview_time, note, created_at, updated_at " +
            "FROM t_application " +
            "WHERE user_id = #{userId} " +
            "<if test=\"status != null and status != ''\">AND status = #{status}</if>" +
            "<if test=\"keyword != null and keyword != ''\">AND (company_name LIKE CONCAT('%', #{keyword}, '%') OR position LIKE CONCAT('%', #{keyword}, '%'))</if>" +
            "ORDER BY applied_at DESC, id DESC " +
            "LIMIT #{offset}, #{size}" +
            "</script>")
    List<Application> search(Long userId, String status, String keyword, int offset, int size);

    @Select("<script>" +
            "SELECT COUNT(*) FROM t_application " +
            "WHERE user_id = #{userId} " +
            "<if test=\"status != null and status != ''\">AND status = #{status}</if>" +
            "<if test=\"keyword != null and keyword != ''\">AND (company_name LIKE CONCAT('%', #{keyword}, '%') OR position LIKE CONCAT('%', #{keyword}, '%'))</if>" +
            "</script>")
    long count(Long userId, String status, String keyword);

    @Select("SELECT status, COUNT(*) AS count FROM t_application " +
            "WHERE user_id = #{userId} GROUP BY status")
    List<StatusCount> countByStatus(Long userId);

    @Select("SELECT id, user_id, company_name, position, location, channel, salary, status, applied_at, next_interview_time, note, created_at, updated_at " +
            "FROM t_application " +
            "WHERE user_id = #{userId} AND next_interview_time IS NOT NULL " +
            "AND next_interview_time BETWEEN NOW() AND DATE_ADD(NOW(), INTERVAL #{days} DAY) " +
            "ORDER BY next_interview_time ASC")
    List<Application> findUpcoming(Long userId, int days);

    @Update("UPDATE t_application SET company_name = #{companyName}, position = #{position}, location = #{location}, channel = #{channel}, salary = #{salary}, status = #{status}, " +
            "applied_at = #{appliedAt}, next_interview_time = #{nextInterviewTime}, note = #{note} WHERE id = #{id}")
    void update(Application application);

    @Delete("DELETE FROM t_application WHERE id = #{id}")
    void delete(Long id);
}
