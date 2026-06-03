package com.tyler.blog.service.tools;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Random;
import java.util.concurrent.TimeUnit;

@Service
public class EmailService {

    private static final Logger logger = LoggerFactory.getLogger(EmailService.class);

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private EmailSenderService emailSenderService;

    private static final String EMAIL_CODE_PREFIX = "email:code:";
    private static final int CODE_EXPIRE_TIME = 300;

    public String generateVerificationCode() {
        Random random = new Random();
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < 6; i++) {
            code.append(random.nextInt(10));
        }
        return code.toString();
    }

    public String sendVerificationCode(String email) {
        logger.info("开始发送验证码到邮箱: {}", email);
        
        String code = generateVerificationCode();
        logger.info("验证码已生成，准备发送到: {}", email);
        
        String key = EMAIL_CODE_PREFIX + email;
        redisTemplate.opsForValue().set(key, code, CODE_EXPIRE_TIME, TimeUnit.SECONDS);
        logger.info("验证码已保存到Redis，key: {}", key);
        
        emailSenderService.sendEmailAsync(email, code);
        
        return code;
    }

    public boolean verifyCode(String email, String code) {
        String key = EMAIL_CODE_PREFIX + email;
        String storedCode = (String) redisTemplate.opsForValue().get(key);
        return code != null && code.equals(storedCode);
    }

    public void sendSimpleMail(String to, String subject, String content) {
        logger.info("开始发送简单邮件到: {}", to);
        try {
            emailSenderService.sendSimpleEmail(to, subject, content);
            logger.info("简单邮件发送成功到: {}", to);
        } catch (Exception e) {
            logger.error("简单邮件发送失败到邮箱: {}", to, e);
            throw e;
        }
    }
}
