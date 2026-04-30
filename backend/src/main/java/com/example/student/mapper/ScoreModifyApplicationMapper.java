package com.example.student.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.student.entity.ScoreModifyApplication;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ScoreModifyApplicationMapper extends BaseMapper<ScoreModifyApplication> {

    @Select("SELECT a.*, s.name as student_name, s.student_no, " +
            "c2.course_name, c2.course_no, t.name as teacher_name " +
            "FROM score_modify_application a " +
            "LEFT JOIN student s ON a.student_id = s.id " +
            "LEFT JOIN score sc ON a.score_id = sc.id " +
            "LEFT JOIN course c2 ON sc.course_id = c2.id " +
            "LEFT JOIN teacher t ON c2.teacher_id = t.id " +
            "WHERE a.student_id = #{studentId} AND a.deleted = 0")
    List<ScoreModifyApplication> selectByStudentId(@Param("studentId") Long studentId);

    @Select("SELECT a.*, s.name as student_name, s.student_no, " +
            "c2.course_name, c2.course_no, t.name as teacher_name " +
            "FROM score_modify_application a " +
            "LEFT JOIN student s ON a.student_id = s.id " +
            "LEFT JOIN score sc ON a.score_id = sc.id " +
            "LEFT JOIN course c2 ON sc.course_id = c2.id " +
            "LEFT JOIN teacher t ON c2.teacher_id = t.id " +
            "WHERE a.deleted = 0")
    List<ScoreModifyApplication> selectAllWithDetail();

    @Select("SELECT a.*, s.name as student_name, s.student_no, " +
            "c2.course_name, c2.course_no, t.name as teacher_name " +
            "FROM score_modify_application a " +
            "LEFT JOIN student s ON a.student_id = s.id " +
            "LEFT JOIN score sc ON a.score_id = sc.id " +
            "LEFT JOIN course c2 ON sc.course_id = c2.id " +
            "LEFT JOIN teacher t ON c2.teacher_id = t.id " +
            "WHERE a.id = #{id} AND a.deleted = 0")
    ScoreModifyApplication selectByIdWithDetail(@Param("id") Long id);
}
