package com.example.student.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.student.entity.StudentCourse;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface StudentCourseMapper extends BaseMapper<StudentCourse> {

    @Select("SELECT sc.*, s.name as student_name, s.student_no, c.course_name, c.course_no, c.term, t.name as teacher_name " +
            "FROM student_course sc " +
            "LEFT JOIN student s ON sc.student_id = s.id " +
            "LEFT JOIN course c ON sc.course_id = c.id " +
            "LEFT JOIN teacher t ON c.teacher_id = t.id " +
            "WHERE sc.student_id = #{studentId} AND sc.deleted = 0 AND sc.status = 1")
    List<StudentCourse> selectStudentCoursesByStudentId(@Param("studentId") Long studentId);

    @Select("SELECT sc.*, s.name as student_name, s.student_no, c.course_name, c.course_no, c.term, t.name as teacher_name " +
            "FROM student_course sc " +
            "LEFT JOIN student s ON sc.student_id = s.id " +
            "LEFT JOIN course c ON sc.course_id = c.id " +
            "LEFT JOIN teacher t ON c.teacher_id = t.id " +
            "WHERE sc.course_id = #{courseId} AND sc.deleted = 0 AND sc.status = 1")
    List<StudentCourse> selectStudentCoursesByCourseId(@Param("courseId") Long courseId);
}
