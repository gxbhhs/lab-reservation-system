/*
 Navicat Premium Dump SQL

 Source Server         : mysql 1
 Source Server Type    : MySQL
 Source Server Version : 80043 (8.0.43)
 Source Host           : localhost:3306
 Source Schema         : lab_reservation_system

 Target Server Type    : MySQL
 Target Server Version : 80043 (8.0.43)
 File Encoding         : 65001

 Date: 31/12/2026 18:47:22
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for admin
-- ----------------------------
DROP TABLE IF EXISTS `admin`;
CREATE TABLE `admin`  (
  `admin_id` int NOT NULL AUTO_INCREMENT,
  `username` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `password` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '123456',
  `admin_name` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `phone` varchar(15) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `email` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  PRIMARY KEY (`admin_id`) USING BTREE,
  UNIQUE INDEX `username`(`username` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '管理员表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of admin
-- ----------------------------
INSERT INTO `admin` VALUES (1, 'admin1', '123456', '张管理员', '13800138001', 'admin1@example.com');
INSERT INTO `admin` VALUES (2, 'admin2', '123456', '李管理员', '13800138002', 'admin2@example.com');
INSERT INTO `admin` VALUES (3, 'admin3', '123456', 'wa管理员', '13800138001', 'admin1@example.com');

-- ----------------------------
-- Table structure for department
-- ----------------------------
DROP TABLE IF EXISTS `department`;
CREATE TABLE `department`  (
  `dept_id` int NOT NULL AUTO_INCREMENT,
  `dept_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `dept_code` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`dept_id`) USING BTREE,
  UNIQUE INDEX `dept_code`(`dept_code` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '部门信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of department
-- ----------------------------
INSERT INTO `department` VALUES (1, '计算机学院', 'CS');
INSERT INTO `department` VALUES (2, '化学化工学院', 'CH');
INSERT INTO `department` VALUES (3, '物理学院', 'PHY');

-- ----------------------------
-- Table structure for lab_type
-- ----------------------------
DROP TABLE IF EXISTS `lab_type`;
CREATE TABLE `lab_type`  (
  `type_id` int NOT NULL AUTO_INCREMENT,
  `type_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `description` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  PRIMARY KEY (`type_id`) USING BTREE,
  UNIQUE INDEX `type_name`(`type_name` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '实验室类型表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of lab_type
-- ----------------------------
INSERT INTO `lab_type` VALUES (1, '计算机实验室', '配备计算机设备的实验室');
INSERT INTO `lab_type` VALUES (2, '物理实验室', '物理电路实验室');
INSERT INTO `lab_type` VALUES (3, '化学实验室', '化学实验与分析');

-- ----------------------------
-- Table structure for laboratory
-- ----------------------------
DROP TABLE IF EXISTS `laboratory`;
CREATE TABLE `laboratory`  (
  `lab_id` int NOT NULL AUTO_INCREMENT,
  `lab_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `lab_code` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `type_id` int NOT NULL,
  `dept_id` int NOT NULL,
  `admin_id` int NOT NULL,
  `capacity` int NOT NULL,
  `equipment` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL,
  `status` enum('可用','维修中','已停用') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '可用',
  `location` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  PRIMARY KEY (`lab_id`) USING BTREE,
  UNIQUE INDEX `lab_code`(`lab_code` ASC) USING BTREE,
  INDEX `dept_id`(`dept_id` ASC) USING BTREE,
  INDEX `idx_lab_type`(`type_id` ASC) USING BTREE,
  INDEX `idx_lab_status`(`status` ASC) USING BTREE,
  INDEX `idx_lab_admin`(`admin_id` ASC) USING BTREE,
  CONSTRAINT `laboratory_ibfk_1` FOREIGN KEY (`type_id`) REFERENCES `lab_type` (`type_id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `laboratory_ibfk_2` FOREIGN KEY (`dept_id`) REFERENCES `department` (`dept_id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `laboratory_ibfk_3` FOREIGN KEY (`admin_id`) REFERENCES `admin` (`admin_id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `laboratory_chk_1` CHECK (`capacity` > 0)
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '实验室信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of laboratory
-- ----------------------------
INSERT INTO `laboratory` VALUES (1, '计算机实验室1', 'CS-101', 1, 1, 1, 50, '电脑50台，投影仪1台', '可用', '4-南308');
INSERT INTO `laboratory` VALUES (2, '电路实验室', 'EE-101', 2, 3, 2, 30, '实验台30台，投影仪1台', '可用', '4-北201');
INSERT INTO `laboratory` VALUES (3, '化学分析实验室', 'CH-101', 3, 2, 2, 40, '分光光度计30台', '可用', '化学楼D-101');

-- ----------------------------
-- Table structure for reservation_record
-- ----------------------------
DROP TABLE IF EXISTS `reservation_record`;
CREATE TABLE `reservation_record`  (
  `record_id` int NOT NULL AUTO_INCREMENT,
  `student_id` varchar(12) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `lab_id` int NOT NULL,
  `slot_id` int NOT NULL,
  `reservation_date` date NOT NULL,
  `experiment_project` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `apply_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `status` enum('待审核','已通过','已驳回','已取消') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT '待审核',
  `approve_time` timestamp NULL DEFAULT NULL,
  `admin_id` int NULL DEFAULT NULL,
  `feedback` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL,
  PRIMARY KEY (`record_id`) USING BTREE,
  INDEX `slot_id`(`slot_id` ASC) USING BTREE,
  INDEX `admin_id`(`admin_id` ASC) USING BTREE,
  INDEX `idx_record_student`(`student_id` ASC) USING BTREE,
  INDEX `idx_record_lab`(`lab_id` ASC) USING BTREE,
  INDEX `idx_record_status`(`status` ASC) USING BTREE,
  INDEX `idx_record_date`(`reservation_date` ASC) USING BTREE,
  CONSTRAINT `reservation_record_ibfk_1` FOREIGN KEY (`student_id`) REFERENCES `student` (`student_id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `reservation_record_ibfk_2` FOREIGN KEY (`lab_id`) REFERENCES `laboratory` (`lab_id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `reservation_record_ibfk_3` FOREIGN KEY (`slot_id`) REFERENCES `time_slot` (`slot_id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `reservation_record_ibfk_4` FOREIGN KEY (`admin_id`) REFERENCES `admin` (`admin_id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 10 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '预约记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of reservation_record
-- ----------------------------
INSERT INTO `reservation_record` VALUES (1, 'CS20240101', 1, 1, '2026-01-05', 'Java程序设计实验', '2026-01-09 14:07:33', '已通过', NULL, 1, '通过审核');
INSERT INTO `reservation_record` VALUES (2, 'CS20240102', 2, 1, '2026-01-05', '数据库实验', '2026-01-09 14:07:33', '已通过', NULL, 1, '同意使用');
INSERT INTO `reservation_record` VALUES (3, 'CH20240201', 3, 2, '2026-01-12', '化学分析实验', '2026-01-09 14:07:33', '待审核', NULL, NULL, NULL);
INSERT INTO `reservation_record` VALUES (4, 'CS20240101', 2, 1, '2026-01-12', '电路分析实验', '2026-01-09 14:07:33', '待审核', NULL, NULL, NULL);
INSERT INTO `reservation_record` VALUES (6, 'CS20240102', 3, 3, '2026-01-15', '操作系统实验', '2026-01-09 14:13:14', '待审核', NULL, NULL, NULL);
INSERT INTO `reservation_record` VALUES (7, 'CS20240101', 1, 1, '2026-01-20', '多人预约测试1', '2026-01-09 14:13:44', '待审核', NULL, NULL, NULL);
INSERT INTO `reservation_record` VALUES (8, 'CS20240102', 1, 1, '2026-01-20', '多人预约测试2', '2026-01-09 14:13:44', '待审核', NULL, NULL, NULL);
INSERT INTO `reservation_record` VALUES (9, 'CH20240201', 2, 2, '2026-12-31', '电路模拟', '2026-12-31 18:35:21', '待审核', NULL, NULL, NULL);

-- ----------------------------
-- Table structure for student
-- ----------------------------
DROP TABLE IF EXISTS `student`;
CREATE TABLE `student`  (
  `student_id` varchar(12) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `password` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '123456',
  `name` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `gender` varchar(2) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `dept_id` int NOT NULL,
  `phone` varchar(15) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `email` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  PRIMARY KEY (`student_id`) USING BTREE,
  INDEX `idx_student_dept`(`dept_id` ASC) USING BTREE,
  CONSTRAINT `student_ibfk_1` FOREIGN KEY (`dept_id`) REFERENCES `department` (`dept_id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `student_chk_1` CHECK (`gender` in (_utf8mb4'男',_utf8mb4'女'))
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '学生信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of student
-- ----------------------------
INSERT INTO `student` VALUES ('CH20240201', '123456', '赵六', '男', 2, '13800138006', 'zl@example.com');
INSERT INTO `student` VALUES ('CS20240101', '123456', '张三', '男', 1, '13200512001', 'zhangsan@test.com');
INSERT INTO `student` VALUES ('CS20240102', '123456', '王五', '女', 1, '13200512003', 'wangwu@test.com');

-- ----------------------------
-- Table structure for time_slot
-- ----------------------------
DROP TABLE IF EXISTS `time_slot`;
CREATE TABLE `time_slot`  (
  `slot_id` int NOT NULL AUTO_INCREMENT,
  `weekday` enum('周一','周二','周三','周四','周五','周六','周日') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `start_time` time NOT NULL,
  `end_time` time NOT NULL,
  `slot_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`slot_id`) USING BTREE,
  CONSTRAINT `time_slot_chk_1` CHECK (`start_time` < `end_time`)
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '预约时段表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of time_slot
-- ----------------------------
INSERT INTO `time_slot` VALUES (1, '周一', '08:20:00', '10:00:00', '第1-2节');
INSERT INTO `time_slot` VALUES (2, '周一', '10:20:00', '12:00:00', '第3-4节');
INSERT INTO `time_slot` VALUES (3, '周二', '08:20:00', '10:00:00', '第1-2节');

-- ----------------------------
-- View structure for v_admin_lab
-- ----------------------------
DROP VIEW IF EXISTS `v_admin_lab`;
CREATE ALGORITHM = UNDEFINED SQL SECURITY DEFINER VIEW `v_admin_lab` AS select `a`.`admin_id` AS `管理员编号`,`a`.`admin_name` AS `管理员姓名`,`a`.`username` AS `用户名`,`a`.`phone` AS `联系电话`,`a`.`email` AS `电子邮箱`,count(distinct `l`.`lab_id`) AS `管理实验室数`,group_concat(distinct `l`.`lab_name` order by `l`.`lab_name` ASC separator ', ') AS `管理实验室列表`,group_concat(distinct `lt`.`type_name` order by `lt`.`type_name` ASC separator ', ') AS `实验室类型分布`,sum(`l`.`capacity`) AS `总容纳人数`,round(avg(`l`.`capacity`),0) AS `平均容纳人数`,sum((case when (`l`.`status` = '可用') then 1 else 0 end)) AS `可用实验室数`,sum((case when (`l`.`status` = '维修中') then 1 else 0 end)) AS `维修中实验室数`,sum((case when (`l`.`status` = '已停用') then 1 else 0 end)) AS `已停用实验室数`,count(distinct `rr`.`record_id`) AS `负责预约总数`,sum((case when (`rr`.`status` = '待审核') then 1 else 0 end)) AS `待审批预约数`,sum((case when (`rr`.`status` = '已通过') then 1 else 0 end)) AS `已通过预约数`,sum((case when (`rr`.`status` = '已驳回') then 1 else 0 end)) AS `已驳回预约数`,sum((case when (`rr`.`status` = '已取消') then 1 else 0 end)) AS `已取消预约数` from (((`admin` `a` left join `laboratory` `l` on((`a`.`admin_id` = `l`.`admin_id`))) left join `lab_type` `lt` on((`l`.`type_id` = `lt`.`type_id`))) left join `reservation_record` `rr` on((`l`.`lab_id` = `rr`.`lab_id`))) group by `a`.`admin_id`,`a`.`admin_name`,`a`.`username`,`a`.`phone`,`a`.`email`;

-- ----------------------------
-- View structure for v_booking_history
-- ----------------------------
DROP VIEW IF EXISTS `v_booking_history`;
CREATE ALGORITHM = UNDEFINED SQL SECURITY DEFINER VIEW `v_booking_history` AS select `s`.`student_id` AS `学号`,`s`.`name` AS `学生姓名`,`s`.`gender` AS `性别`,`d`.`dept_name` AS `所在部门`,`l`.`lab_name` AS `实验室名称`,`lt`.`type_name` AS `实验室类型`,`ts`.`weekday` AS `星期`,`ts`.`start_time` AS `开始时间`,`ts`.`end_time` AS `结束时间`,`rr`.`reservation_date` AS `预约日期`,`rr`.`experiment_project` AS `实验项目`,`rr`.`status` AS `预约状态`,`rr`.`apply_time` AS `申请时间`,`rr`.`approve_time` AS `审批时间`,`a`.`admin_name` AS `审批管理员`,`rr`.`feedback` AS `审批反馈` from ((((((`reservation_record` `rr` join `student` `s` on((`rr`.`student_id` = `s`.`student_id`))) join `department` `d` on((`s`.`dept_id` = `d`.`dept_id`))) join `laboratory` `l` on((`rr`.`lab_id` = `l`.`lab_id`))) join `lab_type` `lt` on((`l`.`type_id` = `lt`.`type_id`))) join `time_slot` `ts` on((`rr`.`slot_id` = `ts`.`slot_id`))) left join `admin` `a` on((`rr`.`admin_id` = `a`.`admin_id`)));

-- ----------------------------
-- View structure for v_lab_stat
-- ----------------------------
DROP VIEW IF EXISTS `v_lab_stat`;
CREATE ALGORITHM = UNDEFINED SQL SECURITY DEFINER VIEW `v_lab_stat` AS select `l`.`lab_id` AS `实验室编号`,`l`.`lab_name` AS `实验室名称`,`lt`.`type_name` AS `实验室类型`,`d`.`dept_name` AS `所属部门`,`a`.`admin_name` AS `责任管理员`,`l`.`capacity` AS `容纳人数`,`l`.`status` AS `当前状态`,`l`.`location` AS `位置`,count(`rr`.`record_id`) AS `总预约次数`,sum((case when (`rr`.`status` = '已通过') then 1 else 0 end)) AS `已通过次数`,sum((case when (`rr`.`status` = '已驳回') then 1 else 0 end)) AS `已驳回次数`,sum((case when (`rr`.`status` = '待审核') then 1 else 0 end)) AS `待审核次数`,sum((case when (`rr`.`status` = '已取消') then 1 else 0 end)) AS `已取消次数` from ((((`laboratory` `l` left join `lab_type` `lt` on((`l`.`type_id` = `lt`.`type_id`))) left join `department` `d` on((`l`.`dept_id` = `d`.`dept_id`))) left join `admin` `a` on((`l`.`admin_id` = `a`.`admin_id`))) left join `reservation_record` `rr` on((`l`.`lab_id` = `rr`.`lab_id`))) group by `l`.`lab_id`,`l`.`lab_name`,`lt`.`type_name`,`d`.`dept_name`,`a`.`admin_name`,`l`.`capacity`,`l`.`status`,`l`.`location`;

-- ----------------------------
-- View structure for v_student_detail
-- ----------------------------
DROP VIEW IF EXISTS `v_student_detail`;
CREATE ALGORITHM = UNDEFINED SQL SECURITY DEFINER VIEW `v_student_detail` AS select `s`.`student_id` AS `学号`,`s`.`name` AS `姓名`,`s`.`gender` AS `性别`,`d`.`dept_name` AS `所在部门`,`d`.`dept_code` AS `部门代码`,`s`.`phone` AS `联系电话`,`s`.`email` AS `电子邮箱`,count(distinct `rr`.`record_id`) AS `总预约次数`,sum((case when (`rr`.`status` = '已通过') then 1 else 0 end)) AS `已通过次数`,sum((case when (`rr`.`status` = '已驳回') then 1 else 0 end)) AS `已驳回次数`,sum((case when (`rr`.`status` = '待审核') then 1 else 0 end)) AS `待审核次数`,max(`rr`.`apply_time`) AS `最近预约时间` from ((`student` `s` join `department` `d` on((`s`.`dept_id` = `d`.`dept_id`))) left join `reservation_record` `rr` on((`s`.`student_id` = `rr`.`student_id`))) group by `s`.`student_id`,`s`.`name`,`s`.`gender`,`d`.`dept_name`,`d`.`dept_code`,`s`.`phone`,`s`.`email`;

-- ----------------------------
-- Procedure structure for sp_approve_reservation
-- ----------------------------
DROP PROCEDURE IF EXISTS `sp_approve_reservation`;
delimiter ;;
CREATE PROCEDURE `sp_approve_reservation`(IN p_record_id INT,
    IN p_admin_id INT,
    IN p_decision VARCHAR(10),
    IN p_feedback TEXT,
    OUT p_result VARCHAR(200))
BEGIN
    DECLARE v_current_status VARCHAR(10);
    
    SELECT status INTO v_current_status
    FROM reservation_record
    WHERE record_id = p_record_id;
    
    IF v_current_status IS NULL THEN
        SET p_result = '失败：预约记录不存在';
    ELSEIF v_current_status != '待审核' THEN
        SET p_result = CONCAT('失败：预约状态为"', v_current_status, '"，无法审批');
    ELSEIF p_decision NOT IN ('已通过', '已驳回') THEN
        SET p_result = '失败：审批决定必须是"已通过"或"已驳回"';
    ELSE
        UPDATE reservation_record
        SET status = p_decision,
            admin_id = p_admin_id,
            feedback = p_feedback,
            approve_time = NOW()
        WHERE record_id = p_record_id;
        
        IF p_decision = '已通过' THEN
            SET p_result = CONCAT('审批通过！预约编号：', p_record_id, ' 已批准。');
        ELSE
            SET p_result = CONCAT('审批驳回！预约编号：', p_record_id, ' 已被拒绝。');
        END IF;
    END IF;
END
;;
delimiter ;

-- ----------------------------
-- Procedure structure for sp_calculate_usage
-- ----------------------------
DROP PROCEDURE IF EXISTS `sp_calculate_usage`;
delimiter ;;
CREATE PROCEDURE `sp_calculate_usage`(IN p_lab_id INT,
    IN p_start_date DATE,
    IN p_end_date DATE)
BEGIN
    SELECT 
        l.lab_id AS 实验室编号,
        l.lab_name AS 实验室名称,
        lt.type_name AS 实验室类型,
        d.dept_name AS 所属部门,
        a.admin_name AS 管理员,
        l.capacity AS 容纳人数,
        l.status AS 当前状态,
        
        COUNT(rr.record_id) AS 总预约次数,
        SUM(CASE WHEN rr.status = '已通过' THEN 1 ELSE 0 END) AS 已通过次数,
        SUM(CASE WHEN rr.status = '待审核' THEN 1 ELSE 0 END) AS 待审核次数,
        SUM(CASE WHEN rr.status = '已驳回' THEN 1 ELSE 0 END) AS 已驳回次数,
        SUM(CASE WHEN rr.status = '已取消' THEN 1 ELSE 0 END) AS 已取消次数
    FROM laboratory l
    LEFT JOIN lab_type lt ON l.type_id = lt.type_id
    LEFT JOIN department d ON l.dept_id = d.dept_id
    LEFT JOIN admin a ON l.admin_id = a.admin_id
    LEFT JOIN reservation_record rr ON l.lab_id = rr.lab_id
        AND rr.reservation_date BETWEEN p_start_date AND p_end_date
    WHERE (p_lab_id IS NULL OR l.lab_id = p_lab_id)
    GROUP BY l.lab_id, l.lab_name, lt.type_name, d.dept_name, 
             a.admin_name, l.capacity, l.status
    ORDER BY l.lab_id;
END
;;
delimiter ;

-- ----------------------------
-- Procedure structure for sp_query_lab_availability
-- ----------------------------
DROP PROCEDURE IF EXISTS `sp_query_lab_availability`;
delimiter ;;
CREATE PROCEDURE `sp_query_lab_availability`(IN p_date DATE,
    IN p_slot_id INT,
    IN p_type_id INT,
    IN p_dept_id INT)
BEGIN
    SELECT 
        l.lab_id AS 实验室编号,
        l.lab_name AS 实验室名称,
        lt.type_name AS 实验室类型,
        d.dept_name AS 所属部门,
        l.capacity AS 容纳人数,
        l.equipment AS 设备信息,
        l.status AS 当前状态,
        l.location AS 位置,
        a.admin_name AS 管理员,
        CASE 
            WHEN EXISTS (
                SELECT 1 FROM reservation_record rr 
                WHERE rr.lab_id = l.lab_id 
                  AND rr.slot_id = p_slot_id 
                  AND rr.reservation_date = p_date
                  AND rr.status IN ('待审核', '已通过')
            ) THEN '已预约'
            ELSE '可预约'
        END AS 预约状态
    FROM laboratory l
    JOIN lab_type lt ON l.type_id = lt.type_id
    JOIN department d ON l.dept_id = d.dept_id
    LEFT JOIN admin a ON l.admin_id = a.admin_id
    WHERE l.status = '可用'
      AND (p_type_id IS NULL OR l.type_id = p_type_id)
      AND (p_dept_id IS NULL OR l.dept_id = p_dept_id)
    ORDER BY l.lab_name;
END
;;
delimiter ;

-- ----------------------------
-- Procedure structure for sp_statistics_experiment_completion
-- ----------------------------
DROP PROCEDURE IF EXISTS `sp_statistics_experiment_completion`;
delimiter ;;
CREATE PROCEDURE `sp_statistics_experiment_completion`(IN p_start_date DATE,
    IN p_end_date DATE,
    IN p_lab_id INT)
BEGIN
    SELECT 
        l.lab_id AS 实验室编号,
        l.lab_name AS 实验室名称,
        lt.type_name AS 实验室类型,
        
        SUBSTRING_INDEX(rr.experiment_project, '实验', 1) AS 实验项目类型,
        COUNT(rr.record_id) AS 总预约次数,
        SUM(CASE WHEN rr.status = '已通过' THEN 1 ELSE 0 END) AS 已通过次数,
        SUM(CASE WHEN rr.status = '待审核' THEN 1 ELSE 0 END) AS 待审核次数,
        SUM(CASE WHEN rr.status = '已驳回' THEN 1 ELSE 0 END) AS 已驳回次数,
        COUNT(DISTINCT rr.student_id) AS 参与学生数,
        GROUP_CONCAT(DISTINCT s.name ORDER BY s.name SEPARATOR ', ') AS 参与学生名单
    FROM reservation_record rr
    JOIN laboratory l ON rr.lab_id = l.lab_id
    JOIN lab_type lt ON l.type_id = lt.type_id
    JOIN student s ON rr.student_id = s.student_id
    WHERE rr.reservation_date BETWEEN p_start_date AND p_end_date
      AND (p_lab_id IS NULL OR l.lab_id = p_lab_id)
      AND rr.experiment_project IS NOT NULL
      AND rr.experiment_project != ''
    GROUP BY l.lab_id, l.lab_name, lt.type_name, 
             SUBSTRING_INDEX(rr.experiment_project, '实验', 1)
    ORDER BY l.lab_name, 总预约次数 DESC;
END
;;
delimiter ;

-- ----------------------------
-- Procedure structure for sp_student_book
-- ----------------------------
DROP PROCEDURE IF EXISTS `sp_student_book`;
delimiter ;;
CREATE PROCEDURE `sp_student_book`(IN p_student_id VARCHAR(12),
    IN p_lab_id INT,
    IN p_slot_id INT,
    IN p_reservation_date DATE,
    IN p_experiment_project VARCHAR(200),
    OUT p_result VARCHAR(200))
BEGIN
    DECLARE v_lab_status VARCHAR(10);
    DECLARE v_existing_count INT;
    DECLARE v_student_exists INT;
    
    SELECT COUNT(*) INTO v_student_exists
    FROM student
    WHERE student_id = p_student_id;
    
    IF v_student_exists = 0 THEN
        SET p_result = '失败：学生不存在';
    ELSE
        SELECT status INTO v_lab_status
        FROM laboratory
        WHERE lab_id = p_lab_id;
        
        IF v_lab_status IS NULL THEN
            SET p_result = '失败：实验室不存在';
        ELSEIF v_lab_status != '可用' THEN
            SET p_result = CONCAT('失败：实验室状态为"', v_lab_status, '"，不可预约');
        ELSE
            SELECT COUNT(*) INTO v_existing_count
            FROM reservation_record
            WHERE student_id = p_student_id
              AND slot_id = p_slot_id
              AND reservation_date = p_reservation_date
              AND status IN ('待审核', '已通过');
            
            IF v_existing_count > 0 THEN
                SET p_result = '失败：您此时段已有其他预约';
            ELSE
                INSERT INTO reservation_record (
                    student_id, lab_id, slot_id, 
                    reservation_date, experiment_project, 
                    status, apply_time
                ) VALUES (
                    p_student_id, p_lab_id, p_slot_id,
                    p_reservation_date, p_experiment_project,
                    '待审核', NOW()
                );
                
                SET p_result = CONCAT('预约成功！预约编号：', LAST_INSERT_ID(), '，请等待管理员审核。');
            END IF;
        END IF;
    END IF;
END
;;
delimiter ;

-- ----------------------------
-- Triggers structure for table reservation_record
-- ----------------------------
DROP TRIGGER IF EXISTS `trg_prevent_double_booking`;
delimiter ;;
CREATE TRIGGER `trg_prevent_double_booking` BEFORE INSERT ON `reservation_record` FOR EACH ROW BEGIN
    DECLARE v_count INT;
    
    IF NEW.status IN ('待审核', '已通过') THEN
        SELECT COUNT(*) INTO v_count
        FROM reservation_record
        WHERE student_id = NEW.student_id
          AND slot_id = NEW.slot_id
          AND reservation_date = NEW.reservation_date
          AND status IN ('待审核', '已通过');
        
        IF v_count > 0 THEN
            SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = '您此时段已有其他预约';
        END IF;
    END IF;
END
;;
delimiter ;

SET FOREIGN_KEY_CHECKS = 1;
