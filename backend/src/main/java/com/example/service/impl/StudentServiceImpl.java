package com.example.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.entity.ClassInfo;
import com.example.entity.Student;
import com.example.mapper.ClassInfoMapper;
import com.example.mapper.StudentMapper;
import com.example.service.StudentService;
import com.example.util.StudentNoGenerator;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 学生服务实现类
 */
@Service
public class StudentServiceImpl extends ServiceImpl<StudentMapper, Student> implements StudentService {

    @Autowired
    private ClassInfoMapper classInfoMapper;

    @Override
    public Page<Student> listStudents(Integer pageNum, Integer pageSize, String studentName, String studentNo, Long classId) {
        Page<Student> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Student> queryWrapper = new LambdaQueryWrapper<>();

        if (StringUtils.isNotBlank(studentName)) {
            queryWrapper.like(Student::getStudentName, studentName);
        }
        if (StringUtils.isNotBlank(studentNo)) {
            queryWrapper.like(Student::getStudentNo, studentNo);
        }
        if (classId != null) {
            queryWrapper.eq(Student::getClassId, classId);
        }

        queryWrapper.orderByDesc(Student::getCreateTime);
        Page<Student> studentPage = this.page(page, queryWrapper);

        // 填充班级信息
        studentPage.getRecords().forEach(this::fillClassInfo);

        return studentPage;
    }

    @Override
    public Student getStudentById(Long studentId) {
        Student student = this.getById(studentId);
        if (student != null) {
            fillClassInfo(student);
        }
        return student;
    }

    @Override
    public Student getStudentByNo(String studentNo) {
        LambdaQueryWrapper<Student> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Student::getStudentNo, studentNo);
        Student student = this.getOne(queryWrapper);
        if (student != null) {
            fillClassInfo(student);
        }
        return student;
    }

    @Override
    public boolean addStudent(Student student) {
        // 自动生成学号
        if (StringUtils.isBlank(student.getStudentNo())) {
            student.setStudentNo(generateStudentNo(student.getClassId()));
        }
        return this.save(student);
    }

    @Override
    public boolean updateStudent(Student student) {
        return this.updateById(student);
    }

    @Override
    public boolean deleteStudent(Long studentId) {
        return this.removeById(studentId);
    }

    @Override
    public boolean deleteStudents(List<Long> studentIds) {
        return this.removeByIds(studentIds);
    }

    @Override
    public List<Student> listStudentsByClassId(Long classId) {
        LambdaQueryWrapper<Student> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Student::getClassId, classId);
        queryWrapper.orderByDesc(Student::getCreateTime);
        List<Student> students = this.list(queryWrapper);
        students.forEach(this::fillClassInfo);
        return students;
    }

    @Override
    public String generateStudentNo(Long classId) {
        LambdaQueryWrapper<Student> queryWrapper = new LambdaQueryWrapper<>();
        if (classId != null) {
            queryWrapper.eq(Student::getClassId, classId);
        }
        int count = (int) this.count(queryWrapper);
        return StudentNoGenerator.generateStudentNo(classId, count);
    }

    /**
     * 填充班级信息
     *
     * @param student 学生信息
     */
    private void fillClassInfo(Student student) {
        if (student.getClassId() != null) {
            ClassInfo classInfo = classInfoMapper.selectById(student.getClassId());
            if (classInfo != null) {
                student.setClassInfo(classInfo);
                student.setClassName(classInfo.getClassName());
                student.setMajor(classInfo.getMajor());
                student.setGrade(classInfo.getGrade());
            }
        }
    }
}
