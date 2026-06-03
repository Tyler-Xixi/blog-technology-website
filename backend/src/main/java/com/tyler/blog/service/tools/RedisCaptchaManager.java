package com.tyler.blog.service.tools;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
public class RedisCaptchaManager {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private static final String CAPTCHA_PREFIX = "captcha:";
    private static final int CAPTCHA_EXPIRE_TIME = 300; // 5分钟过期（秒）

    /**
     * 生成验证码ID并存储验证码
     */
    public String storeCaptcha(String captchaText) {
        String captchaId = UUID.randomUUID().toString();
        String key = CAPTCHA_PREFIX + captchaId;
        
        // 存储验证码到Redis，设置过期时间
        redisTemplate.opsForValue().set(key, captchaText, CAPTCHA_EXPIRE_TIME, TimeUnit.SECONDS);
        
        return captchaId;
    }

    /**
     * 验证并移除验证码
     */
    public boolean validateAndRemoveCaptcha(String captchaId, String userInput) {
        String key = CAPTCHA_PREFIX + captchaId;
        
        // 从Redis获取验证码
        String storedCaptcha = (String) redisTemplate.opsForValue().get(key);
        
        if (storedCaptcha == null) {
            return false; // 验证码不存在或已过期
        }
        
        boolean isValid = storedCaptcha.equalsIgnoreCase(userInput);
        
        if (isValid) {
            // 验证成功后删除验证码（一次性使用）
            redisTemplate.delete(key);
        }
        
        return isValid;
    }

    /**
     * 仅验证验证码（不删除）
     */
    public boolean validateCaptcha(String captchaId, String userInput) {
        String key = CAPTCHA_PREFIX + captchaId;
        
        // 从Redis获取验证码
        String storedCaptcha = (String) redisTemplate.opsForValue().get(key);
        
        if (storedCaptcha == null) {
            return false; // 验证码不存在或已过期
        }
        
        return storedCaptcha.equalsIgnoreCase(userInput);
    }
    
    /**
     * 删除指定的验证码
     */
    public void removeCaptcha(String captchaId) {
        String key = CAPTCHA_PREFIX + captchaId;
        redisTemplate.delete(key);
    }
}