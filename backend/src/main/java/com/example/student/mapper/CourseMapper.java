package com.example.student.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.student.entity.Course;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CourseMapper extends BaseMapper<Course> {

    @Select("SELECT c.*, t.name as teacher_name " +
            "FROM course c LEFT JOIN teacher t ON c.teacher_id = t.id " +
            "WHERE c.deleted = 0")
    List<Course> selectCoursesWithTeacher();

    @Select("SELECT c.*, t.name as teacher_name " +
            "FROM course c LEFT JOIN teacher t ON c.teacher_id = t.id " +
            "WHERE c.id = #{id} AND c.deleted = 0")
    Course selectCourseWithTeacherById(@Param("id") Long id);

    @Select("SELECT c.*, t.name as teacher_name " +
            "FROM course c LEFT JOIN teacher t ON c.teacher_id = t.id " +
            "WHERE c.teacher_id = #{teacherId} AND c.deleted = 0")
    List<Course> selectCoursesByTeacherId(@Param("teacherId") Long teacherId);
}
