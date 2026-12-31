# 实验室预约管理系统

基于 Java Swing + JDBC + MySQL 的实验室预约管理系统，支持学生查询与预约实验室、管理员审批预约、设备管理、预约历史查询和使用统计。

## 核心功能
- 学生端：实验室查询、预约实验室、查看与取消我的预约
- 管理员端：预约审批、设备管理、预约历史查询、使用统计
- 登录角色：学生 / 管理员

## 技术栈
- Java 21
- Java Swing
- JDBC
- MySQL 8.0+
- mysql-connector-j-9.5.0

## 项目结构
- lib/：JDBC 驱动
- sql/：数据库脚本
- src/Dao/：数据访问层
- src/Model/：实体类
- src/Util/：数据库工具类
- src/View/：界面层
- src/db.properties.example：数据库配置模板
- src/db.properties：本地配置，不提交

## 运行环境
- JDK 21
- MySQL 8.0+
- IntelliJ IDEA

本项目未使用 Maven/Gradle，第三方依赖为 lib/mysql-connector-j-9.5.0.jar。

## 数据库初始化
1. 启动 MySQL 服务。
2. 在 Navicat 中运行 sql/lab_reservation_system.sql，创建数据库和表数据。
3. 复制 src/db.properties.example 为 src/db.properties，并填写本机数据库密码。

## 运行方式
在 IDEA 中运行主类：
View.LoginFrm

## 测试账号
- 学生：CH20240201 / 123456
- 管理员：参考 sql/lab_reservation_system.sql 中的管理员数据

## 许可证
本项目采用 MIT License，详见 LICENSE 文件。