-- =====================================================
-- 班级学生成绩管理系统 —— 建库建表脚本
-- 适用数据库：MySQL 5.6 / 5.7 / 8.0
-- 字符集：utf8mb4（支持中文姓名与课程名）
-- 说明：本脚本为「初始化脚本」，开头先删除同名数据库，可重复执行
--       执行后得到 8 张表 + 完整演示数据
-- =====================================================

DROP DATABASE IF EXISTS grade_management;
CREATE DATABASE grade_management
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_general_ci;

USE grade_management;

-- ---------- 1. 班级表 class_info ----------
CREATE TABLE class_info (
  id          INT AUTO_INCREMENT PRIMARY KEY,
  class_name  VARCHAR(50)  NOT NULL COMMENT '班级名称，如：软件工程2班',
  grade       VARCHAR(20)  DEFAULT NULL COMMENT '年级，如：2024级',
  major       VARCHAR(50)  DEFAULT NULL COMMENT '专业',
  created_at  DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='班级信息表';

-- ---------- 2. 课程表 course ----------
CREATE TABLE course (
  id          INT AUTO_INCREMENT PRIMARY KEY,
  course_name VARCHAR(50)  NOT NULL COMMENT '课程名称',
  credit      DECIMAL(3,1) DEFAULT 0 COMMENT '学分',
  created_at  DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程表';

-- ---------- 3. 学期表 term ----------
CREATE TABLE term (
  id         INT AUTO_INCREMENT PRIMARY KEY,
  term_name  VARCHAR(30) NOT NULL COMMENT '学期名称，如：2026-2027-1',
  start_year VARCHAR(10) DEFAULT NULL COMMENT '起始学年，如：2026',
  semester   TINYINT     DEFAULT NULL COMMENT '学期序号：1 或 2'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学期表';

-- ---------- 4. 用户表 sys_user（管理员/教师/学生统一账号表） ----------
CREATE TABLE sys_user (
  id         INT AUTO_INCREMENT PRIMARY KEY,
  username   VARCHAR(50)  NOT NULL UNIQUE COMMENT '登录名',
  password   VARCHAR(100) NOT NULL COMMENT '密码，首次启动时由 DataInitializer 转为 BCrypt 密文',
  real_name  VARCHAR(50)  NOT NULL COMMENT '真实姓名',
  role       VARCHAR(20)  NOT NULL COMMENT '角色：admin / teacher / student',
  class_id   INT DEFAULT NULL COMMENT '学生所属班级（仅学生使用）',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ---------- 5. 学生表 student ----------
CREATE TABLE student (
  id         INT AUTO_INCREMENT PRIMARY KEY,
  user_id    INT NOT NULL COMMENT '关联 sys_user.id',
  student_no VARCHAR(30) NOT NULL UNIQUE COMMENT '学号',
  name       VARCHAR(50) NOT NULL COMMENT '姓名',
  class_id   INT DEFAULT NULL COMMENT '所属班级',
  CONSTRAINT fk_stu_user  FOREIGN KEY (user_id)  REFERENCES sys_user(id),
  CONSTRAINT fk_stu_class FOREIGN KEY (class_id) REFERENCES class_info(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学生明细表';

-- ---------- 6. 任课关系表 teacher_course（教师—课程—班级） ----------
CREATE TABLE teacher_course (
  id         INT AUTO_INCREMENT PRIMARY KEY,
  teacher_id INT NOT NULL COMMENT '教师 sys_user.id',
  course_id  INT NOT NULL,
  class_id   INT NOT NULL,
  CONSTRAINT fk_tc_course FOREIGN KEY (course_id) REFERENCES course(id),
  CONSTRAINT fk_tc_class  FOREIGN KEY (class_id)  REFERENCES class_info(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='任课关系表';

-- ---------- 7. 成绩表 score（核心表） ----------
CREATE TABLE score (
  id            INT AUTO_INCREMENT PRIMARY KEY,
  student_id    INT NOT NULL COMMENT '关联 student.id',
  course_id     INT NOT NULL,
  class_id      INT NOT NULL,
  term_id       INT NOT NULL,
  usual_score   DECIMAL(5,1) DEFAULT NULL COMMENT '平时成绩 0-100',
  mid_score     DECIMAL(5,1) DEFAULT NULL COMMENT '期中成绩 0-100',
  final_score   DECIMAL(5,1) DEFAULT NULL COMMENT '期末成绩 0-100',
  total_score   DECIMAL(5,1) DEFAULT NULL COMMENT '总评成绩（按参数表权重计算）',
  rank_in_class INT DEFAULT NULL COMMENT '班级内排名',
  is_pass       TINYINT DEFAULT NULL COMMENT '是否及格：1 及格 / 0 不及格',
  makeup_status VARCHAR(20) DEFAULT '无' COMMENT '补考状态：无 / 补考中 / 已通过补考 / 重修',
  created_at    DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at    DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT uk_stu_course_term UNIQUE (student_id, course_id, term_id),
  CONSTRAINT fk_sc_student FOREIGN KEY (student_id) REFERENCES student(id),
  CONSTRAINT fk_sc_course  FOREIGN KEY (course_id)  REFERENCES course(id),
  CONSTRAINT fk_sc_class   FOREIGN KEY (class_id)   REFERENCES class_info(id),
  CONSTRAINT fk_sc_term    FOREIGN KEY (term_id)    REFERENCES term(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='成绩表';

-- ---------- 8. 成绩权重参数表 parameter ----------
-- 说明：本表即「成绩权重参数表」，采用键值对结构。
--       之所以不采用「一行三列」（usual_weight / midterm_weight / final_weight），
--       是为了同时容纳及格线 pass_line 等参数，后续新增参数无需改表结构。
CREATE TABLE parameter (
  id           INT AUTO_INCREMENT PRIMARY KEY,
  config_key   VARCHAR(50)  NOT NULL UNIQUE COMMENT '参数键',
  config_value VARCHAR(200) DEFAULT NULL COMMENT '参数值',
  remark       VARCHAR(100) DEFAULT NULL COMMENT '参数说明'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='成绩权重与系统参数表';

-- 兼容视图：历史代码与脚本中使用过表名 sys_config，保留同名视图指向 parameter，
-- 使既有 SQL 语句不会因表改名而报错。
CREATE VIEW sys_config AS SELECT * FROM parameter;

-- =====================================================
-- 初始数据
-- =====================================================

-- ---------- 班级：3 个 ----------
INSERT INTO class_info (id, class_name, grade, major) VALUES
(1, '软件工程2班', '2024级', '软件工程'),
(2, '软件工程1班', '2024级', '软件工程'),
(3, '计算机科学与技术1班', '2024级', '计算机科学与技术');

-- ---------- 学期：1 个 ----------
INSERT INTO term (id, term_name, start_year, semester) VALUES
(1, '2026-2027-1', '2026', 1);

-- ---------- 课程：6 门 ----------
INSERT INTO course (id, course_name, credit) VALUES
(1, '数据结构', 4.0),
(2, 'Java Web开发', 3.0),
(3, '数据库原理', 3.0),
(4, '操作系统', 4.0),
(5, '计算机网络', 3.0),
(6, '软件工程导论', 2.0);

-- ---------- 用户：管理员 1 + 教师 3 + 学生 11 = 15 个 ----------
-- 密码当前为明文占位，应用首次启动时由 DataInitializer 自动转为 BCrypt 密文
INSERT INTO sys_user (id, username, password, real_name, role, class_id) VALUES
(1,  'admin', 'admin123', '系统管理员', 'admin',   NULL),
(2,  't001',  '123456',   '王老师',     'teacher', NULL),
(3,  't002',  '123456',   '李老师',     'teacher', NULL),
(4,  't003',  '123456',   '张老师',     'teacher', NULL),
(5,  's001',  '123456',   '张伟',       'student', 1),
(6,  's002',  '123456',   '李娜',       'student', 1),
(7,  's003',  '123456',   '王芳',       'student', 1),
(8,  's004',  '123456',   '刘洋',       'student', 1),
(9,  's005',  '123456',   '陈静',       'student', 1),
(10, 's006',  '123456',   '赵磊',       'student', 2),
(11, 's007',  '123456',   '孙悦',       'student', 2),
(12, 's008',  '123456',   '周涛',       'student', 2),
(13, 's009',  '123456',   '吴敏',       'student', 2),
(14, 's010',  '123456',   '郑凯',       'student', 3),
(15, 's011',  '123456',   '冯雪',       'student', 3);

-- ---------- 学生明细：11 个 ----------
INSERT INTO student (id, user_id, student_no, name, class_id) VALUES
(1,  5,  '20241110101', '张伟', 1),
(2,  6,  '20241110102', '李娜', 1),
(3,  7,  '20241110103', '王芳', 1),
(4,  8,  '20241110104', '刘洋', 1),
(5,  9,  '20241110105', '陈静', 1),
(6,  10, '20241110201', '赵磊', 2),
(7,  11, '20241110202', '孙悦', 2),
(8,  12, '20241110203', '周涛', 2),
(9,  13, '20241110204', '吴敏', 2),
(10, 14, '20241110301', '郑凯', 3),
(11, 15, '20241110302', '冯雪', 3);

-- ---------- 任课关系：8 条 ----------
-- 王老师(t001)：数据结构(1班)、Java Web开发(1班)、数据结构(2班)
-- 李老师(t002)：数据库原理(1班)、数据库原理(2班)
-- 张老师(t003)：操作系统(2班)、计算机网络(1班)、软件工程导论(3班)
INSERT INTO teacher_course (id, teacher_id, course_id, class_id) VALUES
(1, 2, 1, 1),
(2, 2, 2, 1),
(3, 3, 3, 1),
(4, 4, 4, 2),
(5, 4, 5, 1),
(6, 3, 3, 2),
(7, 4, 6, 3),
(8, 2, 1, 2);

-- ---------- 演示成绩：数据结构（课程1）· 软件工程2班（班级1）· 5 条 ----------
-- 总评 = 平时×0.3 + 期中×0.3 + 期末×0.4；排名按总评降序
INSERT INTO score
  (student_id, course_id, class_id, term_id, usual_score, mid_score, final_score,
   total_score, rank_in_class, is_pass, makeup_status) VALUES
(1, 1, 1, 1, 85.0, 80.0, 78.0, 80.7, 3, 1, '无'),
(2, 1, 1, 1, 92.0, 88.0, 90.0, 90.0, 1, 1, '无'),
(3, 1, 1, 1, 55.0, 60.0, 58.0, 57.7, 5, 0, '补考中'),
(4, 1, 1, 1, 70.0, 75.0, 72.0, 72.3, 4, 1, '无'),
(5, 1, 1, 1, 88.0, 84.0, 86.0, 86.0, 2, 1, '无');

-- ---------- 成绩权重与系统参数：4 条 ----------
INSERT INTO parameter (id, config_key, config_value, remark) VALUES
(1, 'usual_weight', '0.3', '平时成绩权重（F8 权重折算）'),
(2, 'mid_weight',   '0.3', '期中成绩权重（F8 权重折算）'),
(3, 'final_weight', '0.4', '期末成绩权重（F8 权重折算）'),
(4, 'pass_line',    '60',  '及格分数线');

-- =====================================================
-- 执行完毕后可用以下语句自检
-- =====================================================
-- SELECT COUNT(*) AS 班级数 FROM class_info;       -- 期望 3
-- SELECT COUNT(*) AS 课程数 FROM course;           -- 期望 6
-- SELECT COUNT(*) AS 用户数 FROM sys_user;         -- 期望 15
-- SELECT COUNT(*) AS 学生数 FROM student;          -- 期望 11
-- SELECT COUNT(*) AS 任课关系 FROM teacher_course; -- 期望 8
-- SELECT COUNT(*) AS 成绩数 FROM score;            -- 期望 5
-- SELECT * FROM parameter;                         -- 期望 4 条权重/及格线
