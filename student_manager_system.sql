-- 学生成绩管理系统数据库脚本
-- 创建数据库
CREATE DATABASE IF NOT EXISTS student_manager_system DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE student_manager_system;

-- 班级表
CREATE TABLE IF NOT EXISTS class_info (
    class_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '班级ID',
    class_name VARCHAR(50) NOT NULL COMMENT '班级名称',
    major VARCHAR(100) NOT NULL COMMENT '专业',
    grade VARCHAR(20) NOT NULL COMMENT '年级',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='班级表';

-- 学生表
CREATE TABLE IF NOT EXISTS student (
    student_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '学生ID',
    student_no VARCHAR(20) NOT NULL UNIQUE COMMENT '学号',
    student_name VARCHAR(50) NOT NULL COMMENT '学生姓名',
    gender CHAR(1) DEFAULT 'M' COMMENT '性别(M:男, F:女)',
    class_id BIGINT NOT NULL COMMENT '班级ID',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '电话',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (class_id) REFERENCES class_info(class_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学生表';

-- 课程表
CREATE TABLE IF NOT EXISTS course (
    course_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '课程ID',
    course_no VARCHAR(20) NOT NULL UNIQUE COMMENT '课程编号',
    course_name VARCHAR(100) NOT NULL COMMENT '课程名称',
    credit DOUBLE NOT NULL COMMENT '学分',
    hours INT NOT NULL COMMENT '学时',
    semester VARCHAR(20) NOT NULL COMMENT '开课学期(如:2023-2024-1)',
    teacher_name VARCHAR(50) COMMENT '授课教师',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程表';

-- 成绩表
CREATE TABLE IF NOT EXISTS score (
    score_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '成绩ID',
    student_id BIGINT NOT NULL COMMENT '学生ID',
    course_id BIGINT NOT NULL COMMENT '课程ID',
    score DOUBLE COMMENT '成绩(可为空,表示未录入)',
    status TINYINT DEFAULT 0 COMMENT '状态(0:未录入,1:已录入,2:修改申请中)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (student_id) REFERENCES student(student_id) ON DELETE CASCADE,
    FOREIGN KEY (course_id) REFERENCES course(course_id) ON DELETE CASCADE,
    UNIQUE KEY uk_student_course (student_id, course_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='成绩表';

-- 成绩修改申请表
CREATE TABLE IF NOT EXISTS score_modification_apply (
    apply_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '申请ID',
    score_id BIGINT NOT NULL COMMENT '成绩ID',
    student_id BIGINT NOT NULL COMMENT '学生ID',
    course_id BIGINT NOT NULL COMMENT '课程ID',
    original_score DOUBLE NOT NULL COMMENT '原成绩',
    requested_score DOUBLE NOT NULL COMMENT '申请修改的成绩',
    reason TEXT COMMENT '修改原因',
    status TINYINT DEFAULT 0 COMMENT '状态(0:待审批,1:已通过,2:已拒绝)',
    applicant_name VARCHAR(50) COMMENT '申请人姓名',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (score_id) REFERENCES score(score_id) ON DELETE CASCADE,
    FOREIGN KEY (student_id) REFERENCES student(student_id) ON DELETE CASCADE,
    FOREIGN KEY (course_id) REFERENCES course(course_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='成绩修改申请表';

-- 教师表(用于教师登录)
CREATE TABLE IF NOT EXISTS teacher (
    teacher_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '教师ID',
    teacher_no VARCHAR(20) NOT NULL UNIQUE COMMENT '教师工号',
    teacher_name VARCHAR(50) NOT NULL COMMENT '教师姓名',
    gender CHAR(1) DEFAULT 'M' COMMENT '性别(M:男, F:女)',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '电话',
    password VARCHAR(255) DEFAULT '123456' COMMENT '密码',
    role TINYINT DEFAULT 1 COMMENT '角色(0:管理员,1:教师)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='教师表';

-- 插入测试数据
-- 班级数据
INSERT INTO class_info (class_name, major, grade) VALUES
('计算机科学与技术1班', '计算机科学与技术', '2020级'),
('计算机科学与技术2班', '计算机科学与技术', '2020级'),
('软件工程1班', '软件工程', '2020级'),
('软件工程2班', '软件工程', '2020级'),
('计算机科学与技术1班', '计算机科学与技术', '2021级'),
('软件工程1班', '软件工程', '2021级');

-- 学生数据(学号自动生成)
INSERT INTO student (student_no, student_name, gender, class_id, email, phone) VALUES
('2020010101', '张三', 'M', 1, 'zhangsan@example.com', '13800138001'),
('2020010102', '李四', 'F', 1, 'lisi@example.com', '13800138002'),
('2020010103', '王五', 'M', 1, 'wangwu@example.com', '13800138003'),
('2020010201', '赵六', 'M', 2, 'zhaoliu@example.com', '13800138004'),
('2020010202', '钱七', 'F', 2, 'qianqi@example.com', '13800138005'),
('2020020101', '孙八', 'M', 3, 'sunba@example.com', '13800138006'),
('2020020102', '周九', 'F', 3, 'zhoujiu@example.com', '13800138007'),
('2021010101', '吴十', 'M', 5, 'wushi@example.com', '13800138008');

-- 课程数据
INSERT INTO course (course_no, course_name, credit, hours, semester, teacher_name) VALUES
('CS1001', '数据结构', 4.0, 64, '2023-2024-1', '张教授'),
('CS1002', '数据库原理', 3.5, 56, '2023-2024-1', '李教授'),
('CS1003', '操作系统', 4.0, 64, '2023-2024-1', '王教授'),
('CS1004', '计算机网络', 3.0, 48, '2023-2024-2', '赵教授'),
('CS1005', 'Java程序设计', 3.5, 56, '2023-2024-2', '刘教授'),
('CS1006', '软件工程', 3.0, 48, '2024-2025-1', '陈教授');

-- 教师数据
INSERT INTO teacher (teacher_no, teacher_name, gender, email, phone, password, role) VALUES
('T001', '张教授', 'M', 'zhang@example.com', '13900139001', 'e10adc3949ba59abbe56e057f20f883e', 1),
('T002', '李教授', 'F', 'li@example.com', '13900139002', 'e10adc3949ba59abbe56e057f20f883e', 1),
('T003', '王教授', 'M', 'wang@example.com', '13900139003', 'e10adc3949ba59abbe56e057f20f883e', 0),
('T004', '赵教授', 'M', 'zhao@example.com', '13900139004', 'e10adc3949ba59abbe56e057f20f883e', 1),
('T005', '刘教授', 'F', 'liu@example.com', '13900139005', 'e10adc3949ba59abbe56e057f20f883e', 1),
('T006', '陈教授', 'M', 'chen@example.com', '13900139006', 'e10adc3949ba59abbe56e057f20f883e', 1);

-- 成绩数据
INSERT INTO score (student_id, course_id, score, status) VALUES
(1, 1, 85.5, 1),
(1, 2, 90.0, 1),
(1, 3, 78.0, 1),
(2, 1, 92.5, 1),
(2, 2, 88.0, 1),
(2, 3, 95.0, 1),
(3, 1, 75.0, 1),
(3, 2, 82.0, 1),
(3, 3, 70.0, 1),
(4, 1, 88.0, 1),
(4, 2, 85.0, 1),
(4, 3, 90.0, 1),
(5, 1, 90.0, 1),
(5, 2, 92.0, 1),
(5, 3, 88.0, 1),
(6, 1, 82.0, 1),
(6, 2, 78.0, 1),
(6, 3, 85.0, 1),
(7, 1, 78.0, 1),
(7, 2, 80.0, 1),
(7, 3, 72.0, 1),
(8, 1, 85.0, 1),
(8, 2, 90.0, 1),
(8, 3, 88.0, 1);
