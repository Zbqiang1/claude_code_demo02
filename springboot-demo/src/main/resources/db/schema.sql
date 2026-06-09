-- ==========================================
-- 数据库建表脚本
-- 数据库名：springboot_demo
-- MySQL 版本：8.0+
-- ==========================================

-- 创建数据库（如不存在）
CREATE DATABASE IF NOT EXISTS `springboot_demo`
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_general_ci;

USE `springboot_demo`;

-- ==========================================
-- 用户表
-- ==========================================
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user`
(
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `username`    VARCHAR(64)  NOT NULL COMMENT '用户名',
    `password`    VARCHAR(128) NOT NULL COMMENT '密码（BCrypt 加密）',
    `real_name`   VARCHAR(64)  DEFAULT NULL COMMENT '真实姓名',
    `email`       VARCHAR(128) DEFAULT NULL COMMENT '邮箱',
    `phone`       VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
    `gender`      TINYINT      DEFAULT 0 COMMENT '性别：0-未知 1-男 2-女',
    `status`      TINYINT      DEFAULT 1 COMMENT '状态：0-禁用 1-启用',
    `role`        VARCHAR(32)  DEFAULT 'ROLE_USER' COMMENT '角色：ROLE_USER-普通用户 ROLE_ADMIN-管理员',
    `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted`     TINYINT      DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    KEY           `idx_create_time` (`create_time`),
    KEY           `idx_phone` (`phone`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT ='系统用户表';

-- ==========================================
-- 插入测试数据（密码均为 BCrypt 加密的 "123456"）
-- 通过 /api/auth/register 接口注册的用户会自动使用 BCrypt 加密
-- ==========================================
INSERT INTO `sys_user` (`username`, `password`, `real_name`, `email`, `phone`, `gender`, `status`, `role`)
VALUES
    ('admin', '$2a$10$BN3jm9ak9sUZigIOx/LsGeN.hoJUe.SGai3GgNOEpY1N08IoZN3pC', '管理员', 'admin@example.com', '13800000001', 1, 1, 'ROLE_ADMIN'),
    ('zhangsan', '$2a$10$BN3jm9ak9sUZigIOx/LsGeN.hoJUe.SGai3GgNOEpY1N08IoZN3pC', '张三', 'zhangsan@example.com', '13800000002', 1, 1, 'ROLE_USER'),
    ('lisi', '$2a$10$BN3jm9ak9sUZigIOx/LsGeN.hoJUe.SGai3GgNOEpY1N08IoZN3pC', '李四', 'lisi@example.com', '13800000003', 1, 1, 'ROLE_USER'),
    ('wangwu', '$2a$10$BN3jm9ak9sUZigIOx/LsGeN.hoJUe.SGai3GgNOEpY1N08IoZN3pC', '王五', 'wangwu@example.com', '13800000004', 2, 1, 'ROLE_USER'),
    ('zhaoliu', '$2a$10$BN3jm9ak9sUZigIOx/LsGeN.hoJUe.SGai3GgNOEpY1N08IoZN3pC', '赵六', 'zhaoliu@example.com', '13800000005', 1, 0, 'ROLE_USER');
