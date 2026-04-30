package com.example.student.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.student.entity.Score;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ScoreMapper extends BaseMapper<Score> {

    @Select("SELECT s.*, stu.name as student_name, stu.student_no, stu.class_id, " +
            "c.class_name, c2.course_name, c2.course_no, c2.term, c2.credit, t.name as teacher_name " +
            "FROM score s " +
            "LEFT JOIN student stu ON s.student_id = stu.id " +
            "LEFT JOIN clazz c ON stu.class_id = c.id " +
            "LEFT JOIN course c2 ON s.course_id = c2.id " +
            "LEFT JOIN teacher t ON c2.teacher_id = t.id " +
            "WHERE s.student_id = #{studentId} AND s.deleted = 0")
    List<Score> selectScoresByStudentId(@Param("studentId") Long studentId);

    @Select("SELECT s.*, stu.name as student_name, stu.student_no, stu.class_id, " +
            "c.class_name, c2.course_name, c2.course_no, c2.term, c2.credit, t.name as teacher_name " +
            "FROM score s " +
            "LEFT JOIN student stu ON s.student_id = stu.id " +
            "LEFT JOIN clazz c ON stu.class_id = c.id " +
            "LEFT JOIN course c2 ON s.course_id = c2.id " +
            "LEFT JOIN teacher t ON c2.teacher_id = t.id " +
            "WHERE s.course_id = #{courseId} AND s.deleted = 0")
    List<Score> selectScoresByCourseId(@Param("courseId") Long courseId);

    @Select("SELECT s.*, stu.name as student_name, stu.student_no, stu.class_id, " +
            "c.class_name, c2.course_name, c2.course_no, c2.term, c2.credit, t.name as teacher_name " +
            "FROM score s " +
            "LEFT JOIN student stu ON s.student_id = stu.id " +
            "LEFT JOIN clazz c ON stu.class_id = c.id " +
            "LEFT JOIN course c2 ON s.course_id = c2.id " +
            "LEFT JOIN teacher t ON c2.teacher_id = t.id " +
            "WHERE s.id = #{id} AND s.deleted = 0")
    Score selectScoreWithDetailById(@Param("id") Long id);
}
