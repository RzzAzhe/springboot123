create database `spring_boot` DEFAULT CHARACTER SET utf8
  DEFAULT COLLATE utf8_general_ci;
  USE spring_boot;
CREATE TABLE IF NOT EXISTS users (username VARCHAR(255) NOT NULL PRIMARY KEY, password VARCHAR(255) NOT NULL, role VARCHAR(255) NOT NULL, is_paid TINYINT(1) DEFAULT 0);

CREATE TABLE IF NOT EXISTS chat_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL,
    content TEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (username) REFERENCES users(username) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE IF NOT EXISTS courses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    image_url VARCHAR(500),
    video_url VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

CREATE TABLE IF NOT EXISTS chapters (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    course_id BIGINT NOT NULL,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    sort_order INT DEFAULT 0,
    FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE,
    INDEX idx_course_id (course_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

INSERT INTO courses (name, description, image_url, video_url) VALUES 
('Spring Boot 入门教程', '从零开始学习 Spring Boot，掌握核心概念和基本用法', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Spring%20Boot%20course%20logo%20modern%20tech%20design&image_size=square', 'https://example.com/video1.mp4'),
('Spring Boot Web开发', '深入学习 Spring Boot Web 开发，包括 RESTful API、视图模板等', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Web%20development%20course%20logo%20blue%20theme&image_size=square', 'https://example.com/video2.mp4'),
('Spring Boot 数据访问', '学习 Spring Boot 数据库操作，包括 JPA、MyBatis、事务管理等', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Database%20course%20logo%20green%20theme&image_size=square', 'https://example.com/video3.mp4');

INSERT INTO chapters (course_id, name, description, sort_order) VALUES 
(1, 'Spring Boot 简介', '了解 Spring Boot 的历史、特性和优势', 1),
(1, '快速开始', '创建第一个 Spring Boot 应用程序', 2),
(1, '配置详解', '深入理解 Spring Boot 配置机制', 3),
(2, 'Web MVC 基础', '学习 Spring MVC 的核心概念', 1),
(2, 'RESTful API', '构建 RESTful 风格的 Web 服务', 2),
(2, 'Thymeleaf 模板', '使用 Thymeleaf 构建动态页面', 3),
(3, 'JPA 入门', '学习 Spring Data JPA 基本用法', 1),
(3, 'MyBatis 集成', '在 Spring Boot 中使用 MyBatis', 2),
(3, '事务管理', '理解和使用 Spring 事务管理', 3);
