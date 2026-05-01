create database `spring_boot` DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;
  USE spring_boot;
CREATE TABLE IF NOT EXISTS users (username VARCHAR(255) NOT NULL PRIMARY KEY, password VARCHAR(255) NOT NULL, role VARCHAR(255) NOT NULL, is_paid TINYINT(1) DEFAULT 0) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO users (username, password, role, is_paid) VALUES 
('demo', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', 'ROLE_USER', 1),
('user', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', 'ROLE_USER', 0);

CREATE TABLE IF NOT EXISTS chat_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(255) NOT NULL,
    session_id VARCHAR(255),
    role VARCHAR(50) NOT NULL,
    content TEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS courses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    image_url VARCHAR(500),
    video_url VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS chapters (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    course_id BIGINT NOT NULL,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    sort_order INT DEFAULT 0,
    INDEX idx_course_id (course_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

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

CREATE TABLE IF NOT EXISTS community_posts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(255) NOT NULL,
    title VARCHAR(500) NOT NULL,
    content TEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    view_count INT DEFAULT 0,
    comment_count INT DEFAULT 0,
    source_session_id VARCHAR(255),
    INDEX idx_username (username),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS comments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    post_id BIGINT NOT NULL,
    username VARCHAR(255) NOT NULL,
    content TEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_post_id (post_id),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO chat_history (username, session_id, role, content) VALUES 
('demo', 'session-test-001', 'user', '什么是 Spring Boot？'),
('demo', 'session-test-001', 'assistant', 'Spring Boot 是一个用于简化 Spring 应用开发的框架。它采用"约定优于配置"的理念，让开发者能够快速搭建生产级别的 Spring 应用。

主要特点：

1. 自动配置：根据类路径自动配置 Spring 应用
2. 起步依赖：简化依赖管理，只需添加 starter 依赖
3. 内嵌服务器：无需部署 WAR 文件，内嵌 Tomcat/Jetty
4. 生产就绪：提供健康检查、指标监控等功能

Spring Boot 让开发者专注于业务逻辑，而不是配置文件。'),
('demo', 'session-test-001', 'user', 'Spring Boot 和 Spring MVC 有什么区别？'),
('demo', 'session-test-001', 'assistant', '这是一个很好的问题！让我解释一下：

Spring MVC：
- 是 Spring 框架的一个模块
- 专注于 Web 开发（MVC 架构）
- 需要配置 DispatcherServlet、视图解析器等
- 通常需要部署到外部 Tomcat

Spring Boot：
- 是一个快速开发框架
- 包含 Spring MVC（作为默认 Web 框架）
- 自动配置，无需大量 XML 配置
- 内嵌 Tomcat，直接运行 JAR 包
- 提供生产级特性（健康检查、指标等）

简单理解：Spring Boot 就像一个"开箱即用"的工具箱，里面已经包含了 Spring MVC 以及其他常用组件，并且已经帮你配置好了。你只需要关注业务逻辑即可。'),

('demo', 'session-test-002', 'user', '如何在 Spring Boot 中使用 Thymeleaf？'),
('demo', 'session-test-002', 'assistant', '在 Spring Boot 中使用 Thymeleaf 非常简单！

步骤 1：添加依赖

在 pom.xml 中添加 spring-boot-starter-thymeleaf 依赖。

步骤 2：创建 Controller

创建一个带有 @Controller 注解的类，使用 @GetMapping 映射 URL，通过 Model 传递数据到视图。

步骤 3：创建模板

在 src/main/resources/templates/ 目录下创建 HTML 文件，使用 Thymeleaf 命名空间和表达式。

Thymeleaf 优势：
- 自然模板：在浏览器中直接打开也能正常显示
- 强大的表达式语言：支持变量、选择、消息、链接、片段表达式
- 完美集成 Spring：支持 Spring Security、表单绑定等
- 布局支持：通过 Layout Dialect 实现页面布局复用'),

('demo', 'session-test-003', 'user', 'Spring Boot 中的事务管理是怎样的？'),
('demo', 'session-test-003', 'assistant', 'Spring Boot 提供了强大的声明式事务管理，使用 @Transactional 注解即可。

基本用法：

在 Service 层的方法上添加 @Transactional 注解。当方法被调用时，Spring 会自动管理事务。

工作原理：

当方法被 @Transactional 标记时：
1. Spring 会在方法执行前开启事务
2. 如果方法执行成功，提交事务
3. 如果方法抛出运行时异常，事务回滚

注意事项：

- @Transactional 只对 public 方法生效
- 同一个类中调用 @Transactional 方法，事务不会生效
- 默认只对 RuntimeException 和 Error 回滚
- 如果需要检查型异常也回滚，使用 @Transactional(rollbackFor = Exception.class)');

INSERT INTO community_posts (username, title, content, view_count, comment_count) VALUES 
('demo', 'Spring Boot 入门：如何快速创建第一个应用', 'Spring Boot 是一个用于简化 Spring 应用开发的框架。它采用约定优于配置的理念，让开发者能够快速搭建生产级别的 Spring 应用。

快速开始：

1. 访问 Spring Initializr 网站
2. 选择项目配置（Maven/Gradle、Java版本）
3. 添加依赖（Web、JPA等）
4. 生成并下载项目
5. 导入到IDE中开始开发

核心特性：

- 自动配置：根据类路径自动配置Spring应用
- 起步依赖：简化依赖管理
- 内嵌服务器：无需部署WAR文件
- 生产就绪：提供健康检查、指标监控等功能', 156, 3),
('demo', '深入理解 Spring Boot 自动配置原理', 'Spring Boot 的自动配置是通过 @EnableAutoConfiguration 注解实现的。让我们深入了解其工作原理。

自动配置的核心：

1. @EnableAutoConfiguration：启用自动配置
2. AutoConfigurationImportSelector：选择需要自动配置的类
3. spring.factories：定义自动配置类的位置

工作流程：

1. Spring Boot 启动时加载 META-INF/spring.factories
2. 读取其中的 EnableAutoConfiguration 配置
3. 根据条件注解（@Conditional）判断是否需要配置
4. 自动配置相关的Bean

常用条件注解：

- @ConditionalOnClass：类存在时生效
- @ConditionalOnMissingBean：Bean不存在时生效
- @ConditionalOnProperty：配置属性存在时生效
- @ConditionalOnWebApplication：Web应用时生效', 98, 2),
('demo', 'Spring Boot 中 Thymeleaf 模板的最佳实践', 'Thymeleaf 是 Spring Boot 推荐的模板引擎，它具有自然模板的特性，让模板在浏览器中也能正常显示。

基本用法：

使用 th:text 属性来动态显示内容。

常用表达式：

- 变量表达式
- 选择表达式
- 消息表达式
- 链接表达式
- 片段表达式

最佳实践：

1. 使用布局 dialect 进行页面布局管理
2. 合理使用 fragments 复用代码
3. 注意 thymeleaf 的缓存策略
4. 结合 Spring Security 进行权限控制', 75, 1),
('demo', 'Spring Boot 数据访问：JPA vs MyBatis 对比', '在 Spring Boot 中进行数据访问，常用的两种方式是 Spring Data JPA 和 MyBatis。让我们对比一下它们的优缺点。

Spring Data JPA：

优点：
- 开发效率高，无需编写SQL
- 方法命名查询，符合约定
- 自带分页、排序等功能
- 与Spring生态完美集成

缺点：
- 复杂查询不够灵活
- 性能调优相对困难
- 学习曲线较陡

MyBatis：

优点：
- SQL完全可控，灵活性高
- 性能调优方便
- 学习曲线平缓
- 适合复杂查询场景

缺点：
- 需要编写大量SQL
- 开发效率相对较低
- 需要手动处理映射

如何选择：

- 简单CRUD、快速开发：选择 JPA
- 复杂查询、性能敏感：选择 MyBatis
- 大型项目：可以两者结合使用', 120, 4),
('demo', 'Spring Boot 事务管理完全指南', '事务管理是企业级应用开发中不可或缺的部分。Spring Boot 提供了强大的事务管理支持。

声明式事务：

使用 @Transactional 注解是最常用的方式。

事务属性：

1. 传播行为（Propagation）：定义事务如何传播
   - REQUIRED：默认，有事务则加入，没有则创建
   - REQUIRES_NEW：总是创建新事务
   - SUPPORTS：有事务则加入，没有则非事务执行

2. 隔离级别（Isolation）：定义事务的隔离程度
   - DEFAULT：使用数据库默认
   - READ_COMMITTED：读已提交
   - REPEATABLE_READ：可重复读
   - SERIALIZABLE：串行化

3. 超时时间（timeout）：事务超时时间
4. 只读（readOnly）：是否只读事务
5. 回滚规则（rollbackFor）：指定回滚的异常

注意事项：

- @Transactional 只能应用于 public 方法
- 同一个类中方法调用，@Transactional 不会生效
- 检查型异常默认不回滚，需要指定 rollbackFor', 89, 2);

INSERT INTO comments (post_id, username, content) VALUES 
(1, 'demo', '写得很好，对初学者很有帮助！'),
(1, 'demo', '请问 Spring Initializr 生成的项目结构是怎样的？'),
(2, 'demo', '自动配置确实很神奇，原来原理是这样的。');
