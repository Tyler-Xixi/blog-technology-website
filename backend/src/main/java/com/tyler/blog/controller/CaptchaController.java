package com.tyler.blog.controller;

import com.tyler.blog.service.tools.CaptchaService;
import com.tyler.blog.service.tools.CaptchaVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/captcha")
@CrossOrigin(origins = "*")
public class CaptchaController {

    @Autowired
    private CaptchaService captchaService;

    /**
     * 生成验证码
     */
    @GetMapping("/generate")
    public ResponseEntity<Map<String, String>> generateCaptcha() {
        // 生成验证码
        CaptchaVO captchaVO = captchaService.generateCaptcha();
        
        // 返回验证码图片和ID
        Map<String, String> response = new HashMap<>();
        response.put("captchaId", captchaVO.getCaptchaId());
        response.put("imageData", "data:image/png;base64," + captchaVO.getImageData());
        response.put("success", "true");
        
        return ResponseEntity.ok(response);
    }

    /**
     * 验证验证码
     */
    @PostMapping("/verify")
    public ResponseEntity<Map<String, Object>> verifyCaptcha(@RequestBody Map<String, String> requestData) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            String userInput = requestData.get("captcha");
            String captchaId = requestData.get("captchaId");
            
            if (userInput == null || captchaId == null) {
                response.put("success", false);
                response.put("message", "验证码ID和用户输入不能为空");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            }
            
            boolean isValid = captchaService.validateCaptcha(captchaId, userInput);
            
            if (isValid) {
                response.put("success", true);
                response.put("message", "验证码验证成功");
            } else {
                response.put("success", false);
                response.put("message", "验证码错误或已过期");
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "验证码验证失败：" + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
        
        return ResponseEntity.ok(response);
    }
}