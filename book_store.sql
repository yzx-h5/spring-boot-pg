/*
 Navicat Premium Data Transfer

 Source Server         : localost
 Source Server Type    : MySQL
 Source Server Version : 80033 (8.0.33)
 Source Host           : localhost:3306
 Source Schema         : book_store

 Target Server Type    : MySQL
 Target Server Version : 80033 (8.0.33)
 File Encoding         : 65001

 Date: 12/07/2023 10:34:23
*/

CREATE DATABASE IF NOT EXISTS `book_store` CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE `book_store`;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for appendix
-- ----------------------------
DROP TABLE IF EXISTS `appendix`;
CREATE TABLE `appendix` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `file_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL,
  `file_path` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL,
  `url` varchar(255) DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `create_userId` bigint DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `update_userId` bigint DEFAULT NULL,
  `deleted` tinyint(1) DEFAULT NULL,
  `remark` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ----------------------------
-- Records of appendix
-- ----------------------------
BEGIN;
INSERT INTO `appendix` (`id`, `file_name`, `file_path`, `url`, `create_time`, `create_userId`, `update_time`, `update_userId`, `deleted`, `remark`) VALUES (1, 'Rx_Logo_S.png', '/Users/xiongwen/我的仓库/论文/图书管理/Server/book_store/file/1688717262470.png', NULL, '2023-07-07 08:07:42', NULL, NULL, NULL, 0, NULL);
INSERT INTO `appendix` (`id`, `file_name`, `file_path`, `url`, `create_time`, `create_userId`, `update_time`, `update_userId`, `deleted`, `remark`) VALUES (2, 'Rx_Logo_S.png', '/Users/xiongwen/我的仓库/论文/图书管理/Server/book_store/file/1688718356806.png', NULL, '2023-07-07 08:25:57', NULL, NULL, NULL, 0, NULL);
INSERT INTO `appendix` (`id`, `file_name`, `file_path`, `url`, `create_time`, `create_userId`, `update_time`, `update_userId`, `deleted`, `remark`) VALUES (3, 'IMG_0855.jpg', '/Users/xiongwen/我的仓库/论文/图书管理/Server/book_store/file/1688719532161.jpg', NULL, '2023-07-07 08:45:32', NULL, NULL, NULL, 0, NULL);
INSERT INTO `appendix` (`id`, `file_name`, `file_path`, `url`, `create_time`, `create_userId`, `update_time`, `update_userId`, `deleted`, `remark`) VALUES (4, 'Rx_Logo_S.png', '/Users/xiongwen/我的仓库/论文/图书管理/Server/book_store/file/1688720002546.png', NULL, '2023-07-07 08:53:23', NULL, NULL, NULL, 0, NULL);
COMMIT;

-- ----------------------------
-- Table structure for books
-- ----------------------------
DROP TABLE IF EXISTS `books`;
CREATE TABLE `books` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(255) DEFAULT NULL,
  `author` varchar(255) DEFAULT NULL,
  `type` varchar(255) DEFAULT NULL,
  `price` double DEFAULT NULL,
  `history_price` double DEFAULT NULL,
  `cover` varchar(255) DEFAULT NULL,
  `folio` varchar(255) DEFAULT NULL,
  `introduction` text,
  `stock` int DEFAULT NULL,
  `code` varchar(255) DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `create_userId` bigint DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `update_userId` bigint DEFAULT NULL,
  `deleted` tinyint(1) DEFAULT NULL,
  `remark` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ----------------------------
-- Records of books
-- ----------------------------
BEGIN;
INSERT INTO `books` (`id`, `name`, `author`, `type`, `price`, `history_price`, `cover`, `folio`, `introduction`, `stock`, `code`, `create_time`, `create_userId`, `update_time`, `update_userId`, `deleted`, `remark`) VALUES (1, '12331', '123', '2', 3, NULL, 'http://localhost:10001//file/preview/1', '32', '123', 0, '123', '2023-07-07 08:23:58', NULL, '2023-07-07 08:26:56', NULL, 0, NULL);
COMMIT;

-- ----------------------------
-- Table structure for collect
-- ----------------------------
DROP TABLE IF EXISTS `collect`;
CREATE TABLE `collect` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `uid` bigint DEFAULT NULL,
  `book_id` bigint DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `create_userId` bigint DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `update_userId` bigint DEFAULT NULL,
  `deleted` tinyint(1) DEFAULT NULL,
  `remark` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `bookId` (`book_id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ----------------------------
-- Records of collect
-- ----------------------------
BEGIN;
INSERT INTO `collect` (`id`, `uid`, `book_id`, `create_time`, `create_userId`, `update_time`, `update_userId`, `deleted`, `remark`) VALUES (1, 2, 1, '2023-07-07 08:51:10', NULL, '2023-07-07 08:51:17', NULL, 1, NULL);
COMMIT;

-- ----------------------------
-- Table structure for comment
-- ----------------------------
DROP TABLE IF EXISTS `comment`;
CREATE TABLE `comment` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `uid` bigint DEFAULT NULL,
  `book_id` bigint DEFAULT NULL,
  `content` text,
  `create_time` datetime DEFAULT NULL,
  `create_userId` bigint DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `update_userId` bigint DEFAULT NULL,
  `deleted` tinyint(1) DEFAULT NULL,
  `remark` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `bookId` (`book_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ----------------------------
-- Records of comment
-- ----------------------------
BEGIN;
COMMIT;

-- ----------------------------
-- Table structure for order
-- ----------------------------
DROP TABLE IF EXISTS `order`;
CREATE TABLE `order` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `order_no` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL,
  `book_id` bigint DEFAULT NULL,
  `uid` bigint DEFAULT NULL,
  `order_status` int DEFAULT NULL,
  `payment` double DEFAULT NULL,
  `order_number` int DEFAULT NULL,
  `nickname` varchar(255) DEFAULT NULL,
  `address` varchar(255) DEFAULT NULL,
  `phone` varchar(255) DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `create_userId` bigint DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `update_userId` bigint DEFAULT NULL,
  `deleted` tinyint(1) DEFAULT NULL,
  `remark` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `bookId` (`book_id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ----------------------------
-- Records of order
-- ----------------------------
BEGIN;
INSERT INTO `order` (`id`, `order_no`, `book_id`, `uid`, `order_status`, `payment`, `order_number`, `nickname`, `address`, `phone`, `create_time`, `create_userId`, `update_time`, `update_userId`, `deleted`, `remark`) VALUES (1, 'ZQSW-DD1688719657913', 1, 2, 1, 3, 1, '123', '内蒙古自治区赤峰市松山区', '18377362122', '2023-07-07 08:47:37', NULL, '2023-07-07 08:47:38', NULL, 0, NULL);
COMMIT;

-- ----------------------------
-- Table structure for shopping_cart
-- ----------------------------
DROP TABLE IF EXISTS `shopping_cart`;
CREATE TABLE `shopping_cart` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `uid` bigint DEFAULT NULL,
  `book_id` bigint DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `create_userId` bigint DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `update_userId` bigint DEFAULT NULL,
  `deleted` tinyint(1) DEFAULT NULL,
  `remark` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `bookId` (`book_id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ----------------------------
-- Records of shopping_cart
-- ----------------------------
BEGIN;
INSERT INTO `shopping_cart` (`id`, `uid`, `book_id`, `create_time`, `create_userId`, `update_time`, `update_userId`, `deleted`, `remark`) VALUES (1, 2, 1, '2023-07-07 08:46:57', NULL, NULL, NULL, 1, NULL);
COMMIT;

-- ----------------------------
-- Table structure for store
-- ----------------------------
DROP TABLE IF EXISTS `store`;
CREATE TABLE `store` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(255) DEFAULT NULL,
  `userId` bigint DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `create_userId` bigint DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `update_userId` bigint DEFAULT NULL,
  `deleted` tinyint(1) DEFAULT NULL,
  `remark` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ----------------------------
-- Records of store
-- ----------------------------
BEGIN;
COMMIT;

-- ----------------------------
-- Table structure for user
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `identity` varchar(255) DEFAULT NULL,
  `username` varchar(255) DEFAULT NULL,
  `password` varchar(255) DEFAULT NULL,
  `nickname` varchar(255) DEFAULT NULL,
  `pic` varchar(255) DEFAULT NULL,
  `phone` varchar(255) DEFAULT NULL,
  `email` varchar(255) DEFAULT NULL,
  `address` varchar(255) DEFAULT NULL,
  `sex` varchar(255) DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `create_userId` bigint DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `update_userId` bigint DEFAULT NULL,
  `deleted` tinyint(1) DEFAULT NULL,
  `remark` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ----------------------------
-- Records of user
-- ----------------------------
BEGIN;
INSERT INTO `user` (`id`, `identity`, `username`, `password`, `nickname`, `pic`, `phone`, `email`, `address`, `sex`, `create_time`, `create_userId`, `update_time`, `update_userId`, `deleted`, `remark`) VALUES (1, 'admin', 'admin', '123456', 'admin', '4', '18377362120', '1231@qq.com', '天津市天津市河东区', '0', '2023-07-07 07:49:35', NULL, '2023-07-07 08:53:24', NULL, 0, 'daasdd ');
INSERT INTO `user` (`id`, `identity`, `username`, `password`, `nickname`, `pic`, `phone`, `email`, `address`, `sex`, `create_time`, `create_userId`, `update_time`, `update_userId`, `deleted`, `remark`) VALUES (2, 'user', '111', '111', '111', NULL, NULL, NULL, NULL, NULL, '2023-07-07 08:46:44', NULL, NULL, NULL, 0, NULL);
COMMIT;

-- ----------------------------
-- Table structure for wallet
-- ----------------------------
DROP TABLE IF EXISTS `wallet`;
CREATE TABLE `wallet` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `uid` bigint DEFAULT NULL,
  `amount` double DEFAULT NULL,
  `creat_time` datetime DEFAULT NULL,
  `create_userId` bigint DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `update_userId` bigint DEFAULT NULL,
  `deleted` tinyint(1) DEFAULT NULL,
  `remark` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ----------------------------
-- Records of wallet
-- ----------------------------
BEGIN;
COMMIT;

SET FOREIGN_KEY_CHECKS = 1;
