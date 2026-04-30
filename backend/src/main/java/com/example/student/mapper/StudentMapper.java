package com.example.student.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.student.entity.Student;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface StudentMapper extends BaseMapper<Student> {

    @Select("SELECT s.*, c.class_name, c.class_code, c.grade, c.major " +
            "FROM student s LEFT JOIN clazz c ON s.class_id = c.id " +
            "WHERE s.deleted = 0")
    List<Student> selectStudentsWithClass();

    @Select("SELECT s.*, c.class_name, c.class_code, c.grade, c.major " +
            "FROM student s LEFT JOIN clazz c ON s.class_id = c.id " +
            "WHERE s.id = #{id} AND s.deleted = 0")
    Student selectStudentWithClassById(@Param("id") Long id);

    @Select("SELECT s.*, c.class_name, c.class_code, c.grade, c.major " +
            "FROM student s LEFT JOIN clazz c ON s.class_id = c.id " +
            "WHERE s.student_no = #{studentNo} AND s.deleted = 0")
    Student selectStudentWithClassByStudentNo(@Param("studentNo") String studentNo);

    @Select("SELECT MAX(CONVERT(SUBSTRING(student_no, 3), UNSIGNED)) " +
            "FROM student WHERE student_no LIKE CONCAT(#{prefix}, '%')")
    Long getMaxStudentNoByPrefix(@Param("prefix") String prefix);
}
