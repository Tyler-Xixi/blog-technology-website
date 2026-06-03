-- 创建分类表
CREATE TABLE IF NOT EXISTS `article_categories` (
  `id` INT UNSIGNED NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(50) NOT NULL COMMENT '分类名称',
  `slug` VARCHAR(50) NOT NULL COMMENT 'URL标识',
  `description` VARCHAR(200) DEFAULT NULL COMMENT '分类描述',
  `sort_order` INT UNSIGNED DEFAULT '0' COMMENT '排序顺序',
  `created_at` TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_name` (`name`),
  UNIQUE KEY `uk_slug` (`slug`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='文章分类表';

-- 创建标签表
CREATE TABLE IF NOT EXISTS `tags` (
  `id` INT UNSIGNED NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(50) NOT NULL COMMENT '标签名称',
  `slug` VARCHAR(50) NOT NULL COMMENT 'URL标识',
  `description` VARCHAR(200) DEFAULT NULL COMMENT '标签描述',
  `count` INT UNSIGNED DEFAULT '0' COMMENT '使用次数',
  `created_at` TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_name` (`name`),
  UNIQUE KEY `uk_slug` (`slug`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='标签表';

-- 修改文章表（如果需要）
-- 注意：如果articles表已存在，可能需要使用ALTER TABLE语句来修改
ALTER TABLE `articles` ADD COLUMN IF NOT EXISTS `summary` VARCHAR(300) DEFAULT NULL COMMENT '摘要';
ALTER TABLE `articles` ADD COLUMN IF NOT EXISTS `cover_image` VARCHAR(500) DEFAULT NULL COMMENT '封面图';
ALTER TABLE `articles` ADD COLUMN IF NOT EXISTS `is_original` TINYINT(1) DEFAULT '0' COMMENT '是否原创';

-- 创建文章标签关联表
CREATE TABLE IF NOT EXISTS `article_tags` (
  `id` INT UNSIGNED NOT NULL AUTO_INCREMENT,
  `article_id` INT UNSIGNED NOT NULL COMMENT '文章ID',
  `tag_id` INT UNSIGNED NOT NULL COMMENT '标签ID',
  `created_at` TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_article_tag` (`article_id`,`tag_id`),
  KEY `idx_article_id` (`article_id`),
  KEY `idx_tag_id` (`tag_id`),
  CONSTRAINT `fk_article_tags_article` FOREIGN KEY (`article_id`) REFERENCES `articles` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_article_tags_tag` FOREIGN KEY (`tag_id`) REFERENCES `tags` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='文章标签关联表';

-- 创建评论表
CREATE TABLE IF NOT EXISTS `article_comments` (
  `id` INT UNSIGNED NOT NULL AUTO_INCREMENT,
  `article_id` INT UNSIGNED NOT NULL COMMENT '文章ID',
  `user_id` INT UNSIGNED NOT NULL COMMENT '用户ID',
  `content` TEXT NOT NULL COMMENT '评论内容',
  `parent_id` INT UNSIGNED DEFAULT NULL COMMENT '父评论ID（用于回复）',
  `likes` INT UNSIGNED DEFAULT '0' COMMENT '点赞数',
  `status` TINYINT DEFAULT '0' COMMENT '0待审核 1通过 2拒绝',
  `created_at` TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_article_id` (`article_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_parent_id` (`parent_id`),
  KEY `idx_status_created` (`status`,`created_at`),
  CONSTRAINT `fk_article_comments_article` FOREIGN KEY (`article_id`) REFERENCES `articles` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_article_comments_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='文章评论表';

-- 创建点赞表
CREATE TABLE IF NOT EXISTS `article_likes` (
  `id` INT UNSIGNED NOT NULL AUTO_INCREMENT,
  `article_id` INT UNSIGNED NOT NULL COMMENT '文章ID',
  `user_id` INT UNSIGNED NOT NULL COMMENT '用户ID',
  `created_at` TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_article_user` (`article_id`,`user_id`),
  KEY `idx_article_id` (`article_id`),
  KEY `idx_user_id` (`user_id`),
  CONSTRAINT `fk_article_likes_article` FOREIGN KEY (`article_id`) REFERENCES `articles` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_article_likes_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='文章点赞表';

-- 创建浏览记录表CREATE TABLE IF NOT EXISTS `article_views` (
  `id` INT UNSIGNED NOT NULL AUTO_INCREMENT,
  `article_id` INT UNSIGNED NOT NULL COMMENT '文章ID',
  `user_id` INT UNSIGNED DEFAULT NULL COMMENT '用户ID（未登录则为NULL）',
  `ip` VARCHAR(50) DEFAULT NULL COMMENT '访问IP',
  `user_agent` VARCHAR(255) DEFAULT NULL COMMENT '用户代理',
  `created_at` TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_article_id` (`article_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_created_at` (`created_at`),
  CONSTRAINT `fk_article_views_article` FOREIGN KEY (`article_id`) REFERENCES `articles` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_article_views_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='文章浏览记录表';

-- 插入默认分类数据
INSERT IGNORE INTO `article_categories` (`name`, `slug`, `description`, `sort_order`) VALUES
('全部', 'all', '所有文章', 0),
('前端', 'frontend', '前端开发相关文章', 1),
('后端', 'backend', '后端开发相关文章', 2),
('移动开发', 'mobile', '移动应用开发相关文章', 3),
('编程语言', 'programming', '编程语言相关文章', 4),
('Java', 'java', 'Java技术相关文章', 5),
('Python', 'python', 'Python技术相关文章', 6),
('人工智能', 'ai', '人工智能相关文章', 7),
('AIGC', 'aigc', '生成式AI相关文章', 8),
('大数据', 'bigdata', '大数据相关文章', 9),
('数据库', 'database', '数据库相关文章', 10),
('数据结构与算法', 'algorithm', '数据结构与算法相关文章', 11),
('音视频', 'audio-video', '音视频处理相关文章', 12),
('云原生', 'cloud-native', '云原生相关文章', 13),
('云平台', 'cloud-platform', '云平台相关文章', 14),
('前沿技术', 'cutting-edge', '前沿技术相关文章', 15),
('开源', 'open-source', '开源项目相关文章', 16),
('小程序', 'mini-program', '小程序开发相关文章', 17),
('运维', 'devops', '运维相关文章', 18),
('服务器', 'server', '服务器相关文章', 19),
('硬件开发', 'hardware', '硬件开发相关文章', 20),
('嵌入式', 'embedded', '嵌入式开发相关文章', 21),
('软件工程', 'software-engineering', '软件工程相关文章', 22),
('测试', 'testing', '软件测试相关文章', 23),
('网络空间安全', 'cybersecurity', '网络安全相关文章', 24),
('网络与通信', 'networking', '网络与通信相关文章', 25),
('用户体验设计', 'ux-design', '用户体验设计相关文章', 26),
('学习和成长', 'learning', '学习方法与个人成长相关文章', 27),
('搜索', 'search', '搜索引擎相关文章', 28),
('开发工具', 'tools', '开发工具相关文章', 29),
('游戏', 'game', '游戏开发相关文章', 30),
('HarmonyOS', 'harmonyos', '鸿蒙系统相关文章', 31),
('区块链', 'blockchain', '区块链相关文章', 32),
('数学', 'mathematics', '数学相关文章', 33),
('3C硬件', '3c-hardware', '3C硬件相关文章', 34);