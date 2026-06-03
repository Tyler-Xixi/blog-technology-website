package com.tyler.blog.utils;

import com.qcloud.cos.COSClient;
import com.qcloud.cos.ClientConfig;
import com.qcloud.cos.auth.BasicCOSCredentials;
import com.qcloud.cos.auth.COSCredentials;
import com.qcloud.cos.http.HttpProtocol;
import com.qcloud.cos.model.CannedAccessControlList;
import com.qcloud.cos.model.ObjectMetadata;
import com.qcloud.cos.region.Region;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.UUID;

@Component
public class CosUtils {

    @Value("${tencent.cos.region:}")
    private String region;
    
    @Value("${tencent.cos.secret-id:}")
    private String secretId;
    
    @Value("${tencent.cos.secret-key:}")
    private String secretKey;
    
    @Value("${tencent.cos.bucket-name:}")
    private String bucketName;

    private COSClient getCOSClient() {
        COSCredentials cred = new BasicCOSCredentials(secretId, secretKey);
        ClientConfig clientConfig = new ClientConfig(new Region(region));
        clientConfig.setHttpProtocol(HttpProtocol.https);
        return new COSClient(cred, clientConfig);
    }

    private String getBaseUrl() {
        return "https://" + bucketName + ".cos." + region + ".myqcloud.com/";
    }

    public String uploadBase64Image(String base64Image, String folder) throws IOException {
        if (region.isEmpty() || secretId.isEmpty() || secretKey.isEmpty() || bucketName.isEmpty()) {
            throw new RuntimeException("COS配置未完成");
        }

        String base64Data = base64Image;
        if (base64Image.startsWith("data:image/")) {
            String[] parts = base64Image.split(",", 2);
            if (parts.length < 2) {
                throw new IllegalArgumentException("Invalid base64 image format");
            }
            base64Data = parts[1];
        }

        byte[] imageBytes;
        try {
            imageBytes = Base64.getDecoder().decode(base64Data);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid base64 data: " + e.getMessage());
        }

        String fileName = UUID.randomUUID().toString() + ".jpg";
        String objectName = folder + "/" + fileName;

        COSClient cosClient = null;
        try {
            cosClient = getCOSClient();
            ObjectMetadata metadata = new ObjectMetadata();
            metadata.setContentLength(imageBytes.length);
            metadata.setContentType("image/jpeg");
            cosClient.putObject(bucketName, objectName, new ByteArrayInputStream(imageBytes), metadata);
            
            return getBaseUrl() + objectName;
        } finally {
            if (cosClient != null) {
                cosClient.shutdown();
            }
        }
    }

    public String uploadFile(byte[] fileBytes, String fileName, String folder) throws IOException {
        if (region == null || region.isEmpty()) {
            throw new RuntimeException("COS region 未配置");
        }
        if (secretId == null || secretId.isEmpty()) {
            throw new RuntimeException("COS secret-id 未配置");
        }
        if (secretKey == null || secretKey.isEmpty()) {
            throw new RuntimeException("COS secret-key 未配置");
        }
        if (bucketName == null || bucketName.isEmpty()) {
            throw new RuntimeException("COS bucket-name 未配置");
        }

        String objectName = folder + "/" + fileName;

        COSClient cosClient = null;
        try {
            cosClient = getCOSClient();
            ObjectMetadata metadata = new ObjectMetadata();
            metadata.setContentLength(fileBytes.length);
            cosClient.putObject(bucketName, objectName, new ByteArrayInputStream(fileBytes), metadata);
            
            return getBaseUrl() + objectName;
        } finally {
            if (cosClient != null) {
                cosClient.shutdown();
            }
        }
    }

    private String getFileExtension(String fileName) {
        if (fileName == null || fileName.isEmpty()) {
            return "";
        }
        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex == -1 || dotIndex == fileName.length() - 1) {
            return "";
        }
        return fileName.substring(dotIndex + 1).toLowerCase();
    }
    
    public void deleteFile(String objectName) {
        if (region.isEmpty() || secretId.isEmpty() || secretKey.isEmpty() || bucketName.isEmpty()) {
            throw new RuntimeException("COS配置未完成");
        }
        
        COSClient cosClient = null;
        try {
            cosClient = getCOSClient();
            cosClient.deleteObject(bucketName, objectName);
        } finally {
            if (cosClient != null) {
                cosClient.shutdown();
            }
        }
    }
    
    public String getConfigStatus() {
        StringBuilder status = new StringBuilder();
        status.append("region: ").append(region == null ? "null" : (region.isEmpty() ? "empty" : "set")).append("; ");
        status.append("secretId: ").append(secretId == null ? "null" : (secretId.isEmpty() ? "empty" : "set(length=" + secretId.length() + ")")).append("; ");
        status.append("secretKey: ").append(secretKey == null ? "null" : (secretKey.isEmpty() ? "empty" : "set(length=" + secretKey.length() + ")")).append("; ");
        status.append("bucketName: ").append(bucketName == null ? "null" : (bucketName.isEmpty() ? "empty" : bucketName));
        return status.toString();
    }
}