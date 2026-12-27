-- 博客课堂实践：创建所需数据库及表，保留现有数据。
SET NAMES utf8mb4;
CREATE DATABASE IF NOT EXISTS blogsystem DEFAULT CHARACTER SET utf8mb4;
USE blogsystem;

CREATE TABLE IF NOT EXISTS user (
    userId INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(64) NOT NULL UNIQUE,
    password VARCHAR(128) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS user_profile (
    userId INT NOT NULL PRIMARY KEY,
    bio VARCHAR(500) NOT NULL DEFAULT '',
    birthday DATE DEFAULT NULL,
    avatar MEDIUMBLOB DEFAULT NULL,
    FOREIGN KEY (userId) REFERENCES user(userId) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS blog (
    blogId INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    content TEXT NOT NULL,
    userId INT NOT NULL,
    postTime TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (userId) REFERENCES user(userId)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS blog_comment (
    commentId INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    blogId INT NOT NULL,
    userId INT NOT NULL,
    content VARCHAR(500) NOT NULL,
    postTime TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (blogId) REFERENCES blog(blogId) ON DELETE CASCADE,
    FOREIGN KEY (userId) REFERENCES user(userId)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 课堂测试账号，密码是演示值，仅用于本地实验。
INSERT IGNORE INTO user(username,password) VALUES ('student','blogdemo2026'),('classmate','blogdemo2026');
INSERT INTO blog(title,content,userId)
SELECT '我的第一篇博客','这是博客管理系统的一篇示例文章，可以在文章列表查看，也可以打开详情。',userId
FROM user WHERE username='student' AND NOT EXISTS (SELECT 1 FROM blog WHERE title='我的第一篇博客');
INSERT INTO blog(title,content,userId)
SELECT '学习记录','记录今天的 Web 课程学习内容。',userId
FROM user WHERE username='classmate' AND NOT EXISTS (SELECT 1 FROM blog WHERE title='学习记录');
