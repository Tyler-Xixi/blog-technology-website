package com.tyler.blog.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@CrossOrigin(originPatterns = "*")
@RequestMapping("/api")
public class TranslationController {

    private static final String YOUDAO_API_URL = "https://openapi.youdao.com/api";
    
    @Value("${youdao.app-key:}")
    private String appKey;
    
    @Value("${youdao.secret-key:}")
    private String secretKey;

    @PostMapping("/translate")
    public ResponseEntity<String> translate(@RequestBody Map<String, String> requestData) {
        try {
            // 从前端请求中提取参数
            String q = requestData.get("text");
            String from = requestData.get("from");
            String to = requestData.get("to");


            if (q == null || q.trim().isEmpty()) {
                Map<String, Object> errorResult = new HashMap<>();
                errorResult.put("errorCode", "101");  // 缺少必填参数
                errorResult.put("msg", "缺少翻译文本");
                return ResponseEntity.badRequest().body(mapToJson(errorResult));
            }

            if (from == null || from.trim().isEmpty()) {
                from = "auto"; // 默认自动检测语言
            }

            if (to == null || to.trim().isEmpty()) {
                to = "zh-CHS"; // 默认翻译为中文
            }

            String salt = UUID.randomUUID().toString();

            // 计算签名 - 使用与前端一致的算法
            String sign = generateSignature(q, salt, from, to);

            // 构建调用有道API的参数
            Map<String, String> params = new HashMap<>();
            params.put("q", q);
            params.put("from", from);
            params.put("to", to);
            params.put("appKey", appKey);
            params.put("salt", salt);
            params.put("sign", sign);

            return ResponseEntity.ok(callYouDaoApi(params));
        } catch (Exception e) {
            e.printStackTrace();
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("errorCode", "500");
            errorResult.put("msg", "服务器内部错误: " + e.getMessage());
            return ResponseEntity.status(500).body(mapToJson(errorResult));
        }
    }

    private String generateSignature(String q, String salt, String from, String to) throws Exception {
        // 有道API签名规则: appKey + q + salt + + secretKey
        // 注意：这里q是原文，如果是POST请求且原文长度大于20，则是前10个字符 + 原文长度 + 后10个字符
        String qForSign = q;
        if (q.length() > 20) {
            qForSign = q.substring(0, 10) + q.length() + q.substring(q.length() - 10);
        }

        String str = appKey + qForSign + salt + from + to + secretKey;
        return hmacSHA256(str, secretKey);
    }

    private String hmacSHA256(String data, String key) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        SecretKeySpec secretKeySpec = new SecretKeySpec(key.getBytes("UTF-8"), "HmacSHA256");
        mac.init(secretKeySpec);
        byte[] hmacData = mac.doFinal(data.getBytes("UTF-8"));

        StringBuilder sb = new StringBuilder();
        for (byte b : hmacData) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    private String callYouDaoApi(Map<String, String> params) throws Exception {
        URL url = new URL(YOUDAO_API_URL);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
        conn.setDoOutput(true);

        // 按字母顺序构建查询字符串用于API调用
        StringBuilder postData = new StringBuilder();
        postData.append("appKey=").append(encodeParam(params.get("appKey")))
                .append("&from=").append(encodeParam(params.get("from")))
                .append("&q=").append(encodeParam(params.get("q")))
                .append("&salt=").append(encodeParam(params.get("salt")))
                .append("&sign=").append(encodeParam(params.get("sign")))
                .append("&to=").append(encodeParam(params.get("to")));

        OutputStream os = conn.getOutputStream();
        os.write(postData.toString().getBytes("UTF-8"));
        os.flush();
        os.close();

        int responseCode = conn.getResponseCode();
        if (responseCode == HttpURLConnection.HTTP_OK) {
            BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            String inputLine;
            StringBuilder response = new StringBuilder();

            while ((inputLine = in.readLine()) != null) {
                response.append(inputLine);
            }
            in.close();

            return response.toString();
        } else {
            // 处理错误响应
            BufferedReader errorIn = new BufferedReader(new InputStreamReader(conn.getErrorStream()));
            String inputLine;
            StringBuilder response = new StringBuilder();

            while ((inputLine = errorIn.readLine()) != null) {
                response.append(inputLine);
            }
            errorIn.close();

            return response.toString();
        }
    }

    private String encodeParam(String param) {
        if (param == null) {
            return "";
        }
        try {
            return java.net.URLEncoder.encode(param, "UTF-8");
        } catch (Exception e) {
            return param;
        }
    }

    private String mapToJson(Map<String, Object> map) {
        StringBuilder json = new StringBuilder("{");
        boolean first = true;
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            if (!first) {
                json.append(",");
            }
            json.append("\"").append(entry.getKey()).append("\":");
            if (entry.getValue() instanceof String) {
                json.append("\"").append(entry.getValue()).append("\"");
            } else {
                json.append(entry.getValue());
            }
            first = false;
        }
        json.append("}");
        return json.toString();
    }
}
