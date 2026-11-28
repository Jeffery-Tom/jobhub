package com.tom.xmprov2.mapper;

import com.tom.xmprov2.entity.ResumeAnalysis;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

public interface ResumeAnalysisMapper {

    @Insert("insert into resume_analysis (user_id, original_file, target_position, status) " +
            "values (#{userId}, #{originalFile}, #{targetPosition}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(ResumeAnalysis analysis);

    @Select("select * from resume_analysis where id = #{id}")
    ResumeAnalysis selectById(Long id);

    @Select("select * from resume_analysis where user_id = #{userId} order by created_at desc")
    List<ResumeAnalysis> selectByUserId(Long userId);

    @Update("update resume_analysis set status = #{status} where id = #{id}")
    void updateStatus(@Param("id") Long id, @Param("status") String status);

    @Update("update resume_analysis set report_json = #{reportJson}, score_total = #{scoreTotal}, " +
            "score_completeness = #{scoreCompleteness}, score_professional = #{scoreProfessional}, " +
            "score_match = #{scoreMatch}, score_layout = #{scoreLayout}, status = 'DONE' " +
            "where id = #{id}")
    void updateReport(ResumeAnalysis analysis);

    /** 仅当仍在 ANALYZING 时才置 FAILED，避免后失败的任务覆盖已成功的 DONE */
    @Update("update resume_analysis set status = 'FAILED' where id = #{id} and status = 'ANALYZING'")
    void markFailedIfAnalyzing(@Param("id") Long id);
}
