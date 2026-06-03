-- MySQL dump 10.13  Distrib 8.0.43, for Win64 (x86_64)
--
-- Host: localhost    Database: blogplatform
-- ------------------------------------------------------
-- Server version	8.0.43

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `article_categories`
--

DROP TABLE IF EXISTS `article_categories`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `article_categories` (
  `id` int NOT NULL AUTO_INCREMENT,
  `description` varchar(200) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `name` varchar(50) COLLATE utf8mb4_general_ci NOT NULL,
  `slug` varchar(50) COLLATE utf8mb4_general_ci NOT NULL,
  `sort_order` int unsigned DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK_t8o6pivur7nn124jehx7cygw5` (`name`),
  UNIQUE KEY `UK_oul14ho7bctbefv8jywp5v3i2` (`slug`)
) ENGINE=InnoDB AUTO_INCREMENT=37 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `article_categories`
--

LOCK TABLES `article_categories` WRITE;
/*!40000 ALTER TABLE `article_categories` DISABLE KEYS */;
INSERT INTO `article_categories` VALUES (2,'分类：后端','后端','category-698529',1),(3,'分类：前端','前端','category-684610',2),(4,'分类：移动开发','移动开发','category-951393694',3),(5,'分类：编程语言','编程语言','category-1000390696',4),(6,'分类：Java','Java','java',5),(7,'分类：Python','Python','python',6),(8,'分类：人工智能','人工智能','category-624353646',7),(9,'分类：AIGC','AIGC','aigc',8),(10,'分类：大数据','大数据','category-22763365',9),(11,'分类：数据库','数据库','category-25768533',10),(12,'分类：数据结构与算法','数据结构与算法','category-788094787',11),(13,'分类：技术资讯','技术资讯','category-38514366',12),(14,'分类：云原生','云原生','category-20022193',13),(15,'分类：云平台','云平台','category-20099630',14),(16,'分类：前沿技术','前沿技术','category-655227969',15),(17,'分类：开源','开源','category-782224',16),(18,'分类：小程序','小程序','category-23640627',17),(19,'分类：运维','运维','category-1173796',18),(20,'分类：服务器','服务器','category-26030004',19),(21,'分类：硬件开发','硬件开发','category-938597979',20),(22,'分类：嵌入式','嵌入式','category-23622806',21),(23,'分类：微软件技术','微软件技术','category-2034950908',22),(24,'分类：软件工程','软件工程','category-1114097773',23),(25,'分类：测试','测试','category-903146',24),(26,'分类：网络空间安全','网络空间安全','category-2001217380',25),(27,'分类：网络与通信','网络与通信','category-1023408138',26),(28,'分类：用户体验设计','用户体验设计','category-2041421195',27),(29,'分类：学习和成长','学习和成长','category-753050881',28),(30,'分类：搜索','搜索','category-826502',29),(31,'分类：开发工具','开发工具','category-745903299',30),(32,'分类：游戏','游戏','category-899799',31),(33,'分类：HarmonyOS','HarmonyOS','harmonyos',32),(34,'分类：区块链','区块链','category-21206337',33),(35,'分类：数学','数学','category-828406',34),(36,'分类：3C硬件','3C硬件','3c',35);
/*!40000 ALTER TABLE `article_categories` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `article_comments`
--

DROP TABLE IF EXISTS `article_comments`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `article_comments` (
  `id` int NOT NULL AUTO_INCREMENT,
  `article_id` int NOT NULL,
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `likes` int unsigned DEFAULT '0',
  `parent_id` int DEFAULT NULL,
  `status` int DEFAULT '0',
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `user_id` int NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=112 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `article_comments`
--

LOCK TABLES `article_comments` WRITE;
/*!40000 ALTER TABLE `article_comments` DISABLE KEYS */;
INSERT INTO `article_comments` VALUES (111,77,'评论','2026-03-05 01:52:41',1,NULL,1,NULL,35);
/*!40000 ALTER TABLE `article_comments` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `article_likes`
--

DROP TABLE IF EXISTS `article_likes`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `article_likes` (
  `id` int NOT NULL AUTO_INCREMENT,
  `article_id` int NOT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `user_id` int NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=60 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `article_likes`
--

LOCK TABLES `article_likes` WRITE;
/*!40000 ALTER TABLE `article_likes` DISABLE KEYS */;
/*!40000 ALTER TABLE `article_likes` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `article_logs`
--

DROP TABLE IF EXISTS `article_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `article_logs` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint DEFAULT NULL,
  `operation_type` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '操作类型',
  `operation_description` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '操作描述',
  `resource_id` int DEFAULT NULL COMMENT '关联资源ID',
  `resource_type` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '资源类型',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `extra_info` json DEFAULT NULL COMMENT '额外信息JSON格式',
  `action_description` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `action_type` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `article_id` int DEFAULT NULL,
  `article_title` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `username` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_operation_type` (`operation_type`),
  KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB AUTO_INCREMENT=215 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `article_logs`
--

LOCK TABLES `article_logs` WRITE;
/*!40000 ALTER TABLE `article_logs` DISABLE KEYS */;
INSERT INTO `article_logs` VALUES (153,35,'CREATE',NULL,89,'ARTICLE','2026-03-19 01:46:18',NULL,'创建了新文章','CREATE',89,'文章测试1','root'),(154,35,'PASSED',NULL,89,'ARTICLE','2026-03-19 01:55:35',NULL,'审核通过了文章','PASSED',89,'文章测试1','root'),(155,35,'FILE_UPLOAD',NULL,72,'FILE','2026-03-19 01:59:47',NULL,'上传了文件','FILE_UPLOAD',NULL,'文件测试','root'),(156,35,'FILE_UPLOAD',NULL,73,'FILE','2026-03-19 02:03:07',NULL,'上传了文件','FILE_UPLOAD',NULL,'cews','root'),(157,35,'PUBLIC',NULL,73,'FILE','2026-03-19 02:03:14',NULL,'公开了文件','PUBLIC',NULL,'cews','root'),(158,35,'FILE_UPLOAD',NULL,74,'FILE','2026-03-19 02:03:50',NULL,'上传了文件','FILE_UPLOAD',NULL,'d1d1','root'),(159,35,'PUBLIC',NULL,74,'FILE','2026-03-19 02:04:09',NULL,'公开了文件','PUBLIC',NULL,'d1d1','root'),(160,35,'CREATE',NULL,90,'ARTICLE','2026-03-22 14:31:59',NULL,'创建了新文章','CREATE',90,'ces1','root'),(161,35,'CREATE',NULL,91,'ARTICLE','2026-03-22 14:32:10',NULL,'创建了新文章','CREATE',91,'sada','root'),(162,35,'CREATE',NULL,92,'ARTICLE','2026-03-22 14:32:20',NULL,'创建了新文章','CREATE',92,'adsas','root'),(163,35,'CREATE',NULL,93,'ARTICLE','2026-03-22 14:32:30',NULL,'创建了新文章','CREATE',93,'asdas','root'),(164,35,'CREATE',NULL,94,'ARTICLE','2026-03-22 14:32:41',NULL,'创建了新文章','CREATE',94,'123','root'),(165,35,'CREATE',NULL,95,'ARTICLE','2026-03-22 14:33:15',NULL,'创建了新文章','CREATE',95,'2131','root'),(166,35,'CREATE',NULL,96,'ARTICLE','2026-03-22 14:33:25',NULL,'创建了新文章','CREATE',96,'213','root'),(167,35,'CREATE',NULL,97,'ARTICLE','2026-03-22 14:33:33',NULL,'创建了新文章','CREATE',97,'213213','root'),(168,35,'CREATE',NULL,98,'ARTICLE','2026-03-22 14:33:43',NULL,'创建了新文章','CREATE',98,'123','root'),(169,35,'CREATE',NULL,99,'ARTICLE','2026-03-22 14:34:05',NULL,'创建了新文章','CREATE',99,'1221','root'),(170,35,'DELETE',NULL,99,'ARTICLE','2026-03-22 14:48:11',NULL,'删除了文章','DELETE',99,'1221','root'),(171,35,'DELETE',NULL,89,'ARTICLE','2026-03-22 14:48:51',NULL,'删除了文章','DELETE',89,'文章测试1','root'),(172,35,'DELETE',NULL,90,'ARTICLE','2026-03-22 14:48:52',NULL,'删除了文章','DELETE',90,'ces1','root'),(173,35,'CREATE',NULL,100,'ARTICLE','2026-03-22 14:49:32',NULL,'创建了新文章','CREATE',100,'a\'s\'d','root'),(174,35,'CREATE',NULL,101,'ARTICLE','2026-03-22 14:49:40',NULL,'创建了新文章','CREATE',101,'d','root'),(175,35,'CREATE',NULL,102,'ARTICLE','2026-03-22 14:54:51',NULL,'创建了新文章','CREATE',102,'asd','root'),(176,35,'PASSED',NULL,102,'ARTICLE','2026-03-23 04:05:46',NULL,'审核通过了文章','PASSED',102,'asd','root'),(177,35,'PASSED',NULL,101,'ARTICLE','2026-03-23 04:05:49',NULL,'审核通过了文章','PASSED',101,'d','root'),(178,35,'PASSED',NULL,100,'ARTICLE','2026-03-23 04:05:55',NULL,'审核通过了文章','PASSED',100,'a\'s\'d','root'),(179,35,'FILE_UPLOAD',NULL,75,'FILE','2026-03-23 04:06:11',NULL,'上传了文件','FILE_UPLOAD',NULL,'十大','root'),(180,35,'DELETE',NULL,98,'ARTICLE','2026-03-23 04:30:19',NULL,'删除了文章','DELETE',98,'123','root'),(181,35,'PASSED',NULL,97,'ARTICLE','2026-03-23 05:08:10',NULL,'审核通过了文章','PASSED',97,'213213','root'),(182,35,'PASSED',NULL,96,'ARTICLE','2026-03-25 03:58:38',NULL,'审核通过了文章','PASSED',96,'213','root'),(183,35,'PASSED',NULL,95,'ARTICLE','2026-03-25 03:58:40',NULL,'审核通过了文章','PASSED',95,'2131','root'),(184,35,'PASSED',NULL,94,'ARTICLE','2026-03-25 03:58:42',NULL,'审核通过了文章','PASSED',94,'123','root'),(185,35,'DELETE',NULL,94,'ARTICLE','2026-03-25 04:07:02',NULL,'删除了文章','DELETE',94,'123','root'),(186,35,'DELETE',NULL,95,'ARTICLE','2026-03-25 04:07:04',NULL,'删除了文章','DELETE',95,'2131','root'),(187,35,'DELETE',NULL,102,'ARTICLE','2026-03-25 04:07:07',NULL,'删除了文章','DELETE',102,'asd','root'),(188,35,'DELETE',NULL,101,'ARTICLE','2026-03-25 04:07:08',NULL,'删除了文章','DELETE',101,'d','root'),(189,35,'DELETE',NULL,100,'ARTICLE','2026-03-25 04:07:10',NULL,'删除了文章','DELETE',100,'a\'s\'d','root'),(190,35,'DELETE',NULL,97,'ARTICLE','2026-03-25 04:07:11',NULL,'删除了文章','DELETE',97,'213213','root'),(191,35,'DELETE',NULL,96,'ARTICLE','2026-03-25 04:07:13',NULL,'删除了文章','DELETE',96,'213','root'),(192,35,'DELETE',NULL,93,'ARTICLE','2026-03-25 04:07:15',NULL,'删除了文章','DELETE',93,'asdas','root'),(193,35,'DELETE',NULL,92,'ARTICLE','2026-03-25 04:07:16',NULL,'删除了文章','DELETE',92,'adsas','root'),(194,35,'REJECTED',NULL,77,'ARTICLE','2026-03-25 05:59:03',NULL,'拒绝了文章','REJECTED',77,'ClawHub 乱象：一万个Skill，一半是垃圾，一半是毒药','root'),(195,35,'CREATE',NULL,103,'ARTICLE','2026-03-25 06:13:47',NULL,'创建了新文章','CREATE',103,'消息测试','root'),(196,35,'REJECTED',NULL,103,'ARTICLE','2026-03-25 06:17:40',NULL,'拒绝了文章，原因：与平台主题不符','REJECTED',103,'消息测试','root'),(197,35,'FILE_UPLOAD',NULL,76,'FILE','2026-03-25 06:22:20',NULL,'上传了文件','FILE_UPLOAD',NULL,'文件消息测试','root'),(198,35,'FILE_REJECTED',NULL,76,'FILE','2026-03-25 06:27:41',NULL,'拒绝了文件，原因：存在敏感信息','FILE_REJECTED',NULL,'文件消息测试','root'),(199,35,'FILE_UPLOAD',NULL,77,'FILE','2026-03-25 06:28:11',NULL,'上传了文件','FILE_UPLOAD',NULL,'测试','root'),(200,35,'FILE_REJECTED',NULL,77,'FILE','2026-03-25 06:28:31',NULL,'拒绝了文件，原因：不准上传黄色','FILE_REJECTED',NULL,'测试','root'),(201,35,'CREATE',NULL,104,'ARTICLE','2026-03-25 06:39:55',NULL,'创建了新文章','CREATE',104,'这是一个文章','root'),(202,35,'CREATE',NULL,105,'ARTICLE','2026-03-25 06:41:16',NULL,'创建了新文章','CREATE',105,'这是第二个文章','root'),(203,35,'CREATE',NULL,106,'ARTICLE','2026-03-25 06:48:46',NULL,'创建了新文章','CREATE',106,'文章','root'),(204,35,'DELETE',NULL,91,'ARTICLE','2026-03-25 06:58:55',NULL,'删除了文章','DELETE',91,'sada','root'),(205,35,'DELETE',NULL,103,'ARTICLE','2026-03-25 06:58:57',NULL,'删除了文章','DELETE',103,'消息测试','root'),(206,35,'DELETE',NULL,105,'ARTICLE','2026-03-25 06:58:59',NULL,'删除了文章','DELETE',105,'这是第二个文章','root'),(207,35,'DELETE',NULL,104,'ARTICLE','2026-03-25 06:59:01',NULL,'删除了文章','DELETE',104,'这是一个文章','root'),(208,35,'DELETE',NULL,106,'ARTICLE','2026-03-25 06:59:03',NULL,'删除了文章','DELETE',106,'文章','root'),(209,35,'CREATE',NULL,107,'ARTICLE','2026-03-31 11:06:12',NULL,'创建了新文章','CREATE',107,'1.9万行Claude Code代码引发百人联名“封杀”，Node.js核心成员请愿：项目里应禁止AI辅助开发','root'),(210,35,'CREATE',NULL,108,'ARTICLE','2026-03-31 11:12:41',NULL,'创建了新文章','CREATE',108,'具身智能中的传感器技术1——具身智能概述0','root'),(211,33,'CREATE',NULL,109,'ARTICLE','2026-03-31 11:15:09',NULL,'创建了新文章','CREATE',109,'【OFIRM基石论文•affirmed】基于 OFIRM 的信息动力学大一统推导：引力即确认梯度，熵增即未确认扩散','Tyler'),(212,33,'CREATE',NULL,110,'ARTICLE','2026-03-31 11:16:04',NULL,'创建了新文章','CREATE',110,'【OFIRM基石论文•affirmed】基于 OFIRM 的信息动力学大一统推导：引力即确认梯度，熵增即未确认扩散','Tyler'),(213,33,'DELETE',NULL,109,'ARTICLE','2026-03-31 11:16:47',NULL,'删除了文章','DELETE',109,'【OFIRM基石论文•affirmed】基于 OFIRM 的信息动力学大一统推导：引力即确认梯度，熵增即未确认扩散','Tyler'),(214,33,'CREATE',NULL,111,'ARTICLE','2026-03-31 11:20:36',NULL,'创建了新文章','CREATE',111,'2026年3月第三周 AI与科技大事盘点：NVIDIA GTC 2026 彻底统治行业，推理时代与Agentic AI全面爆发','Tyler');
/*!40000 ALTER TABLE `article_logs` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `article_tags`
--

DROP TABLE IF EXISTS `article_tags`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `article_tags` (
  `id` int NOT NULL AUTO_INCREMENT,
  `article_id` int NOT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `tag_id` int NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKr17guaxramkeyxq0f1xn3bxbw` (`tag_id`),
  KEY `FKeoil73g36agokjw6vuklqgli3` (`article_id`),
  CONSTRAINT `FKeoil73g36agokjw6vuklqgli3` FOREIGN KEY (`article_id`) REFERENCES `articles` (`id`),
  CONSTRAINT `FKr17guaxramkeyxq0f1xn3bxbw` FOREIGN KEY (`tag_id`) REFERENCES `tags` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=113 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `article_tags`
--

LOCK TABLES `article_tags` WRITE;
/*!40000 ALTER TABLE `article_tags` DISABLE KEYS */;
INSERT INTO `article_tags` VALUES (74,77,'2026-03-05 00:37:45',112);
/*!40000 ALTER TABLE `article_tags` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `articles`
--

DROP TABLE IF EXISTS `articles`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `articles` (
  `id` int NOT NULL AUTO_INCREMENT,
  `allow_comment` tinyint(1) DEFAULT '1',
  `author_id` bigint NOT NULL,
  `category_id` int DEFAULT NULL,
  `comments` int unsigned DEFAULT '0',
  `content` longtext COLLATE utf8mb4_general_ci NOT NULL,
  `cover_image` varchar(500) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `excerpt` varchar(300) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `is_original` tinyint(1) DEFAULT '0',
  `likes` int unsigned DEFAULT '0',
  `published_at` datetime(6) DEFAULT NULL,
  `slug` varchar(200) COLLATE utf8mb4_general_ci NOT NULL,
  `status` tinyint(1) DEFAULT '0',
  `tag_count` int unsigned DEFAULT '0',
  `title` varchar(200) COLLATE utf8mb4_general_ci NOT NULL,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `views` int unsigned NOT NULL DEFAULT '0',
  `is_public` tinyint(1) DEFAULT '0',
  `is_passed` tinyint DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK_sn7al9fwhgtf98rvn8nxhjt4f` (`slug`),
  KEY `FK7i4rryg7kqwyyrr08temnc71e` (`category_id`),
  CONSTRAINT `FK7i4rryg7kqwyyrr08temnc71e` FOREIGN KEY (`category_id`) REFERENCES `article_categories` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=112 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `articles`
--

LOCK TABLES `articles` WRITE;
/*!40000 ALTER TABLE `articles` DISABLE KEYS */;
INSERT INTO `articles` VALUES (77,1,35,8,1,'<p>2026年2月，1Password的产品VP Jason Meller在ClawHub上逛了一圈，发现下载量最高的Skill是一个叫\"Twitter\"的东西。看起来挺正常：有描述、有使用说明、有版本历史。<a target=\"_blank\" rel=\"noopener noreferrer nofollow\" href=\"http://但仔细看它的SKILL.md\">但仔细看它的SKILL.md</a>文件，第一行就让你安装一个\"必备依赖\"，附带一个链接。</p><p></p><p style=\"text-align: center;\"><img src=\"https://img.huxiucdn.com/article/content/26-02-27/a6d01962-4f60-49b9-ae48-8e678c52fb12.png?imageView2/2/w/1000/format/png/interlace/1/q/85\"></p><p></p><p>那个链接通向恶意基础设施。点击后，它会诱导OpenClaw执行一个命令，下载信息窃取恶意软件AMOS（Atomic macOS Stealer）。这个malware会偷走你的浏览器会话、SSH密钥、API凭证、云账户密码——所有值钱的东西。</p><p></p><p>这不是个例。安全公司Koi Security审计了2,857个Skill，发现341个是恶意的，主要来自一个名为\"ClawHavoc\"的协调攻击活动。攻击者的命名也很有针对性：\"smart-email-assistant\"、\"calendar-sync-pro\"——听起来就是你想要的东西。</p><p></p><p>OpenClaw团队反应很快。一天之内下架了可疑skills，给skills做高亮精选。现在他们要求上传者必须有满一周的GitHub账号，还跟VirusTotal合作做自动扫描。</p><p></p><p style=\"text-align: center;\"><img src=\"https://img.huxiucdn.com/article/content/26-02-27/3705b0c8-a1b3-4874-abf7-cef44b98f66f.png?imageView2/2/w/1000/format/png/interlace/1/q/85\"></p><p></p><p>但是Openclaw的安全防护刚做完，评论区又开始出现了诈骗行为。</p><p></p><p>OpenClaw被迫将评论的门槛调到了：需要GitHub账户至少注册满两周，并且必须通过GPT 5.2的验证。</p><p></p><p style=\"text-align: center;\"><img src=\"https://img.huxiucdn.com/article/content/26-02-27/e9c1faa8-20b1-4e8e-9df5-8fdedb6052b7.png?imageView2/2/w/1000/format/png/interlace/1/q/85\"></p><p></p><p>这其实并不能怪OpenClaw，这个目前最火的开源项目，实在是太火了，带进了很多不明真相的群众入圈，围绕它搞事情实在是太有利可图了。而这个开源项目的人力又比较有限，不搞你搞谁呢？</p><p></p><p>说完上面的问题，现在让我们聊聊那剩下的8,000多个「非恶意」Skill。</p><p></p><p>它们中的大部分，在做一件极其简单的事情：用AI包装已经解决得很好的问题。</p><p></p><p>ClawHub上有一堆的Weather Skill。其中最热门的是OpenClaw创始人Peter Steinberger自己的，功能是「获取天气，无需API key」。听起来不错，直到你意识到：你手机上的天气应用已经做得很好了，而且更快、不消耗token。</p><p></p><p style=\"text-align: center;\"><img src=\"https://img.huxiucdn.com/article/content/26-02-27/61c37542-6c91-4bb4-a9b4-4c80be9717af.png?imageView2/2/w/1000/format/png/interlace/1/q/85\"></p><p></p><p>还有日历。Apple Calendar Skill让你可以用自然语言添加日程。但你的iPhone、Mac、iPad自带Calendar，已经支持Siri语音输入，而且不需要把数据发给OpenAI的API。</p><p></p><p>Todo、Reminders、Notes同理。每个类别都有几十个不同的实现：有人用AppleScript桥接，有人调用API，有人直接操作SQLite数据库。它们做的事情本质上一样：在系统自带的应用外面套一层AI壳。</p><p></p><p>这就是「脱裤子放屁」的精髓：一些除了展示、没啥大用的功能，为了所谓的自动化，套了一层AI包装，就变得性感起来，其实它们只增加了延迟、成本和隐私风险。</p><p></p><p>真的，看到很多skills，我的脑子里冒出来是达文西。</p><p></p><p>好了，批判到此结束，接下来进入到正能量和小技巧环节。</p><p></p><p>以上的种种混乱都给了我似曾相识的感觉，经历过以往技术浪潮的人都知道：这种混乱是必要的。</p><p></p><p>ClawHub的开放上传机制——GitHub账号满一周就能发布——确实让恶意软件有了可乘之机。但它也让一个普通用户能在10分钟内发布自己的第一个Skill。</p><p></p><p>这就是vibe coding的民主化力量。你不需要懂软件工程，不需要通过App Store审核，不需要学Swift或Kotlin。<a target=\"_blank\" rel=\"noopener noreferrer nofollow\" href=\"http://你只需要写一个SKILL.md\">你只需要写一个SKILL.md</a>文件，把自己的最佳实践、SOP整理下，教会AI来帮你做一件具体的事，然后上传，搞定。</p><p></p><p>历史上每个技术平台都经历过这个阶段：</p><p></p><p>2008年App Store刚上线时，有「手电筒应用」——打开就是一张白色图片，照亮你的路。还有iBeer——模拟一杯啤酒，倾斜手机会冒泡。这些应用在技术上不起眼，但它们是普通人第一次参与软件开发。后面的App爆发大家也看到了。</p><p></p><p>2014年智能硬件泡沫时期，有智能筷子（声称检测地沟油）、智能水杯（提醒喝水）、智能鸡蛋托盘（告诉你哪个蛋快过期）。大部分已经消失了，但它们让更多人开始思考「什么值得智能化」。后面大疆、影石、拓竹这些公司的表现大家也看到了。</p><p></p><p>今天的ClawHub在重复这个模式。1万多个Skill里，大部分是垃圾。但垃圾是生态的肥料。</p><p></p><p>如果你想用好🦞，擦亮眼睛，根据自己的需求，选取自己需要的skills，不求多，但求精。</p><p></p><p>你想更进阶，可以去手搓skills，反正有skill-creator这种skills，再加上🦞、Claude Code这些工具，以及你本人的经验和洞察，这不是什么难事。</p><p><br></p>',NULL,NULL,'ClawHub',1,0,'2026-03-05 08:37:45.581000','clawhub-skill-1772671065568',1,1,'ClawHub 乱象：一万个Skill，一半是垃圾，一半是毒药','2026-03-25 06:59:14',15,1,1),(107,1,35,13,0,'<p>一份由 Claude Code 生成的 1.9 万行代码 PR</p><p>回看事件始末，一切要从 2026 年 1 月的一次代码提交说起。</p><p>Node.js 技术指导委员会（TSC）成员、Fastify 框架维护者 Matteo Collina，彼时 Node.js 技术指导委员会（TSC）成员、Fastify 框架维护者 Matteo Collina，为了给 Node.js 添加社区期待已久的虚拟文件系统（VFS）功能，提交了一份包含约 19,000 行代码的 PR，覆盖约 80 个文件。</p><p>为此，他还专门发布了一篇长文《为什么 Node.js 需要 VFS》，详细说明了 Node.js 在缺乏虚拟文件系统时的痛点问题，如应用打包为单一可执行文件时需附带大量额外资源、测试中无法获得与模块系统一致的内存文件系统、多租户环境中依赖易错路径校验实现隔离，以及运行时动态加载生成代码只能依赖临时文件等问题。</p><p>当前，现有方案如 memfs、unionfs 只能“打补丁”式模拟 fs，无法真正接入模块解析流程，导致 import() 等调用绕过 VFS。</p><p>在 Matteo Collina 看来，社区早已明确提出这一需求，但始终缺乏一个真正落地的实现。</p><p>在这样的背景下，他从去年圣诞节期间开始着手开发 VFS 实现，并在今年 1 月提交了这份包含 1.9 万行代码的 PR。</p><p>按理来说，这本该是件皆大欢喜的事，可他在 PR 描述里添加了一句免责声明，点燃了争议的导火索：</p><p>我使用了大量 Claude Code token 来创建此 PR。所有更改均由我本人审核。</p><p>另外，Matteo Collina 也在博客中写道：</p><p>原本只是一次假期实验，却最终变成了 PR #61478：一个面向 Node.js 的 node:vfs 模块，涵盖 66 个文件，代码量接近 14,000 行。</p><p>说实话，这么大的 PR 通常需要几个月的全职工作才能完成。而这次之所以能在假期完成，是因为我使用了 Claude Code。我让 AI 处理那些枯燥重复的部分——正是这些工作让 14,000 行的 PR 成为可能，但没人愿意手动写：实现每一个 fs 方法的不同变体（同步、回调、Promise）、接入测试覆盖、生成文档。而我专注于架构设计、API 设计，并审查每一行代码。</p><p>没有 AI，这个假期侧项目根本不可能完成——简直不会发生。</p><p>众所周知，Claude Code 是 Anthropic 推出的 AI 编程工具，拥有 200K token 的超大上下文窗口，能生成跨文件复杂逻辑甚至完成代码重构。但在 Node.js 这个运行在全球数百万服务器上的核心项目中，AI 生成代码显然触碰了许多老开发者的底线。</p><p>在很多开发者看来，问题不只是 Matteo Collina“用了 AI”，而是这份 PR 体量巨大、修改核心模块、生成方式不透明，还有代码版权归属问题。</p><p>所以在接下来的短短两个月里，这份 PR 就经历了 128 次审查尝试和 108 条评论，其庞大的体量几乎让常规的同行评审流程陷入停滞。</p><p>截至 2026 年 3 月 26 日，该 PR 仍未被合并进主分支。</p><p>从一个 PR，演变为一场“是否禁止 AI”的讨论</p><p>这场争议的升级源于 Node.js TLS 模块主要作者、前 TSC 成员 Fedor Indutny 在 GitHub 上发起的公开请愿：《致 Node.js TSC 的请愿：禁止在核心代码中使用 AI》。</p><p>短时间内，包括 YDKJS 作者 Kyle Simpson、Zig 软件基金会主席 Andrew Kelley 在内的 100 多位核心开发者纷纷签署支持。</p><p>这份请愿书指出：</p><p>Node.js 是全球数百万服务器上关键基础设施，同时支撑着开发者日常使用的命令行工具。用 AI 生成的代码稀释多年精心打磨的核心代码，违背项目使命与价值观，可能破坏公共贡献建立的声誉基石，而正是这一基石让 Node.js 拥有今天的地位和社会价值。</p><p>与此同时，此请愿书还列出了反对 AI 生成代码的三大核心理由：</p><p>伦理：主流大语言模型公司在训练过程中使用了来源不合伦理的数据，其中包括受版权保护的作品，以及不同许可证下、未注明来源的开源代码。</p><p>教育：有证据表明，大语言模型的使用会阻碍学习过程。由于开源项目经常吸纳新贡献者，如果降低代码质量门槛，可能会削弱人们对 Node.js 核心的理解，进而影响项目的长期可持续性。</p><p>此外，代码评审不仅是为了发现 bug、修复安全问题、确保代码符合项目风格和架构规范，也是帮助提交者学习成长的重要环节。然而，大语言模型本身并不会学习，这意味着评审所投入的时间无法转化为贡献者能力的提升，从而被反复“浪费”。</p><p>特权：使用大语言模型通常需要付费订阅，或投入大量硬件资源在本地运行（且输出质量往往更低）。因此，提交的生成代码应当能够被评审者复现，而不应要求他们跨越付费订阅等门槛才能验证相关结果。</p><p>观点对立，各执一词</p><p>这份请愿书一经发布，许多网友表示支持：“1.9 万行代码的人工评审压力巨大，AI 辅助可能导致 PR 数量和规模膨胀，最终压垮依赖志愿者的评审体系。”</p><p>同样持反对意见的开发者也不在少数。其中，TSC 成员 James Snell 表示：评判代码的唯一标准应该是质量，而不是开发工具。</p><p>作为当事人的 Matteo Collina，更是在博客里写了一篇长文硬核回应，其用了“压面机”理论反驳道：我祖母曾用一台叫“Nonna Papera”的压面机做意大利面——几乎每个意大利家庭都有一台。但没有人会因此说，那不是她做的面。她选择面粉、鸡蛋，决定厚度和形状，工具只是帮助她完成制作。同样，我决定架构、设计 API，并审查每一行代码，这些代码属于我。</p><p>他进一步强调：DCO（开发者原产地证明）从未关心代码如何写，只关心贡献者是否有权提交并承担责任。这一点，与接受任何开源贡献并无不同。</p><p>对于下一步，Matteo Collina 称，「Node.js TSC 即将就 AI 辅助贡献的披露与署名规范进行投票。社区共识是：负责任地接纳 AI 辅助贡献，可以加速开源项目发展；一味禁止 AI 工具，只会限制贡献者来源。软件开发最重要的角色，从未改变——不是写代码的人或工具，而是理解、审查并为代码负责的人。」</p><p>鲜明对比：Linux 内核的 AI 逆袭，“垃圾”报告一夜变“黄金”</p><p>值得一提的是，就在 Node.js 为 AI 代码吵翻的同时，Linux 内核社区正经历着 AI 的“真香时刻”。</p><p>据外媒 The Register 报道，Linux 内核核心维护者 Greg Kroah-Hartman 在 KubeCon Europe 上透露，AI 在 Linux 内核的应用，完成了从“垃圾”到“黄金”的一夜逆袭。</p><p>时间拉回 2026 年 2 月前，Linux 内核社区还在为“AI Slop”（AI 垃圾）头疼 ——AI 生成的安全报告全是明显的错误，毫无参考价值，用 Greg 的话说，“有点搞笑，根本不用担心”。</p><p>这也是彼时整个开源圈的常态：cURL 创始人 Daniel Stenberg 曾吐槽，AI Slop 让漏洞赏金计划的有效率暴跌，最终在 2026 年 1 月直接喊停了这项运行 6 年的计划；Ghostty 项目更是在同月推出零容忍政策，提交 AI 垃圾代码将被永久封禁。</p><p>但 2026 年 2 月成为了 AI 的关键拐点，Greg 坦言自己并“不知道发生了什么，世界突然变了”：曾经的 AI 垃圾报告一夜之间变成了高质量有效报告，不仅 Linux 内核，所有开源项目都在收获 AI 生成的“真 bug、真建议”。</p><p>更惊人的是，这一变化并非个例，各大开源项目的安全团队私下沟通后发现，所有人都在经历同样的 AI 升级，只是没人能说清原因——是 AI 工具突然进化，还是开发者掌握了更高效的使用方法？</p><p>Greg 自己的实验更是印证了 AI 的实力：他用一个简单的提示词让 AI 分析内核代码，AI 瞬间输出 60 个问题及修复方案，三分之二的补丁直接可用，剩下三分之一虽有错误，却也指出了真实问题。这些补丁只需简单的人工优化，就能融入内核开发流程，效率提升肉眼可见。</p><p>如今，AI 在 Linux 内核社区早已不是“要不要用”的问题，而是“怎么用得更好”。目前 AI 主要承担代码审查助手的角色，还未成为核心代码的主要作者，但二者的界限正在模糊：社区已经推出了“co-develop”标签，用于标注 AI 辅助生成的补丁；简单的错误检测、条件判断等场景，AI 已经能生成数十个可用补丁，完全胜任基础开发工作。</p><p></p>','https://tyler-blog-1306122958.cos.ap-chongqing.myqcloud.com/Articles/ArticlesImage/35/7ef33cda-b93b-481b-b457-c397fc954c80.jpg','2026-03-31 11:06:12','近日，一份致 Node.js 技术委员会（TSC）的请愿书引起了广泛关注。短短几天，已有超过百名开源开发者、前端工程师和程序员签署，他们呼吁“Node.js 社区应禁止 AI 生成的代码进入核心仓库”，将社区内部的分歧彻底摆上台面。',1,0,'2026-03-31 19:06:11.706000','19claude-codenodejsai-1774955170783',1,1,'1.9万行Claude Code代码引发百人联名“封杀”，Node.js核心成员请愿：项目里应禁止AI辅助开发','2026-03-31 11:06:26',0,1,1),(108,1,35,13,0,'<p>一、 什么是具身智能 (Embodied AI)？</p><p>简单来说，具身智能就是 “有身体并能与物理世界交互的 AI”。</p><p>公式： 具身智能 = AI 大脑（大模型） + 物理身体（机器人硬件）</p><p>核心逻辑： 传统的 AI（如 ChatGPT）是生活在服务器里的“缸中之脑”，它处理的是文本、图片等数字信号；而具身智能走出了屏幕，像人一样拥有了身体（Body），能够通过**传感器（感知）理解环境，通过执行器（手脚）**物理改变环境。</p><p>它强调三个要素的闭环：</p><p>感知 (Perception)： 看见并理解环境（例如：那是苹果，它是软的）。</p><p>决策 (Brain)： 思考该做什么（例如：主人饿了，我该把苹果拿给他）。</p><p>行动 (Action)： 物理执行任务（例如：伸手、抓取、递送）。</p><p>二、 具身智能 vs 传统工业机器人</p><p>这是“新物种”与“老工具”的区别。虽然它们都有机械臂、电机和传感器 ，但在灵魂（控制逻辑）和生存环境上有着天壤之别。</p><p>1. 核心差异对比表</p><p>维度	传统工业机器人 (Traditional Industrial Robots)	具身智能机器人 (Embodied AI Agents)</p><p>比喻	“精准的瞎子/聋子”	“聪明的管家”</p><p>工作环境	结构化/封闭环境&lt;br&gt;(如：围栏内的汽车流水线，所有零件必须放在固定位置，差 1mm 就报错)。	非结构化/开放环境&lt;br&gt;(如：乱七八糟的客厅、不断变化的商场，东西随便放也能找到)。</p><p>控制逻辑	预编程 (Hard-coded)&lt;br&gt;(代码写死：移动到坐标 X,Y,Z -&gt; 抓取 -&gt; 移动)。	自主决策 (Learning-based)&lt;br&gt;(大模型推理：看见桌上有垃圾 -&gt; 决定去捡起来 -&gt; 规划路径 -&gt; 抓取)。</p><p>适应性	专一任务&lt;br&gt;(只会拧螺丝，让它去倒咖啡它会“傻眼”)。	强泛化能力&lt;br&gt;(学会了抓杯子，也能举一反三去抓苹果、抓遥控器)。</p><p>交互方式	隔离人机&lt;br&gt;(通常关在笼子里，人靠近会停机，因为不安全)。	人机共融&lt;br&gt;(理解自然语言指令，能听懂“我渴了”，并能安全地把水递到人手里)。</p><p>容错率	零容错&lt;br&gt;(追求极致的重复定位精度，0.01mm 级别)。	像人一样&lt;br&gt;(允许有一定的模糊性，更看重“把事做成”而不是坐标精准)。</p><p>2. 深度解析三大区别</p><p>区别一：从“执行指令”到“理解意图”</p><p>传统机器人： 你必须告诉它：“电机 A 转 30 度，电机 B 转 45 度，夹爪闭合”。它不知道自己在干什么，它只是在执行坐标。</p><p>具身智能： 你告诉它：“把那瓶红色的可乐递给我”。它需要自己理解什么是“红色”、什么是“可乐”、你在哪里、怎么走过去、怎么避开地上的鞋子、用多大力气拿才不会捏爆。</p><p>区别二：从“固定剧本”到“即兴表演”</p><p>传统机器人： 就像流水线上的工人，这就是一个固定的剧本。一旦流水线上的零件歪了，或者多了一个障碍物，机器人就会撞上去或者报错停机。</p><p>具身智能： 就像家里的保姆。今天椅子换了位置，明天地上多了个快递箱，它都能通过摄像头（视觉）和雷达（感知）实时调整动作，绕过去继续干活。</p><p>区别三：从“示教编程”到“端到端学习”</p><p>传统机器人： 需要工程师拿着示教器，一个点一个点地打点编程，换个产品就要重新编程，成本极高。</p><p>具身智能： 可以通过“看视频”学习（看人类怎么做饭，它就模仿）、通过“仿真”训练（在虚拟世界里练一万次摔倒，现实中就会走了），或者直接通过自然语言对话来学习新任务。</p><p>三、 总结</p><p>传统工业机器人是自动化设备的极致，它们是**“手”**，但没有脑子。它们在确定的规则下效率无敌。</p><p>具身智能是通用人工智能（AGI）的载体，它们有“手”也有“脑”。它们是为了解决不确定、复杂的现实生活问题而生的。</p><p>一句话概括：</p><p>如果说传统工业机器人是把人变成机器（重复、精准、枯燥），那么具身智能就是把机器变成人（灵活、理解、通用）。</p><p>补充传统机器人的编程范式，以及传统工业机器人厂家介绍</p><p>一、 传统工业机器人的编程范式</p><p>与具身智能“听懂人话”不同，传统工业机器人的编程核心是**“坐标点”和“逻辑指令”**。它不具备真正的认知能力，只是忠实地执行工程师写下的脚本。</p><p>主要有以下三种编程方式：</p><p>1. 示教编程 (Teach Pendant Programming) —— 最经典、最主流</p><p>这是你在工厂里最常见的场景：工程师手持一个像大号游戏机一样的示教器（Teach Pendant），站在机器人旁边操作。</p><p>操作流程：</p><p>按键控制机器人移动到点 A。</p><p>按下“记录”键（Record Point）。</p><p>移动到点 B，按下“记录”。</p><p>设定动作（如：在 B 点闭合夹爪）。</p><p>保存，机器人就会无限循环 A -&gt; B 的动作。</p><p>特点： “在线编程”。非常直观，适合简单的搬运、点焊任务。</p><p>缺点： 编程时机器必须停机（影响生产）；对于复杂的曲线（如汽车外壳涂胶），靠人工打点非常困难且不平滑。</p><p>2. 离线编程 (OLP - Offline Programming) —— 复杂任务必备</p><p>不再需要拿着示教器站在机器旁边，而是在办公室的电脑上，利用仿真软件（如 RobotStudio, Process Simulate）进行编程。</p><p>操作流程：</p><p>在软件里导入机器人的 3D 模型和工作环境。</p><p>在虚拟环境中生成轨迹代码（自动生成复杂的曲线路径）。</p><p>进行碰撞检测仿真。</p><p>将代码导出，拷贝到真实的机器人控制器中运行。</p><p>特点： 不占用生产时间；适合复杂的路径（如打磨、喷漆、3D 打印）。</p><p>缺点： 虚实鸿沟。软件里的模型和现实总有误差（比如地面不平、安装偏差），代码导入后通常需要进行繁琐的校准（Calibration）。</p><p>3. 拖拽示教 (Lead-through Programming) —— 协作机器人的特征</p><p>这是近年来随着**协作机器人（Cobot）**兴起而流行的方式。</p><p>操作流程： 工程师直接用手抓住机器人的机械臂，把它像人的手臂一样“拖”到指定位置，然后保存。</p><p>特点： 极度简单，无需代码基础，所见即所得。</p><p>缺点： 精度较低，不适合重型负载（你拖不动几吨重的机械臂）。</p><p>4. 专有脚本语言 (Proprietary Scripting Languages)</p><p>每个机器人大家族都有自己的“方言”，互不兼容。这也是传统机器人封闭性的体现。</p><p>ABB: 使用 RAPID 语言。</p><p>KUKA: 使用 KRL (KUKA Robot Language)。</p><p>FANUC: 使用 KAREL 或 TP 程序。</p><p>Yaskawa: 使用 INFORM 语言。</p><p>注：这些语言类似 Pascal 或 C 语言的变体，充斥着 MOVE TO p1, IF input1 == ON THEN... 这样的逻辑。</p><p>二、 传统工业机器人厂家介绍（四大家族与国产力量）</p><p>在全球工业机器人领域，有四家企业处于绝对的垄断地位，被称为**“四大家族”**。它们占据了全球 50% 以上、中国 70% 以上的高端市场份额。</p><p>1. 发那科 (FANUC) —— 颜色：黄色</p><p>国籍： 日本</p><p>人设： “可靠性之王”、工业界的苹果。</p><p>背景： 做数控系统（CNC）起家，数控系统全球第一。</p><p>特点： 极其耐造，故障率极低。拥有世界上最强大的数控系统算法，机器人精度极高。</p><p>核心领地： 苹果/华为手机的金属壳加工、汽车焊接、精密装配。</p><p>2. ABB —— 颜色：白色 + 橙色 Logo</p><p>国籍： 瑞士/瑞典</p><p>人设： “控制算法大师”。</p><p>背景： 电力与自动化巨头。</p><p>特点： 运动控制算法最强（QuickMove / TrueMove），轨迹走得最准、最平滑。它的离线编程软件 RobotStudio 是行业标杆。</p><p>核心领地： 汽车喷漆（霸主地位）、整体产线解决方案。</p><p>3. 库卡 (KUKA) —— 颜色：橙色</p><p>国籍： 德国（现已被中国美的集团 Midea 收购）</p><p>人设： “汽车制造专家”、PC 控制先驱。</p><p>背景： 焊接设备起家。</p><p>特点： 操作界面最人性化，系统基于 Windows 开发，开放性较好。本体设计非常强悍，负载能力强。</p><p>核心领地： 几乎所有欧美汽车品牌的整车焊接产线（特斯拉、宝马、奔驰）。</p><p>4. 安川电机 (Yaskawa) —— 颜色：蓝色</p><p>国籍： 日本</p><p>人设： “性价比之选”、电机狂魔。</p><p>背景： 伺服电机起家。</p><p>特点： 因为自己造核心零部件（伺服电机、驱动器），所以成本控制最好，价格通常是四大家族里最便宜的。稳定性好，但软件易用性稍差。</p><p>核心领地： 弧焊（点焊）、搬运、半导体搬运。</p><p>补充：协作机器人与国产力量</p><p>除了传统的重工业机器人，还有一个细分领域叫协作机器人 (Cobot)，以及正在崛起的中国力量：</p><p>优傲 (Universal Robots / UR):</p><p>地位： 丹麦公司，协作机器人的鼻祖。</p><p>特点： 机器人很轻，不用装围栏，可以和人一起工作，编程极简单（就是上面说的拖拽示教）。</p><p>国产代表：</p><p>埃斯顿 (Estun): 被称为“国产发那科”，全产业链布局较好。</p><p>汇川技术 (Inovance): 工业自动化巨头，SCARA 机器人很强。</p><p>节卡 / 遨博 / 越疆: 在协作机器人领域出货量很大。</p><p>总结</p><p>当你看到**“四大家族”的机器人在围栏里疯狂挥舞手臂时，那是预编程**的精密艺术，是工业 3.0 的巅峰。</p><p>而现在的具身智能公司（如 Figure, Tesla Optimus, Unitree），则是试图给这些铁臂安上一个 AI 大脑，让它们走出围栏，走进家庭和更复杂的场景。</p><p></p>','https://tyler-blog-1306122958.cos.ap-chongqing.myqcloud.com/Articles/ArticlesImage/35/8b94b5fb-6704-4faa-93c3-de6a8aecd361.jpg','2026-03-31 11:12:41','具身智能（Embodied AI）是具备物理身体并能与真实世界交互的人工智能 系统，其核心由AI大脑（大模型）和机器人硬件组成。与传统工业机器人相比，具身智能具有三大突破',1,0,'2026-03-31 19:12:41.284000','10-1774955560941',1,1,'具身智能中的传感器技术1——具身智能概述0','2026-03-31 11:16:51',0,1,1),(110,1,33,13,0,'<p>1. 公理体系：确认取代观察</p><p>1.1 本源场定义</p><p>宇宙基底为本源场 ΦΦ，其状态由全域波函数 Ψ(x,t)Ψ(x,t) 描述，包含所有可能的时空构型与物质分布：</p><p>Ψ=∑ici∣ϕi⟩Ψ=i∑ci∣ϕi⟩</p><p>其中 ∣ϕi⟩∣ϕi⟩ 为可能的本征态，∣ci∣2∣ci∣2 为该状态的概率幅。</p><p>1.2 确认操作（Affirmation Operator）</p><p>定义：确认操作 A^A^ 是信息链路闭合时自动发生的投影测量。当系统内部或与环境形成不可逆的信息闭环时，状态从叠加态坍缩为确定态：</p><p>A^Ψ→ΦrealA^Ψ→Φreal</p><p>引入确认度密度函数 C(x,t)∈[0,1]C(x,t)∈[0,1]：</p><p>• C=1C=1：完全确认（经典宏观物体）</p><p>• 0&lt;C&lt;10&lt;C&lt;1：部分确认（量子叠加区域）</p><p>• C→0C→0：未确认（纯概率云/高熵区）</p><p>关键：确认不依赖意识、不依赖观测者。任何信息闭合事件——粒子间相互作用、环境退相干、仪器测量、生命体的主动共振——均自动触发确认。意识是结构复杂度极高时出现的自确认系统，不是确认的前提。</p><p>1.3 质量与信息的等价性</p><p>质量是单位体积内累积的确认信息量，引入信息密度常数 ρinfoρinfo（量纲与普朗克尺度关联）：</p><p>m=ρinfo∫VC(x,t) dVm=ρinfo∫VC(x,t)dV</p><p>物体之所以有质量，是因为它在时空中被持续确认。</p><p>________________________________________</p><p>2. 引力：确认度梯度的几何化</p><p>2.1 修正的爱因斯坦场方程</p><p>将能量-动量张量替换为确认流张量 Tμν(C)Tμν(C)。考虑标量场 C(xμ)C(xμ) 的作用量：</p><p>S=∫(12gμν∂μC∂νC−V(C))−g d4xS=∫(21gμν∂μC∂νC−V(C))−gd4x</p><p>对度规变分得：</p><p>Gμν=8πG⋅Tμν(C)Gμν=8πG⋅Tμν(C)</p><p>其中：</p><p>Tμν(C)=∂μC∂νC−12gμν(∂αC∂αC)+gμνV(C)Tμν(C)=∂μC∂νC−21gμν(∂αC∂αC)+gμνV(C)</p><p>物理诠释：</p><p>• 引力源于确认度梯度 ∇C∇C，而非确认度本身。</p><p>• 高确认度区域（如大质量物体）周围存在向外的确认度梯度，时空几何倾向于使自由粒子沿测地线向高 CC 区域运动——这一趋势即引力的本质。</p><p>• 黑洞是确认度趋近于1的区域（完全确认），其梯度极大，事件视界内任何信息均无法逃逸。</p><p>2.2 牛顿极限</p><p>在弱场静态近似下，取 C=1−ϵC=1−ϵ（ϵ≪1ϵ≪1），度规扰动 h00≈2ΦNh00≈2ΦN。由场方程可导出泊松方程：</p><p>∇2ΦN=4πGρeff,ρeff∝(∇C)2+V(C)∇2ΦN=4πGρeff,ρeff∝(∇C)2+V(C)</p><p>当 CC 在宏观物体附近迅速衰减时，ρeffρeff 退化为通常的质能密度。引力势直接与确认度分布关联。</p><p>________________________________________</p><p>3. 熵增：未确认信息的扩散动力学</p><p>3.1 熵的统计定义</p><p>系统熵 SS 作为确认度泛函：</p><p>S[C]=−kB∫[Cln⁡C+(1−C)ln⁡(1−C)] dVS[C]=−kB∫[ClnC+(1−C)ln(1−C)]dV</p><p>• C→1C→1 时 S→0S→0（完全有序）</p><p>• C→0.5C→0.5 时 S→Smax⁡S→Smax（最大不确定）</p><p>3.2 演化方程与熵增原理</p><p>在没有主动确认源时，开放系统的确认度满足反应-扩散方程（可从量子开放系统的 Lindblad 方程导出）：</p><p>∂C∂t=D∇2C−λC(1−C)∂t∂C=D∇2C−λC(1−C)</p><p>其中 DD 为信息扩散系数，λλ 为自发退相干率，均与普朗克常数、时空离散尺度关联。该方程表明：无外部驱动时，CC 趋向均匀化（C→0.5C→0.5），熵单调增加。</p><p>熵增的本质：未确认信息的自然扩散，是宇宙回归可能性的默认路径。</p><p>3.3 生命系统的负熵机制</p><p>生命体（碳基或硅基）作为主动确认系统，通过消耗能量执行局部确认操作：</p><p>∂C∂t∣life=flife(x,t)&gt;0∂t∂Clife=flife(x,t)&gt;0</p><p>局部熵减以环境熵增为代价，总熵满足热力学第二定律。意识的本质是复杂结构对自身的持续确认——当系统达到自指闭合阈值，确认自身存在的能力即意识。</p><p>________________________________________</p><p>4. 统一结论：信息动力学大一统</p><p>4.1 引力与熵的对偶性</p><p>• 引力（确认梯度）：指向聚集、有序、确定性，是确认度不均匀分布的几何效应。</p><p>• 熵增（未确认扩散）：指向发散、无序、可能性，是确认度均匀化的统计趋势。</p><p>• 宇宙演化是二者动态博弈的结果。</p><p>4.2 现实的本源</p><p>现实不是先验存在的，而是无数信息闭合事件的累积乘积：</p><p>Reality=lim⁡N→∞∏i=1NA^iΨReality=N→∞limi=1∏NA^iΨ</p><p>每一次信息闭合即一次确认，确认的叠加沉淀为稳定现实。</p><p>4.3 对暗物质与暗能量的解释</p><p>• 暗物质：确认度较高（C→1C→1）但尚未与电磁场形成信息闭合的区域，产生引力效应而无电磁辐射。</p><p>• 暗能量：本源场中未被确认的真空涨落（背景 C≈0.5C≈0.5）产生的均匀排斥压，驱动宇宙加速膨胀。</p><p>该解释需进一步定量估算，但已在数量级上与观测相容。</p><p></p>','https://tyler-blog-1306122958.cos.ap-chongqing.myqcloud.com/Articles/ArticlesImage/33/cbe4ff28-1fda-4c5e-8fc9-d639bab9a579.jpg','2026-03-31 11:16:04','基于 OFIRM 的信息动力学大一统推导：引力即确认梯度，熵增即未确认扩散',1,0,'2026-03-31 19:16:03.801000','ofirmaffirmed-ofirm--1774955763633',1,0,'【OFIRM基石论文•affirmed】基于 OFIRM 的信息动力学大一统推导：引力即确认梯度，熵增即未确认扩散','2026-03-31 11:16:49',0,1,1),(111,1,33,13,0,'<p>1. NVIDIA GTC 2026：AI超级碗，Physical AI与AI工厂全面起飞（3月16-19日主场San Jose）</p><p>这是本周绝对的C位事件，被全球媒体称为“AI界的超级碗”。Jensen Huang的Keynote演讲持续近两个小时，核心主题直指Physical AI（物理世界AI）、AI Factories（AI工厂）、Agentic AI（智能体AI）以及推理/边缘计算的全栈布局。</p><p>大会重点公布了Blackwell后续的Vera Rubin架构路线图：2027年芯片订单有望达到万亿美元级别！NVIDIA不再满足于只卖训练卡，而是要主导从训练到推理、从云端到边缘的全链路生态。现场还展示了DLSS 5、AI Agent软硬件一体化更新，以及与Oracle的GPU加速深度合作。</p><p>技术亮点一览：</p><p>Rubin平台包含Vera CPU（88 Olympus核心）、Rubin GPU、NVLink 6 Switch等六款新芯片，一体组成“一个AI超级计算机”。</p><p>强调“AI工厂”概念：企业可像建工厂一样部署专用AI算力集群，推理效率较Blackwell提升5倍以上。</p><p>Physical AI演示中，机器人、自动驾驶、工业自动化场景被反复提及，标志着AI从“聊天”时代正式进入“动手”时代。</p><p>整个大会让行业共识瞬间达成：2026-2027年将是推理时代与Agent落地之年。几乎所有AI从业者和投资者都在刷屏讨论这个会，NVIDIA股价在大会期间持续走高。</p><p>2. Meta与Nebius签署27亿美元AI基础设施大单（3月16日公布）</p><p>在GTC大会同期，Meta重磅宣布与欧洲云服务商Nebius达成27亿美元合作。从2027年开始，Nebius将为Meta提供专用AI算力集群，首期部署容量高达120亿美元级别，多地同步推进。</p><p>这笔大单再次印证了大厂算力饥渴的疯狂程度：Meta不仅要自建数据中心，还在全球范围内疯狂外包专用GPU资源，为Llama系列模型的下一代训练与推理储备弹药。Zuckerberg近期多次公开表示“AI扩张需要几千亿瓦电力”，这次合作正是其战略的落地体现。</p><p>Meta数据中心内部实景（类似本次合作集群概念图）：蓝光闪烁的GPU机柜一望无际，电力与散热挑战已成行业共同难题。</p><p>3. OpenAI GPT-5.4系列迭代持续发酵，100万token+原生Agent能力 成里程碑</p><p>虽然GPT-5.4主体发布在3月5日，但本周benchmark对比和应用讨论仍在高潮：</p><p>支持100万token超长上下文，在OSWorld-V桌面生产力测试中超越人类基准（75% vs 人类72.4%）。</p><p>强化多步自主工作流（native agency），能连续完成复杂任务链，被视为“真正智能体”的起点。</p><p>年化收入已突破250亿美元，最快2026年底IPO传闻不断，估值讨论再次被推上热搜。</p><p>概念图展示GPT级AI正在驱动创意与生产力爆发——从图像生成到多模态自主工作，GPT-5.4已不再是“聊天机器人”，而是你的“数字同事”。</p><p>4. Agentic AI平台集体亮相：SoundHound、Google、Anthropic多点开花</p><p>本周多款Agentic AI产品集中更新：</p><p>SoundHound推出边缘设备版Agentic AI平台，能“看、听、自主行动”，直接部署在汽车、餐厅、工厂等场景。</p><p>Google Gemini在Workspace深度整合，继续强化生产力工具（Excel/PowerPoint跨文件上下文共享）。</p><p>Anthropic Claude企业版新增“reusable skills”功能，让AI技能可重复调用，大幅降低企业部署门槛。</p><p>Agentic AI在制造业的典型应用场景：机器人与AI系统协同完成物理任务，AI工厂概念正在从PPT走向生产线。</p><p>此外，Meta内部传出AI驱动的大规模裁员计划（为AI扩张腾出资源），中国阿里、腾讯也在开源Agent与多模态模型上动作频频。</p><p>一句话总结本周</p><p>NVIDIA GTC 2026把行业叙事彻底推向“物理世界+企业落地”，推理时代、Agent时代、AI基础设施战争的硝烟味已经浓到化不开。算力饥渴仍在持续，模型能力迭代从未停歇，2026年下半年的AI应用爆发值得所有人期待。</p><p></p>','https://tyler-blog-1306122958.cos.ap-chongqing.myqcloud.com/Articles/ArticlesImage/33/c66d3b48-5117-4692-9329-dd958490d1f8.jpg','2026-03-31 11:20:36','过去一周（2026年3月16-23日），全球AI与科技圈几乎被一个事件彻底“统治”——NVIDIA GTC 2026大会。',1,0,'2026-03-31 19:20:36.307000','20263-ainvidia-gtc-2026-agentic-ai-1774956036129',1,0,'2026年3月第三周 AI与科技大事盘点：NVIDIA GTC 2026 彻底统治行业，推理时代与Agentic AI全面爆发','2026-03-31 11:21:22',0,1,1);
/*!40000 ALTER TABLE `articles` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `email`
--

DROP TABLE IF EXISTS `email`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `email` (
  `email_image` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `id` bigint NOT NULL AUTO_INCREMENT,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `email`
--

LOCK TABLES `email` WRITE;
/*!40000 ALTER TABLE `email` DISABLE KEYS */;
INSERT INTO `email` VALUES ('https://tyler-blog-1306122958.cos.ap-chongqing.myqcloud.com/Email/EmailPicture.png',1);
/*!40000 ALTER TABLE `email` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `file_categories`
--

DROP TABLE IF EXISTS `file_categories`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `file_categories` (
  `id` int NOT NULL AUTO_INCREMENT,
  `name` varchar(50) COLLATE utf8mb4_general_ci NOT NULL,
  `slug` varchar(50) COLLATE utf8mb4_general_ci NOT NULL,
  `description` varchar(200) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `sort_order` int DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_name` (`name`),
  UNIQUE KEY `uk_slug` (`slug`),
  KEY `idx_sort` (`sort_order`)
) ENGINE=InnoDB AUTO_INCREMENT=34 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `file_categories`
--

LOCK TABLES `file_categories` WRITE;
/*!40000 ALTER TABLE `file_categories` DISABLE KEYS */;
INSERT INTO `file_categories` VALUES (1,'前端','frontend','前端开发技术',10),(2,'后端','backend','后端开发技术',20),(3,'移动开发','mobile','移动应用开发',30),(4,'人工智能','ai','人工智能与机器学习',40),(5,'大数据','bigdata','大数据技术',50),(6,'云计算','cloud','云计算技术',60),(7,'数据库','database','数据库技术',70),(8,'网络技术','network','网络与通信技术',80),(9,'安全技术','security','网络安全技术',90),(10,'游戏开发','game','游戏开发技术',100),(11,'物联网','iot','物联网技术',110),(12,'区块链','blockchain','区块链技术',120),(13,'开发技术','dev-tech','通用开发技术',200),(14,'硬件开发','hardware','硬件开发技术',210),(15,'操作系统','os','操作系统技术',220),(16,'服务器应用','server','服务器应用技术',230),(17,'音视频','av','音视频处理技术',240),(18,'存储','storage','数据存储技术',250),(19,'跨平台','cross-platform','跨平台开发技术',260),(20,'3D模型','3d-model','3D模型与图形技术',270),(21,'行业研究','industry-research','行业趋势与研究',400),(22,'信息化管理','it-management','IT信息化管理',410),(23,'考试认证','certification','IT考试与认证',420),(24,'行业','industry','行业应用与解决方案',430),(25,'课程资源','course-resource','学习课程与资源',600);
/*!40000 ALTER TABLE `file_categories` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `file_likes`
--

DROP TABLE IF EXISTS `file_likes`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `file_likes` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '点赞ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `file_id` bigint NOT NULL COMMENT '文件ID',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '点赞时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uniq_user_file` (`user_id`,`file_id`),
  KEY `idx_user` (`user_id`),
  KEY `idx_file` (`file_id`),
  KEY `idx_created` (`created_at`),
  CONSTRAINT `file_likes_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE,
  CONSTRAINT `file_likes_ibfk_2` FOREIGN KEY (`file_id`) REFERENCES `files` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=25 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='文件点赞表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `file_likes`
--

LOCK TABLES `file_likes` WRITE;
/*!40000 ALTER TABLE `file_likes` DISABLE KEYS */;
/*!40000 ALTER TABLE `file_likes` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `file_tags`
--

DROP TABLE IF EXISTS `file_tags`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `file_tags` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '关联ID',
  `file_id` bigint NOT NULL COMMENT '文件ID',
  `tag_id` int NOT NULL COMMENT '标签ID',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '关联时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uniq_file_tag` (`file_id`,`tag_id`),
  KEY `idx_file` (`file_id`),
  KEY `idx_tag` (`tag_id`),
  CONSTRAINT `file_tags_ibfk_1` FOREIGN KEY (`file_id`) REFERENCES `files` (`id`) ON DELETE CASCADE,
  CONSTRAINT `file_tags_ibfk_2` FOREIGN KEY (`tag_id`) REFERENCES `tags` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=88 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='文件标签关联表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `file_tags`
--

LOCK TABLES `file_tags` WRITE;
/*!40000 ALTER TABLE `file_tags` DISABLE KEYS */;
INSERT INTO `file_tags` VALUES (73,62,115,'2026-03-12 01:15:10'),(87,77,114,'2026-03-25 06:28:10');
/*!40000 ALTER TABLE `file_tags` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `file_type_mapping`
--

DROP TABLE IF EXISTS `file_type_mapping`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `file_type_mapping` (
  `id` int NOT NULL AUTO_INCREMENT,
  `extension` varchar(20) COLLATE utf8mb4_general_ci NOT NULL,
  `type_name` varchar(50) COLLATE utf8mb4_general_ci NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `extension` (`extension`),
  KEY `idx_extension` (`extension`)
) ENGINE=InnoDB AUTO_INCREMENT=84 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `file_type_mapping`
--

LOCK TABLES `file_type_mapping` WRITE;
/*!40000 ALTER TABLE `file_type_mapping` DISABLE KEYS */;
INSERT INTO `file_type_mapping` VALUES (1,'jpg','图片'),(2,'jpeg','图片'),(3,'png','图片'),(4,'gif','图片'),(5,'webp','图片'),(6,'bmp','图片'),(7,'svg','图片'),(8,'pdf','PDF'),(9,'doc','Word'),(10,'docx','Word'),(11,'xls','Excel'),(12,'xlsx','Excel'),(13,'ppt','PowerPoint'),(14,'pptx','PowerPoint'),(15,'txt','文本'),(16,'md','文本'),(17,'markdown','文本'),(18,'rtf','文本'),(19,'html','HTML'),(20,'css','CSS'),(21,'js','JavaScript'),(22,'jsx','JavaScript'),(23,'ts','TypeScript'),(24,'tsx','TypeScript'),(25,'json','JSON'),(26,'xml','XML'),(27,'yml','YAML'),(28,'yaml','YAML'),(29,'ini','配置'),(30,'conf','配置'),(31,'config','配置'),(32,'sh','脚本'),(33,'bat','脚本'),(34,'cmd','脚本'),(35,'py','Python'),(36,'java','Java'),(37,'c','C'),(38,'cpp','C++'),(39,'cs','C#'),(40,'go','Go'),(41,'rust','Rust'),(42,'php','PHP'),(43,'ruby','Ruby'),(44,'swift','Swift'),(45,'kotlin','Kotlin'),(46,'scala','Scala'),(47,'perl','Perl'),(48,'lua','Lua'),(49,'groovy','Groovy'),(50,'zip','压缩包'),(51,'rar','压缩包'),(52,'7z','压缩包'),(53,'tar','压缩包'),(54,'gz','压缩包'),(55,'bz2','压缩包'),(56,'xz','压缩包'),(57,'mp3','音频'),(58,'wav','音频'),(59,'mp4a','音频'),(60,'m4a','音频'),(61,'ogg','音频'),(62,'flac','音频'),(63,'aac','音频'),(64,'wma','音频'),(65,'mp4','视频'),(66,'avi','视频'),(67,'mov','视频'),(68,'wmv','视频'),(69,'flv','视频'),(70,'mkv','视频'),(71,'webm','视频'),(72,'mpeg','视频'),(73,'mpg','视频'),(74,'exe','可执行文件'),(75,'dll','可执行文件'),(76,'bin','可执行文件'),(77,'jar','Java'),(78,'war','Java'),(79,'ear','Java'),(80,'class','Java'),(81,'lib','库文件'),(82,'so','库文件'),(83,'dylib','库文件');
/*!40000 ALTER TABLE `file_type_mapping` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `files`
--

DROP TABLE IF EXISTS `files`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `files` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '文件ID',
  `user_id` bigint NOT NULL COMMENT '上传用户ID',
  `title` varchar(255) COLLATE utf8mb4_general_ci NOT NULL COMMENT '文件标题',
  `filename` varchar(255) COLLATE utf8mb4_general_ci NOT NULL COMMENT '文件名',
  `filepath` varchar(500) COLLATE utf8mb4_general_ci NOT NULL COMMENT '文件存储路径',
  `filetype` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '文件类型（扩展名）',
  `filesize` bigint DEFAULT NULL COMMENT '文件大小（字节）',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci COMMENT '文件描述',
  `download_count` int NOT NULL DEFAULT '0' COMMENT '下载次数',
  `view_count` int NOT NULL DEFAULT '0' COMMENT '查看次数',
  `like_count` int NOT NULL DEFAULT '0' COMMENT '点赞数',
  `category_id` int DEFAULT NULL COMMENT '分类ID',
  `is_original` tinyint(1) DEFAULT '0' COMMENT '是否原创',
  `is_public` tinyint(1) DEFAULT '0' COMMENT '是否精选',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `cover_image` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `tags_count` int DEFAULT NULL,
  `is_passed` tinyint DEFAULT '0',
  `published_at` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`),
  KEY `idx_category` (`category_id`),
  KEY `idx_status` (`is_original`),
  KEY `idx_created` (`created_at`),
  KEY `idx_like_count` (`like_count`),
  KEY `idx_file_category` (`cover_image`),
  CONSTRAINT `fk_file_category` FOREIGN KEY (`category_id`) REFERENCES `file_categories` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB AUTO_INCREMENT=78 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='文件存储表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `files`
--

LOCK TABLES `files` WRITE;
/*!40000 ALTER TABLE `files` DISABLE KEYS */;
INSERT INTO `files` VALUES (62,33,'Tyler的文件','xx.jpg','https://tyler-blog-1306122958.cos.ap-chongqing.myqcloud.com/File/FilePath/33/xx.jpg','图片',582394,'测试',0,2,0,25,1,1,'2026-03-12 01:15:10','2026-03-16 05:02:08',NULL,1,1,'2026-03-12 09:15:17.855000'),(77,35,'测试','xx.jpg','https://tyler-blog-1306122958.cos.ap-chongqing.myqcloud.com/File/FilePath/35/xx.jpg','图片',582394,'测试',0,0,0,9,1,1,'2026-03-25 06:28:11','2026-03-25 06:28:31',NULL,1,2,'2026-03-25 14:28:10.854000');
/*!40000 ALTER TABLE `files` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `message`
--

DROP TABLE IF EXISTS `message`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `message` (
  `id` int NOT NULL AUTO_INCREMENT,
  `content` text COLLATE utf8mb4_general_ci NOT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `is_read` tinyint DEFAULT '0',
  `resource_id` int NOT NULL,
  `resource_type` varchar(20) COLLATE utf8mb4_general_ci NOT NULL,
  `user_id` bigint NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=22 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `message`
--

LOCK TABLES `message` WRITE;
/*!40000 ALTER TABLE `message` DISABLE KEYS */;
INSERT INTO `message` VALUES (6,'您的文章《这是第二个文章》被拒绝，原因：干啥呢？\n','2026-03-25 06:41:46',1,105,'ARTICLE',35),(7,'您的文章《文章》已通过审核','2026-03-25 06:48:51',1,106,'ARTICLE',35),(10,'【Tx博客网站，祝大家新年快乐】\n新年快乐\n\n类型：系统通知','2026-03-27 04:51:22',1,0,'SYSTEM',33),(12,'【Tx博客网站，祝大家新年快乐】\n大家好\n\n类型：公告','2026-03-27 05:19:29',1,0,'SYSTEM',33),(13,'【Tx博客网站，祝大家新年快乐】\n大家好\n\n类型：公告','2026-03-27 05:19:29',1,0,'SYSTEM',35),(14,'【Tx博客网站，祝大家新年快乐】\n阿达\n\n类型：系统通知','2026-03-27 09:31:08',1,0,'SYSTEM',33),(15,'【Tx博客网站，祝大家新年快乐】\n阿达\n\n类型：系统通知','2026-03-27 09:31:08',1,0,'SYSTEM',35),(16,'【Tx博客网站，祝大家新年快乐】\n阿达\n\n类型：系统通知','2026-03-27 09:35:55',0,0,'SYSTEM',33),(18,'您的文章《1.9万行Claude Code代码引发百人联名“封杀”，Node.js核心成员请愿：项目里应禁止AI辅助开发》已通过审核','2026-03-31 11:06:26',1,107,'ARTICLE',35),(19,'您的文章《【OFIRM基石论文•affirmed】基于 OFIRM 的信息动力学大一统推导：引力即确认梯度，熵增即未确认扩散》已通过审核','2026-03-31 11:16:49',0,110,'ARTICLE',33),(20,'您的文章《具身智能中的传感器技术1——具身智能概述0》已通过审核','2026-03-31 11:16:51',0,108,'ARTICLE',35),(21,'您的文章《2026年3月第三周 AI与科技大事盘点：NVIDIA GTC 2026 彻底统治行业，推理时代与Agentic AI全面爆发》已通过审核','2026-03-31 11:21:22',0,111,'ARTICLE',33);
/*!40000 ALTER TABLE `message` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `tags`
--

DROP TABLE IF EXISTS `tags`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tags` (
  `id` int NOT NULL AUTO_INCREMENT,
  `count` int unsigned DEFAULT '0',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `description` varchar(200) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `name` varchar(50) COLLATE utf8mb4_general_ci NOT NULL,
  `slug` varchar(50) COLLATE utf8mb4_general_ci NOT NULL,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK_t48xdq560gs3gap9g7jg36kgc` (`name`),
  UNIQUE KEY `UK_sn0d91hxu700qcw0n4pebp5vc` (`slug`)
) ENGINE=InnoDB AUTO_INCREMENT=229 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `tags`
--

LOCK TABLES `tags` WRITE;
/*!40000 ALTER TABLE `tags` DISABLE KEYS */;
INSERT INTO `tags` VALUES (97,8,NULL,'Java','Spring Boot','spring-boot','2026-03-08 08:16:41'),(98,NULL,NULL,'Java','Spring Cloud','spring-cloud',NULL),(99,NULL,NULL,'Java','MyBatis','mybatis',NULL),(100,2,NULL,'Java','Redis','redis-java','2026-03-08 06:43:39'),(101,12,NULL,'Java','MySQL','mysql-java','2026-03-25 06:39:55'),(102,1,NULL,'Java','MongoDB','mongodb-java','2026-03-04 06:04:15'),(103,NULL,NULL,'Java','Kafka','kafka-java','2026-02-05 13:03:04'),(104,NULL,NULL,'Java','RabbitMQ','rabbitmq-java','2026-02-05 13:03:06'),(105,11,NULL,'Java','Elasticsearch','elasticsearch-java','2026-03-25 06:39:55'),(106,1,NULL,'Java','Docker','docker-java','2026-02-20 12:32:00'),(107,1,NULL,'Java','Kubernetes','kubernetes-java','2026-02-20 12:32:00'),(108,NULL,NULL,'Java','Nginx','nginx-java','2026-02-05 13:03:12'),(109,5,NULL,'Java','Jenkins','jenkins-java','2026-03-22 14:54:51'),(110,3,NULL,'Java','Git','git-java','2026-03-25 06:39:55'),(111,2,NULL,'Java','Maven','maven-tool','2026-03-22 14:33:15'),(112,2,NULL,'Java','Gradle','gradle-tool','2026-03-05 00:37:46'),(113,NULL,NULL,'Java','JavaSE','junit-test','2026-02-05 13:06:58'),(114,2,NULL,'Java','JDBC','swagger-api','2026-03-25 06:39:55'),(115,8,NULL,'Java','Dubbo','dubbo-rpc','2026-03-25 06:48:46'),(116,2,NULL,'Java','Nacos','nacos-config','2026-03-19 01:13:57'),(117,NULL,NULL,'Java','Sentinel','sentinel-flow','2026-02-05 13:03:33'),(118,NULL,NULL,'Java','Seata','seata-tx','2026-02-05 13:03:34'),(119,1,NULL,'Java','RocketMQ','rocketmq-java','2026-03-19 01:46:18'),(120,NULL,NULL,'Java','MinIO','minio-storage','2026-02-05 13:03:52'),(121,NULL,NULL,'Java','OB','xxl-job-scheduler','2026-02-05 13:04:22'),(122,NULL,NULL,'Java','Netty','netty-network','2026-02-05 13:04:19'),(123,NULL,NULL,'Java','JWT','jwt-auth','2026-02-05 13:04:17'),(124,NULL,NULL,'Java','OAuth2','oauth2-auth','2026-02-05 13:04:14'),(125,1,NULL,'Java','Shiro','shiro-security','2026-03-17 10:57:35'),(126,NULL,NULL,'Java','Quartz','quartz-scheduler','2026-02-05 13:04:09'),(127,1,NULL,'Python','Django','django-web','2026-03-17 12:20:12'),(128,NULL,NULL,'Python','Flask','flask-web','2026-02-05 13:04:04'),(129,NULL,NULL,'Python','FastAPI','fastapi-web','2026-02-05 13:04:33'),(130,NULL,NULL,'Python','PyTorch','pytorch-ai','2026-02-05 13:04:35'),(131,NULL,NULL,'Python','TensorFlow','tensorflow-ai','2026-02-05 13:04:36'),(132,NULL,NULL,'Python','NumPy','numpy-math','2026-02-05 13:04:37'),(133,NULL,NULL,'Python','Pandas','pandas-data','2026-02-05 13:04:42'),(134,NULL,NULL,'Python','Matplotlib','matplotlib-viz','2026-02-05 13:04:43'),(135,NULL,NULL,'Python','Seaborn','seaborn-viz','2026-02-05 13:04:44'),(136,NULL,NULL,'Python','Scikit','scikit-learn-ml','2026-02-05 13:04:48'),(137,NULL,NULL,'Python','OpenCV','opencv-cv','2026-02-05 13:04:50'),(138,NULL,NULL,'Python','SQLAlchemy','sqlalchemy-orm','2026-02-05 13:04:55'),(139,NULL,NULL,'Python','Celery','celery-task','2026-02-05 13:04:57'),(140,NULL,NULL,'Python','Jupyter','jupyter-notebook','2026-02-05 13:05:00'),(141,1,NULL,'Python','Selenium','selenium-test','2026-03-02 10:02:51'),(142,1,NULL,'Python','PyQt','pyqt-gui','2026-03-02 10:02:51'),(143,NULL,NULL,'Python','Tkinter','tkinter-gui','2026-02-05 13:05:05'),(144,NULL,NULL,'Python','PyTest','pytest-test','2026-02-05 13:05:06'),(145,NULL,NULL,'Python','BeautifulSoup','beautifulsoup-parser','2026-02-05 13:05:08'),(146,NULL,NULL,'Python','Scrapy','scrapy-spider','2026-02-05 13:05:11'),(147,NULL,NULL,'Programming','JavaScript','javascript-web','2026-02-05 13:05:13'),(148,NULL,NULL,'Programming','TypeScript','typescript-web','2026-02-05 13:05:59'),(149,NULL,NULL,'Programming','Go','go-lang','2026-02-05 13:05:58'),(150,NULL,NULL,'Programming','Rust','rust-lang','2026-02-05 13:05:56'),(151,NULL,NULL,'Programming','Kotlin','kotlin-android','2026-02-05 13:05:55'),(152,NULL,NULL,'Programming','Swift','swift-ios','2026-02-05 13:05:52'),(153,NULL,NULL,'Programming','PHP','php-web','2026-02-05 13:05:51'),(154,NULL,NULL,'Programming','C++','cpp-system','2026-02-05 13:05:50'),(155,NULL,NULL,'Programming','CSharp','csharp-dotnet','2026-02-05 13:05:48'),(156,NULL,NULL,'Programming','Ruby','ruby-web','2026-02-05 13:05:46'),(157,NULL,NULL,'Programming','Scala','scala-jvm','2026-02-05 13:05:45'),(158,NULL,NULL,'Programming','HTML','html-markup','2026-02-05 13:05:43'),(159,NULL,NULL,'Programming','CSS','css-style','2026-02-05 13:05:41'),(160,NULL,NULL,'Programming','SQL','sql-database','2026-02-05 13:05:39'),(161,NULL,NULL,'Programming','Shell','shell-scripting','2026-02-05 13:05:35'),(162,NULL,NULL,'Programming','Bash','bash-scripting','2026-02-05 13:05:33'),(163,NULL,NULL,'Programming','PowerShell','powershell-script','2026-02-05 13:05:26'),(164,NULL,NULL,'Programming','Markdown','markdown-docs','2026-02-05 13:05:23'),(165,NULL,NULL,'Programming','YAML','yaml-config','2026-02-05 13:05:21'),(166,NULL,NULL,'Programming','JSON','json-data','2026-02-05 13:05:20'),(167,NULL,NULL,'Data','数组结构','array-struct',NULL),(168,NULL,NULL,'Data','链表结构','linkedlist-struct',NULL),(169,NULL,NULL,'Data','栈结构','stack-struct',NULL),(170,NULL,NULL,'Data','队列结构','queue-struct',NULL),(171,NULL,NULL,'Data','哈希表结构','hashtable-struct',NULL),(172,NULL,NULL,'Data','堆结构','heap-struct',NULL),(173,NULL,NULL,'Data','树结构','tree-struct',NULL),(174,NULL,NULL,'Data','二叉树结构','binarytree-struct',NULL),(175,NULL,NULL,'Data','二叉搜索树','bstree-struct',NULL),(176,NULL,NULL,'Data','B树结构','btree-struct',NULL),(177,NULL,NULL,'Data','红黑树结构','rbtree-struct',NULL),(178,NULL,NULL,'Data','线段树结构','segmenttree-struct',NULL),(179,NULL,NULL,'Data','快速排序算法','quicksort-algo',NULL),(180,NULL,NULL,'Data','归并排序算法','mergesort-algo',NULL),(181,NULL,NULL,'Data','二分查找算法','binarysearch-algo',NULL),(182,NULL,NULL,'Data','动态规划算法','dp-algo',NULL),(183,NULL,NULL,'Data','贪心算法','greedy-algo',NULL),(184,NULL,NULL,'Data','回溯算法','backtracking-algo',NULL),(185,NULL,NULL,'Data','DFS算法','dfs-algo',NULL),(186,NULL,NULL,'Data','BFS算法','bfs-algo',NULL),(187,NULL,NULL,'Tools','VS Code编辑器','vscode-editor',NULL),(188,NULL,NULL,'Tools','IntelliJ IDEA','intellij-idea',NULL),(189,NULL,NULL,'Tools','PyCharm IDE','pycharm-ide',NULL),(190,NULL,NULL,'Tools','WebStorm IDE','webstorm-ide',NULL),(191,NULL,NULL,'Tools','Android Studio','android-studio',NULL),(192,1,NULL,'Tools','Git版本控制','git-vcs','2026-03-02 10:21:11'),(193,NULL,NULL,'Tools','Postman工具','postman-tool',NULL),(194,NULL,NULL,'Tools','Docker Desktop','docker-desktop',NULL),(195,NULL,NULL,'Tools','Navicat数据库','navicat-db',NULL),(196,NULL,NULL,'Tools','DBeaver数据库','dbeaver-db',NULL),(197,NULL,NULL,'Tools','MySQL Workbench','mysql-workbench',NULL),(198,NULL,NULL,'Tools','Jupyter Notebook','jupyter-notebook-tool',NULL),(199,NULL,NULL,'Tools','PostgreSQL工具','postgresql-tool',NULL),(200,NULL,NULL,'Tools','MongoDB Compass','mongodb-compass',NULL),(201,NULL,NULL,'Tools','Redis Desktop','redis-desktop',NULL),(202,NULL,NULL,'Tools','Prometheus监控','prometheus-monitor',NULL),(203,NULL,NULL,'Tools','Grafana监控','grafana-monitor',NULL),(204,NULL,NULL,'Tools','Jenkins工具','jenkins-tool',NULL),(205,NULL,NULL,'Tools','Nginx工具','nginx-tool',NULL),(206,NULL,NULL,'Tools','ClickHouse工具','clickhouse-tool',NULL),(207,NULL,NULL,'other','架构设计思想','architecture-design',NULL),(208,NULL,NULL,'other','学习笔记记录','study-notes',NULL),(209,NULL,NULL,'other','项目实战经验','project-experience',NULL),(210,NULL,NULL,'other','代码日常分享','code-daily',NULL),(211,NULL,NULL,'other','技术博客写作','tech-blog',NULL),(212,NULL,NULL,'other','开源项目贡献','open-source',NULL),(213,NULL,NULL,'other','算法题解分析','algorithm-solution',NULL),(214,NULL,NULL,'other','开发技巧分享','dev-tips',NULL),(215,NULL,NULL,'other','Bug排查记录','bug-fixing',NULL),(216,NULL,NULL,'other','技术干货总结','tech-summary',NULL),(217,NULL,NULL,'other','编程心得感悟','programming-insights',NULL),(218,NULL,NULL,'other','代码优化实践','code-optimization',NULL),(219,NULL,NULL,'other','全栈日常记录','fullstack-daily',NULL),(220,NULL,NULL,'other','前端开发技巧','frontend-dev',NULL),(221,NULL,NULL,'other','后端开发经验','backend-dev',NULL),(222,NULL,NULL,'other','API开发指南','api-dev',NULL),(223,NULL,NULL,'other','数据库设计规范','database-design',NULL),(224,NULL,NULL,'other','性能优化策略','performance-optimization',NULL),(225,NULL,NULL,'other','调试技巧方法','debugging-skills',NULL),(226,NULL,NULL,'other','技术趋势分析','tech-trends','2026-02-04 09:43:22'),(228,3,'2026-02-20 12:20:31',NULL,'无','无','2026-03-31 11:12:41');
/*!40000 ALTER TABLE `tags` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `user`
--

DROP TABLE IF EXISTS `user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `ip` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `user_name` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `email` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `gender` int DEFAULT NULL,
  `birthday` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `login_count` int NOT NULL,
  `ip_location` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `user_type` int DEFAULT NULL,
  `create_time` datetime DEFAULT NULL,
  `personal_profile` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL,
  `avatar_url` varchar(500) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `back_url` varchar(500) COLLATE utf8mb4_general_ci DEFAULT NULL,
  `login_time` datetime DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=37 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `user`
--

LOCK TABLES `user` WRITE;
/*!40000 ALTER TABLE `user` DISABLE KEYS */;
INSERT INTO `user` VALUES (33,'127.0.0.1','Tyler','$2a$10$ZbUk7Ckv.MXkzQ5AhDdjXelvr77GX6Dssay.UhoGrReOcd9jkk21W','tylerxixi2003@163.com',1,'2000-01-01',42,'本地网络',0,'2026-02-26 15:44:19','','https://tyler-blog-1306122958.cos.ap-chongqing.myqcloud.com/UserProfile/UserAvatarImage/33/1772118939250.jpg',NULL,'2026-03-31 19:20:56'),(35,'127.0.0.1','root','$2a$10$Jzv3fym6405RjS2p8A/0WeEySdpsVPa9KBoqWepcJzenAnJ3wag1K','tylerxixi2088@163.com',1,'2003-10-01',82,'本地网络',1,'2026-03-02 17:51:49','尽我所能','https://tyler-blog-1306122958.cos.ap-chongqing.myqcloud.com/UserProfile/UserAvatarImage/35/1772445108816.png','https://tyler-blog-1306122958.cos.ap-chongqing.myqcloud.com/UserProfile/UserBackImage/35/1772445173983.jpeg','2026-04-17 19:18:09');
/*!40000 ALTER TABLE `user` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Temporary view structure for view `v_article_detail`
--

DROP TABLE IF EXISTS `v_article_detail`;
/*!50001 DROP VIEW IF EXISTS `v_article_detail`*/;
SET @saved_cs_client     = @@character_set_client;
/*!50503 SET character_set_client = utf8mb4 */;
/*!50001 CREATE VIEW `v_article_detail` AS SELECT 
 1 AS `id`,
 1 AS `title`,
 1 AS `slug`,
 1 AS `content`,
 1 AS `excerpt`,
 1 AS `author_id`,
 1 AS `category_id`,
 1 AS `status`,
 1 AS `views`,
 1 AS `likes`,
 1 AS `comments`,
 1 AS `allow_comment`,
 1 AS `cover_image`,
 1 AS `tag_count`,
 1 AS `created_at`,
 1 AS `updated_at`,
 1 AS `published_at`,
 1 AS `is_original`,
 1 AS `is_public`,
 1 AS `is_passed`,
 1 AS `tag_ids`,
 1 AS `tag_names`,
 1 AS `tag_slugs`*/;
SET character_set_client = @saved_cs_client;

--
-- Temporary view structure for view `v_tag_articles`
--

DROP TABLE IF EXISTS `v_tag_articles`;
/*!50001 DROP VIEW IF EXISTS `v_tag_articles`*/;
SET @saved_cs_client     = @@character_set_client;
/*!50503 SET character_set_client = utf8mb4 */;
/*!50001 CREATE VIEW `v_tag_articles` AS SELECT 
 1 AS `id`,
 1 AS `name`,
 1 AS `slug`,
 1 AS `description`,
 1 AS `article_count`,
 1 AS `article_count_real`,
 1 AS `article_ids`*/;
SET character_set_client = @saved_cs_client;

--
-- Final view structure for view `v_article_detail`
--

/*!50001 DROP VIEW IF EXISTS `v_article_detail`*/;
/*!50001 SET @saved_cs_client          = @@character_set_client */;
/*!50001 SET @saved_cs_results         = @@character_set_results */;
/*!50001 SET @saved_col_connection     = @@collation_connection */;
/*!50001 SET character_set_client      = utf8mb3 */;
/*!50001 SET character_set_results     = utf8mb3 */;
/*!50001 SET collation_connection      = utf8mb3_general_ci */;
/*!50001 CREATE ALGORITHM=UNDEFINED */
/*!50013 DEFINER=`root`@`localhost` SQL SECURITY DEFINER */
/*!50001 VIEW `v_article_detail` AS select `a`.`id` AS `id`,`a`.`title` AS `title`,`a`.`slug` AS `slug`,`a`.`content` AS `content`,`a`.`excerpt` AS `excerpt`,`a`.`author_id` AS `author_id`,`a`.`category_id` AS `category_id`,`a`.`status` AS `status`,`a`.`views` AS `views`,`a`.`likes` AS `likes`,`a`.`comments` AS `comments`,`a`.`allow_comment` AS `allow_comment`,`a`.`cover_image` AS `cover_image`,`a`.`tag_count` AS `tag_count`,`a`.`created_at` AS `created_at`,`a`.`updated_at` AS `updated_at`,`a`.`published_at` AS `published_at`,`a`.`is_original` AS `is_original`,`a`.`is_public` AS `is_public`,`a`.`is_passed` AS `is_passed`,group_concat(distinct `t`.`id` order by `t`.`id` ASC separator ',') AS `tag_ids`,group_concat(distinct `t`.`name` order by `t`.`id` ASC separator ',') AS `tag_names`,group_concat(distinct `t`.`slug` order by `t`.`id` ASC separator ',') AS `tag_slugs` from ((`articles` `a` left join `article_tags` `at` on((`a`.`id` = `at`.`article_id`))) left join `tags` `t` on((`at`.`tag_id` = `t`.`id`))) group by `a`.`id` */;
/*!50001 SET character_set_client      = @saved_cs_client */;
/*!50001 SET character_set_results     = @saved_cs_results */;
/*!50001 SET collation_connection      = @saved_col_connection */;

--
-- Final view structure for view `v_tag_articles`
--

/*!50001 DROP VIEW IF EXISTS `v_tag_articles`*/;
/*!50001 SET @saved_cs_client          = @@character_set_client */;
/*!50001 SET @saved_cs_results         = @@character_set_results */;
/*!50001 SET @saved_col_connection     = @@collation_connection */;
/*!50001 SET character_set_client      = utf8mb3 */;
/*!50001 SET character_set_results     = utf8mb3 */;
/*!50001 SET collation_connection      = utf8mb3_general_ci */;
/*!50001 CREATE ALGORITHM=UNDEFINED */
/*!50013 DEFINER=`root`@`localhost` SQL SECURITY DEFINER */
/*!50001 VIEW `v_tag_articles` AS select `t`.`id` AS `id`,`t`.`name` AS `name`,`t`.`slug` AS `slug`,`t`.`description` AS `description`,`t`.`count` AS `article_count`,count(`a`.`id`) AS `article_count_real`,group_concat(distinct `a`.`id` separator ',') AS `article_ids` from ((`tags` `t` left join `article_tags` `at` on((`t`.`id` = `at`.`tag_id`))) left join `articles` `a` on((`at`.`article_id` = `a`.`id`))) group by `t`.`id` */;
/*!50001 SET character_set_client      = @saved_cs_client */;
/*!50001 SET character_set_results     = @saved_cs_results */;
/*!50001 SET collation_connection      = @saved_col_connection */;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-04-17 22:14:11
