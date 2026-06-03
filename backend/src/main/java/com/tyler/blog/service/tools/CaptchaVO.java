package com.tyler.blog.service.tools;

/**
 * 验证码值对象
 */
public class CaptchaVO {
    private String captchaId;
    private String captchaText;
    private String imageData;

    public CaptchaVO(String captchaId, String captchaText, String imageData) {
        this.captchaId = captchaId;
        this.captchaText = captchaText;
        this.imageData = imageData;
    }

    public String getCaptchaId() {
        return captchaId;
    }

    public void setCaptchaId(String captchaId) {
        this.captchaId = captchaId;
    }

    public String getCaptchaText() {
        return captchaText;
    }

    public void setCaptchaText(String captchaText) {
        this.captchaText = captchaText;
    }

    public String getImageData() {
        return imageData;
    }

    public void setImageData(String imageData) {
        this.imageData = imageData;
    }
}