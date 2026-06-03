package com.tyler.blog.service.tools;

import com.tyler.blog.entity.Email;
import com.tyler.blog.repository.EmailRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
public class EmailSenderService {

    private static final Logger logger = LoggerFactory.getLogger(EmailSenderService.class);

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private EmailRepository emailRepository;

    @Async
    public void sendEmailAsync(String email, String code) {
        logger.info("开始异步发送邮件到: {}", email);
        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
            
            helper.setFrom("TxBlog <tylerxixi2003@163.com>");
            helper.setTo(email);
            helper.setSubject("TxBlog注册验证码");
            
            String imageUrl = "";
            Email emailConfig = emailRepository.findById(1L).orElse(null);
            if (emailConfig != null && emailConfig.getEmailImage() != null && !emailConfig.getEmailImage().isEmpty()) {
                imageUrl = emailConfig.getEmailImage();
                logger.info("使用邮件图片URL: {}", imageUrl);
            } else {
                logger.warn("未配置邮件图片");
            }
            
            String htmlContent = "<!DOCTYPE html>\n" +
                "<html>\n" +
                "<head>\n" +
                "    <meta charset=\"UTF-8\">\n" +
                "    <title>邮箱验证码</title>\n" +
                "    <style>\n" +
                "        body {\n" +
                "            font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;\n" +
                "            background-color: #ffffff;\n" +
                "            margin: 0;\n" +
                "            padding: 40px 20px;\n" +
                "        }\n" +
                "        .email-container {\n" +
                "            max-width: 600px;\n" +
                "            margin: 0 auto;\n" +
                "            text-align: center;\n" +
                "        }\n" +
                "        .header-image {\n" +
                "            margin-bottom: 30px;\n" +
                "        }\n" +
                "        .header-image img {\n" +
                "            max-width: 100%;\n" +
                "            height: auto;\n" +
                "        }\n" +
                "        .greeting {\n" +
                "            font-size: 16px;\n" +
                "            color: #333;\n" +
                "            border-top: 1px solid #e0e0e0;\n" +
                "            padding-top: 15px;\n" +
                "            margin-bottom: 40px;\n" +
                "        }\n" +
                "        .greeting a {\n" +
                "            color: #0066cc;\n" +
                "            text-decoration: none;\n" +
                "            font-weight: 600;\n" +
                "        }\n" +
                "        .prompt {\n" +
                "            font-size: 14px;\n" +
                "            color: #333;\n" +
                "            margin-bottom: 30px;\n" +
                "        }\n" +
                "        .code-text {\n" +
                "            color: #2d3748;\n" +
                "            font-size: 40px;\n" +
                "            font-weight: bold;\n" +
                "            letter-spacing: 8px;\n" +
                "            margin: 32px 0;\n" +
                "        }\n" +
                "        .note {\n" +
                "            font-size: 14px;\n" +
                "            color: #666;\n" +
                "            margin-top: 40px;\n" +
                "        }\n" +
                "        .foot {\n" +
                "            font-size: 12px;\n" +
                "            color: #999;\n" +
                "            border-top: 1px solid #e0e0e0;\n" +
                "            padding-top: 15px;\n" +
                "            margin-top: 40px;\n" +
                "        }\n" +
                "    </style>\n" +
                "</head>\n" +
                "<body>\n" +
                "    <div class=\"email-container\">\n" +
                (imageUrl.isEmpty() ? "" : "        <div class=\"header-image\">\n            <img src=\"" + imageUrl + "\" alt=\"TxBlog\">\n        </div>\n") +
                "        <div class=\"greeting\">\n" +
                "            你好，<a href=\"mailto:" + email + "\">" + email + "</a>\n" +
                "        </div>\n" +
                "        <div class=\"prompt\">\n" +
                "            你的邮箱验证码为：\n" +
                "        </div>" +
                "        <div class=\"code-text\">" + code + "</div>\n" +
                "        <div class=\"note\">\n" +
                "            5分钟内有效，请勿向他人泄漏\n" +
                "        </div>\n" +
                "        <div class=\"foot\">\n" +
                "            © 2026 TxBlog. All rights reserved.\n" +
                "        </div>\n" +
                "    </div>\n" +
                "</body>\n" +
                "</html>";
            
            helper.setText(htmlContent, true);
            
            mailSender.send(mimeMessage);
            logger.info("邮件发送成功到: {}", email);
        } catch (MessagingException e) {
            logger.error("邮件发送失败到邮箱: {}", email, e);
        } catch (Exception e) {
            logger.error("邮件发送失败到邮箱: {}", email, e);
        }
    }

    @Async
    public void sendSimpleEmail(String to, String subject, String content) {
        logger.info("开始发送简单文本邮件到: {}", to);
        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
            
            helper.setFrom("TxBlog <tylerxixi2003@163.com>");
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(content, false);
            
            mailSender.send(mimeMessage);
            logger.info("简单文本邮件发送成功到: {}", to);
        } catch (MessagingException e) {
            logger.error("简单文本邮件发送失败到邮箱: {}", to, e);
        } catch (Exception e) {
            logger.error("简单文本邮件发送失败到邮箱: {}", to, e);
        }
    }
}
