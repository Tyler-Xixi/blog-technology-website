package com.tyler.blog.config;

import com.tyler.blog.entity.ArticleCategory;
import com.tyler.blog.repository.ArticlesCategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class CategoryInitializer implements ApplicationRunner {

    @Autowired
    private ArticlesCategoryRepository articlesCategoryRepository;

    private final List<String> CATEGORIES = Arrays.asList(
        "全部", "后端", "前端", "移动开发", "编程语言", "Java", "Python", "人工智能", "AIGC", "大数据",
        "数据库", "数据结构与算法", "音视频", "云原生", "云平台", "前沿技术", "开源", "小程序", "运维", "服务器",
        "硬件开发", "嵌入式", "微软件技术", "软件工程", "测试", "网络空间安全", "网络与通信", "用户体验设计", "学习和成长", "搜索",
        "开发工具", "游戏", "HarmonyOS", "区块链", "数学", "3C硬件"
    );

    @Override
    public void run(ApplicationArguments args) throws Exception {
        // 检查分类表是否为空
        if (articlesCategoryRepository.count() == 0) {
            // 批量创建分类
            List<ArticleCategory> categories = CATEGORIES.stream().map(name -> {
                ArticleCategory articleCategory = new ArticleCategory();
                articleCategory.setName(name);
                // 生成slug：将中文转换为拼音，去除特殊字符，空格替换为-，转小写
                String slug = name.toLowerCase().replaceAll("\\s+", "-")
                        .replaceAll("[^a-zA-Z0-9-]", "");
                // 如果slug为空，使用name的哈希值
                if (slug.isEmpty()) {
                    slug = "category-" + Math.abs(name.hashCode());
                }
                articleCategory.setSlug(slug);
                articleCategory.setDescription("分类：" + name);
                articleCategory.setSortOrder(CATEGORIES.indexOf(name));
                return articleCategory;
            }).collect(Collectors.toList());

            // 批量保存分类
            articlesCategoryRepository.saveAll(categories);
            System.out.println("初始化分类数据完成，共添加了 " + categories.size() + " 个分类");
        } else {
            System.out.println("应用已成功启动-Web重新登陆(Token过期)");
        }
    }
}
