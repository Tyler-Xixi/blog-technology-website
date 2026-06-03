package com.tyler.blog.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

/**
 * Pexels API 接口控制器
 * 用于通过图片ID获取Pexels图片URL
 */
@RestController
@CrossOrigin(originPatterns = "*")
@RequestMapping("/pexels")
public class PexelsBackImage {

    // Pexels API 密钥，从配置文件读取
    @Value("${pexels.api-key:}")
    private String apiKey;
    
    // Pexels API 基础URL
    private static final String BASE_URL = "https://api.pexels.com/v1/photos/";
    
    // RestTemplate 用于发送HTTP请求
    private final RestTemplate restTemplate;
    
    public PexelsBackImage() {
        this.restTemplate = new RestTemplate();
    }
    
    /**
     * 通过图片ID获取Pexels图片URL
     * @param photoId 图片ID
     * @return 包含图片URL的响应
     */
    @GetMapping("/image/{photoId}")
    public ResponseEntity<Map<String, Object>> getImageUrl(@PathVariable String photoId) {
        try {
            // 创建请求头
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", apiKey);
            
            // 创建HTTP实体
            HttpEntity<?> entity = new HttpEntity<>(headers);
            
            // 发送GET请求到Pexels API
            ResponseEntity<Map> response = restTemplate.exchange(
                    BASE_URL + photoId,
                    HttpMethod.GET,
                    entity,
                    Map.class
            );
            
            // 从响应中提取图片URL
            Map<String, Object> photoData = response.getBody();
            if (photoData != null) {
                Map<String, Object> src = (Map<String, Object>) photoData.get("src");
                if (src != null) {
                    String originalUrl = (String) src.get("original");
                    String largeUrl = (String) src.get("large");
                    String mediumUrl = (String) src.get("medium");
                    String smallUrl = (String) src.get("small");
                    
                    // 构建响应数据
                    Map<String, Object> responseData = Map.of(
                            "message", "获取图片URL成功",
                            "photoId", photoId,
                            "urls", Map.of(
                                    "original", originalUrl,
                                    "large", largeUrl,
                                    "medium", mediumUrl,
                                    "small", smallUrl
                            )
                    );
                    
                    return ResponseEntity.ok(responseData);
                }
            }
            
            return ResponseEntity.badRequest().body(Map.of("error", "无法获取图片信息"));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body(Map.of("error", "获取图片URL失败: " + e.getMessage()));
        }
    }
    
    /**
     * 前端发送图片ID，返回图片URL
     * @param request 包含图片ID的请求体
     * @return 包含图片URL的响应
     */
    @PostMapping("/image-url")
    public ResponseEntity<Map<String, Object>> getImageUrlByPost(@RequestBody Map<String, String> request) {
        try {
            String photoId = request.get("photoId");
            
            // 验证参数
            if (photoId == null || photoId.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "图片ID不能为空"));
            }
            
            // 调用GET方法获取图片URL
            return getImageUrl(photoId);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body(Map.of("error", "获取图片URL失败: " + e.getMessage()));
        }
    }
    
    /**
     * 根据关键词搜索图片
     * @param query 搜索关键词
     * @param page 页码
     * @param perPage 每页结果数
     * @return 包含搜索结果的响应
     */
    @GetMapping("/search")
    public ResponseEntity<Map<String, Object>> searchImages(
            @RequestParam("query") String query,
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "per_page", defaultValue = "15") int perPage) {
        try {
            // 验证参数
            if (query == null || query.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "搜索关键词不能为空"));
            }
            
            // 创建请求头
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", apiKey);
            
            // 创建HTTP实体
            HttpEntity<?> entity = new HttpEntity<>(headers);
            
            // 构建请求URL，添加orientation=landscape参数只获取横向图片，添加size=large获取大尺寸图片
            String url = BASE_URL.replace("photos/", "search") + "?query=" + query + "&page=" + page + "&per_page=" + perPage + "&orientation=landscape&size=large";
            
            // 发送GET请求到Pexels API
            ResponseEntity<Map> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    entity,
                    Map.class
            );
            
            // 从响应中提取搜索结果
            Map<String, Object> searchData = response.getBody();
            if (searchData != null) {
                // 构建响应数据
                Map<String, Object> responseData = Map.of(
                        "message", "搜索图片成功",
                        "query", query,
                        "page", page,
                        "per_page", perPage,
                        "total_results", searchData.get("total_results"),
                        "photos", searchData.get("photos")
                );
                
                return ResponseEntity.ok(responseData);
            }
            
            return ResponseEntity.badRequest().body(Map.of("error", "无法获取搜索结果"));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body(Map.of("error", "搜索图片失败: " + e.getMessage()));
        }
    }
    
    /**
     * 前端发送关键词搜索图片
     * @param request 包含搜索参数的请求体
     * @return 包含搜索结果的响应
     */
    @PostMapping("/search")
    public ResponseEntity<Map<String, Object>> searchImagesByPost(@RequestBody Map<String, Object> request) {
        try {
            String query = (String) request.get("query");
            int page = request.get("page") != null ? Integer.parseInt(request.get("page").toString()) : 1;
            int perPage = request.get("per_page") != null ? Integer.parseInt(request.get("per_page").toString()) : 15;
            
            // 验证参数
            if (query == null || query.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "搜索关键词不能为空"));
            }
            
            // 调用GET方法搜索图片
            return searchImages(query, page, perPage);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body(Map.of("error", "搜索图片失败: " + e.getMessage()));
        }
    }
    
    /**
     * 获取背景图片
     * @param page 页码
     * @param perPage 每页结果数
     * @param query 搜索关键词，默认为"nature"（自然风景）
     * @return 包含背景图片的响应
     */
    @GetMapping("/curated")
    public ResponseEntity<Map<String, Object>> getCuratedImages(
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "per_page", defaultValue = "15") int perPage,
            @RequestParam(value = "query", defaultValue = "nature") String query) {
        try {
            // 创建请求头
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", apiKey);
            
            // 创建HTTP实体
            HttpEntity<?> entity = new HttpEntity<>(headers);
            
            // 构建请求URL，根据指定关键词搜索图片，添加orientation=landscape参数只获取横向图片
            // 移除size参数，获取所有可用尺寸的图片，前端可选择最高质量的图片URL
            String url = BASE_URL.replace("photos/", "search") + "?query=" + query + "&page=" + page + "&per_page=" + perPage + "&orientation=landscape";
            
            // 发送GET请求到Pexels API
            ResponseEntity<Map> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    entity,
                    Map.class
            );
            
            // 从响应中提取结果
            Map<String, Object> curatedData = response.getBody();
            if (curatedData != null) {
                // 构建响应数据
                Map<String, Object> responseData = Map.of(
                        "message", "获取背景图片成功",
                        "page", page,
                        "per_page", perPage,
                        "total_results", curatedData.get("total_results"),
                        "photos", curatedData.get("photos")
                );
                
                return ResponseEntity.ok(responseData);
            }
            
            return ResponseEntity.badRequest().body(Map.of("error", "无法获取背景图片"));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body(Map.of("error", "获取背景图片失败: " + e.getMessage()));
        }
    }
    
    /**
     * 前端获取背景图片
     * @param request 包含分页参数和搜索关键词的请求体
     * @return 包含背景图片的响应
     */
    @PostMapping("/curated")
    public ResponseEntity<Map<String, Object>> getCuratedImagesByPost(@RequestBody Map<String, Object> request) {
        try {
            int page = request.get("page") != null ? Integer.parseInt(request.get("page").toString()) : 1;
            int perPage = request.get("per_page") != null ? Integer.parseInt(request.get("per_page").toString()) : 16;
            String query = request.get("query") != null ? request.get("query").toString() : "nature";
            
            // 调用GET方法获取背景图片
            return getCuratedImages(page, perPage, query);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body(Map.of("error", "获取背景图片失败: " + e.getMessage()));
        }
    }
}
