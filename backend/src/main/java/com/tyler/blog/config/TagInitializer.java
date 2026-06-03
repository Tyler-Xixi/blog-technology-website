package com.tyler.blog.config;

import com.tyler.blog.entity.Tag;
import com.tyler.blog.repository.TagRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
public class TagInitializer implements ApplicationRunner {

    @Autowired
    private TagRepository tagRepository;

    private final Set<String> ALL_TAGS = new HashSet<>();

    public TagInitializer() {
        // 初始化所有标签
        // algorithms标签
        addTags("JavaScript", "代码日常", "编程分享", "TypeScript", "Python", "数组", "链表", "栈", "Java", "Spring Boot", "Spring Cloud", "MyBatis", "Redis", "MySQL");
        
        // Java标签
        addTags("Spring Boot", "Spring Cloud", "MyBatis", "Redis", "MySQL", "MongoDB", "Kafka", "RabbitMQ", "Elasticsearch", "Docker", "Kubernetes", "Nginx", "Jenkins", "Git", "Maven", "Gradle", "JUnit", "Swagger", "Dubbo", "Nacos", "Sentinel", "Seata", "RocketMQ", "MinIO", "XXL-JOB", "Netty", "JWT", "OAuth2", "Shiro", "Quartz", "Zookeeper", "FastDFS", "Logback", "Log4j2", "Prometheus", "Grafana", "SkyWalking", "ELK", "HBase", "ClickHouse", "HikariCP", "Guava", "Lombok", "MapStruct", "Hutool", "EasyExcel", "Knife4j", "Sa-Token", "JPA", "WebFlux", "Reactor", "gRPC", "GraphQL", "Vue.js", "React", "Angular");
        
        // Python标签
        addTags("Django", "Flask", "FastAPI", "SQLAlchemy", "Celery", "Redis", "PostgreSQL", "MySQL", "MongoDB", "SQLite", "NumPy", "Pandas", "Matplotlib", "Seaborn", "Scikit-learn", "TensorFlow", "PyTorch", "OpenCV", "Pillow", "Jupyter", "Selenium", "BeautifulSoup", "Scrapy", "Requests", "Aiohttp", "WebSocket", "Django REST Framework", "Pydantic", "Uvicorn", "Gunicorn", "Nginx", "Docker", "Kubernetes", "Git", "PyTest", "Unittest", "Pipenv", "Poetry", "Conda", "Pip", "Click", "Typer", "Loguru", "APScheduler", "Airflow", "PySpark", "Dask", "PyArrow", "Fabric", "Ansible", "Vue.js", "React", "PyQt", "Tkinter", "Dash", "Streamlit", "Gradio", "Flet", "ClickHouse", "Elasticsearch", "RabbitMQ", "Kafka");
        
        // Programming标签
        addTags("JavaScript", "TypeScript", "Python", "Java", "C++", "C#", "PHP", "Go", "Rust", "Kotlin", "Swift", "Ruby", "Scala", "R", "MATLAB", "Dart", "Objective-C", "Perl", "Lua", "Bash", "Shell", "PowerShell", "SQL", "PL/SQL", "T-SQL", "HTML", "CSS", "Sass", "LESS", "Markdown", "YAML", "JSON", "XML", "GraphQL", "Dockerfile", "HCL", "Groovy", "Julia", "Haskell", "Elixir", "Clojure", "F#", "COBOL", "Fortran", "Assembly", "Vim script", "TeX", "LaTeX", "Rust", "PostScript", "BASIC", "Visual Basic", "VBScript", "ActionScript", "ColdFusion", "D", "Hack", "JAI");
        
        // Tools标签
        addTags("Visual Studio Code", "IntelliJ IDEA", "PyCharm", "WebStorm", "Android Studio", "Xcode", "Eclipse", "Sublime Text", "Vim", "Jupyter Notebook", "Colab", "Notepad++", "Git", "GitHub Desktop", "Postman", "Docker Desktop", "MySQL Workbench", "Navicat", "DBeaver", "Redis Desktop Manager", "MongoDB Compass", "FileZilla", "WinSCP", "PuTTY", "iTerm2", "Windows Terminal", "Jenkins", "GitLab CI", "GitHub Actions", "Nginx", "AWS Management Console", "Azure Portal", "Google Cloud Console", "AWS CLI", "Terraform", "Ansible", "Vercel", "Netlify", "Heroku");
        
        // Data标签
        addTags("数组", "链表", "栈", "队列", "哈希表", "堆", "树", "图", "二叉树", "二叉搜索树", "平衡二叉树", "红黑树", "B树", "B+树", "Trie树", "线段树", "排序算法", "查找算法", "动态规划", "贪心算法", "回溯算法", "分治算法", "图算法", "字符串算法", "快速排序", "归并排序", "二分查找", "深度优先搜索", "广度优先搜索", "Dijkstra算法", "KMP算法", "滑动窗口", "双指针", "前缀和", "并查集", "单调栈", "位运算");
        
        // other标签
        addTags("代码日常", "编程分享", "技术博客", "代码片段", "开源项目", "算法题解", "开发技巧", "Bug日记", "学习笔记", "技术干货", "编程心得", "代码优化", "项目实战", "架构设计", "API开发", "前端开发", "后端开发", "全栈日常", "DevOps实践", "云原生技术", "代码Review", "编程工具", "IDE技巧", "Git操作", "调试技巧", "性能优化", "技术趋势", "数据库设计");
    }

    private void addTags(String... tags) {
        for (String tag : tags) {
            ALL_TAGS.add(tag);
        }
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        // 检查标签表是否为空
        if (tagRepository.count() == 0) {
            List<Tag> tagList = new ArrayList<>();
            
            // 批量创建标签
            for (String tagName : ALL_TAGS) {
                Tag tag = new Tag();
                tag.setName(tagName);
                
                // 为所有标签生成唯一的slug值
                String slug = "tag-" + java.util.UUID.randomUUID().toString().substring(0, 8);
                tag.setSlug(slug);
                
                tag.setDescription(tagName);
                tag.setCount(0);
                tagList.add(tag);
            }
            
            // 保存标签到数据库
            tagRepository.saveAll(tagList);
            System.out.println("初始化标签数据完成，共添加了 " + tagList.size() + " 个标签");
        }
    }
}
