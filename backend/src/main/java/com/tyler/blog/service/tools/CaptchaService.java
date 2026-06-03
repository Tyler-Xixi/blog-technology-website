package com.tyler.blog.service.tools;

import com.tyler.blog.util.CaptchaUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.Random;

@Service
public class CaptchaService {

    private static final int WIDTH = 120;
    private static final int HEIGHT = 40;
    private static final int CODE_LENGTH = 4;

    private final Random random = new Random();

    @Autowired
    private RedisCaptchaManager redisCaptchaManager;

    /**
     * 生成验证码图片和ID
     */
    public CaptchaVO generateCaptcha() {
        // 创建内存图像
        BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();

        // 设置抗锯齿，使文字更平滑
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // 绘制渐变背景
        drawGradientBackground(g);

        // 绘制干扰元素
        drawInterferenceElements(g);

        // 生成随机验证码文本
        String captchaText = CaptchaUtils.generateCaptcha(CODE_LENGTH);

        // 绘制验证码文本
        drawCaptchaText(g, captchaText);

        // 释放图形资源
        g.dispose();

        // 将图片转换为Base64编码
        String base64Image = convertToBase64(image);

        // 存储验证码并获取ID
        String captchaId = redisCaptchaManager.storeCaptcha(captchaText);

        return new CaptchaVO(captchaId, captchaText, base64Image);
    }

    /**
     * 绘制渐变背景
     */
    private void drawGradientBackground(Graphics2D g) {
        // 创建线性渐变
        GradientPaint gradient = new GradientPaint(
            0, 0, new Color(245, 247, 250),
            WIDTH, HEIGHT, new Color(220, 225, 230)
        );
        g.setPaint(gradient);
        g.fillRect(0, 0, WIDTH, HEIGHT);
    }

    /**
     * 绘制干扰元素
     */
    private void drawInterferenceElements(Graphics2D g) {
        // 绘制干扰线
        drawInterferenceLines(g);
        
        // 绘制干扰点
        drawInterferenceDots(g);
        
        // 绘制干扰几何图形
        drawInterferenceShapes(g);
    }

    /**
     * 绘制干扰线
     */
    private void drawInterferenceLines(Graphics2D g) {
        // 使用不同颜色和粗细的干扰线
        Color[] lineColors = {new Color(180, 190, 200), new Color(160, 170, 180), new Color(140, 150, 160)};
        
        for (int i = 0; i < 8; i++) {
            g.setColor(lineColors[random.nextInt(lineColors.length)]);
            g.setStroke(new BasicStroke(1 + random.nextFloat() * 1.5f));
            int x1 = random.nextInt(WIDTH);
            int y1 = random.nextInt(HEIGHT);
            int x2 = random.nextInt(WIDTH);
            int y2 = random.nextInt(HEIGHT);
            g.drawLine(x1, y1, x2, y2);
        }
    }

    /**
     * 绘制干扰点
     */
    private void drawInterferenceDots(Graphics2D g) {
        g.setColor(new Color(180, 190, 200, 100));
        for (int i = 0; i < 50; i++) {
            int x = random.nextInt(WIDTH);
            int y = random.nextInt(HEIGHT);
            int size = random.nextInt(3) + 1;
            g.fillOval(x, y, size, size);
        }
    }

    /**
     * 绘制干扰几何图形
     */
    private void drawInterferenceShapes(Graphics2D g) {
        Color[] shapeColors = {new Color(200, 210, 220, 80), new Color(180, 190, 200, 80)};
        
        // 绘制一些小的几何图形
        for (int i = 0; i < 5; i++) {
            g.setColor(shapeColors[random.nextInt(shapeColors.length)]);
            int x = random.nextInt(WIDTH - 20);
            int y = random.nextInt(HEIGHT - 20);
            int size = random.nextInt(15) + 5;
            
            switch (random.nextInt(3)) {
                case 0: // 圆形
                    g.fillOval(x, y, size, size);
                    break;
                case 1: // 矩形
                    g.fillRect(x, y, size, size);
                    break;
                case 2: // 三角形
                    int[] xPoints = {x, x + size, x + size / 2};
                    int[] yPoints = {y, y, y + size};
                    g.fillPolygon(xPoints, yPoints, 3);
                    break;
            }
        }
    }

    /**
     * 绘制验证码文本
     */
    private void drawCaptchaText(Graphics2D g, String captchaText) {
        // 使用更美观的字体组合
        String[] fonts = {"Arial", "Courier New", "Georgia", "Times New Roman", "Verdana"};
        
        // 使用更和谐的颜色方案
        Color[] colors = {
            new Color(60, 100, 180), // 深蓝色
            new Color(200, 80, 50),  // 深红色
            new Color(40, 120, 80),  // 深绿色
            new Color(180, 120, 40), // 深橙色
            new Color(120, 60, 160)  // 深紫色
        };
        
        // 绘制每个字符
        for (int i = 0; i < captchaText.length(); i++) {
            char ch = captchaText.charAt(i);
            
            // 随机选择字体
            g.setFont(new Font(fonts[random.nextInt(fonts.length)], Font.BOLD, 22 + random.nextInt(3)));
            
            // 随机选择颜色
            g.setColor(colors[random.nextInt(colors.length)]);
            
            // 设置旋转角度，使字符有不同的倾斜
            double angle = (random.nextDouble() - 0.5) * 0.5; // -0.25到0.25弧度
            g.rotate(angle, 25 + i * 22, 28);
            
            // 绘制字符，添加随机位置偏移
            g.drawString(String.valueOf(ch), 25 + i * 22, 28 + random.nextInt(8) - 4);
            
            // 恢复旋转
            g.rotate(-angle, 25 + i * 22, 28);
        }
    }

    /**
     * 将BufferedImage转换为Base64编码
     */
    private String convertToBase64(BufferedImage image) {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            ImageIO.write(image, "png", baos);
            byte[] imageBytes = baos.toByteArray();
            return Base64.getEncoder().encodeToString(imageBytes);
        } catch (IOException e) {
            throw new RuntimeException("Failed to convert image to Base64", e);
        }
    }

    /**
     * 验证验证码是否正确（验证后删除，一次性使用）
     */
    public boolean validateAndRemoveCaptcha(String captchaId, String userInput) {
        return redisCaptchaManager.validateAndRemoveCaptcha(captchaId, userInput);
    }

    /**
     * 验证验证码是否正确（仅验证，不删除）
     */
    public boolean validateCaptcha(String captchaId, String userInput) {
        return redisCaptchaManager.validateCaptcha(captchaId, userInput);
    }
}