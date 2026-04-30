package com.example.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Random;

/**
 * 学号生成工具类
 */
public class StudentNoGenerator {

    private static final DateTimeFormatter YEAR_FORMATTER = DateTimeFormatter.ofPattern("yyyy");
    private static final Random RANDOM = new Random();

    /**
     * 生成学号
     * 规则：年份(4位) + 专业代码(2位) + 班级序号(2位) + 学生序号(2位)
     * 简化版本：年份(4位) + 随机数(6位)
     *
     * @return 生成的学号
     */
    public static String generateStudentNo() {
        String year = LocalDate.now().format(YEAR_FORMATTER);
        int random = 100000 + RANDOM.nextInt(900000);
        return year + random;
    }

    /**
     * 生成学号（带班级信息）
     *
     * @param classId   班级ID
     * @param studentNoCount 该班级已有学生数量
     * @return 生成的学号
     */
    public static String generateStudentNo(Long classId, int studentNoCount) {
        String year = LocalDate.now().format(YEAR_FORMATTER);
        // 班级ID取最后4位，不足则补0
        String classStr = String.format("%04d", classId % 10000);
        // 学生序号，从1开始
        String studentNo = String.format("%02d", studentNoCount + 1);
        return year + classStr + studentNo;
    }
}
