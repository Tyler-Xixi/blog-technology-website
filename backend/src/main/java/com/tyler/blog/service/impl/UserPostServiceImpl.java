package com.tyler.blog.service.impl;

import com.tyler.blog.entity.UserPost;
import com.tyler.blog.repository.UserPostRepository;
import com.tyler.blog.service.UserPostService;
import com.tyler.blog.utils.CosUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;
import java.util.Optional;

@Service

public class UserPostServiceImpl implements UserPostService {

    private static final Logger logger = LoggerFactory.getLogger(UserPostServiceImpl.class);
    @Autowired
    private UserPostRepository userPostRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private CosUtils cosUtils;
    
    @Value("${tencent.cos.bucket-name:}")
    private String bucketName;
    
    @Value("${tencent.cos.region:}")
    private String region;
    
    @Value("${amap.api-key:}")
    private String amapApiKey;

    @Override
    public List<UserPost> getAllUsers(){
        return userPostRepository.findAll();
    }

    @Override
    public Optional<UserPost> getUserPostById(Long id){
        Optional<UserPost> user = userPostRepository.findById(id);
        if (!user.isPresent()){
            logger.warn("UserPost id {} not found", id);
        }
        return user;
    }

    @Override
    public void deleteUserName(String username){
        if(userPostRepository.existsByUserName(username)){
            userPostRepository.deleteByUserName(username);
            logger.info("UserName {} deleted", username);
        }else {
            logger.warn("UserName {} not found", username);
        }
    }
    
    @Override
    public void deleteById(Long id){
        Optional<UserPost> user = userPostRepository.findById(id);
        if(user.isPresent()){
            userPostRepository.deleteById(id);
            logger.info("User id {} deleted", id);
        }else {
            logger.warn("User id {} not found", id);
        }
    }

    @Override
    public boolean isUserNameExist(String username){
        boolean exists = userPostRepository.existsByUserName(username);
       if(!exists){
           logger.warn("UserName {} not found", username);
       }else{
           logger.info("UserName {} found", username);
       }
        return exists;
    }

    @Override
    public boolean isEmailExist(String email){
        boolean exists = userPostRepository.existsByEmail(email);
       if(!exists){
           logger.warn("Email {} not found", email);
       }else{
           logger.info("Email {} found", email);
       }
        return exists;
    }

    @Override
    public List<UserPost> searchUsersByUsername(String username) {
        return userPostRepository.findByUserNameContaining(username);
    }

    @Override
    public UserPost registerUser(UserPost userPost) {
        // 调用重载方法，IP参数为null
        return registerUser(userPost, null);
    }
    
    @Override
    public UserPost registerUser(UserPost userPost, String ip) {
        // 检查用户名是否已存在
        if (userPostRepository.existsByUserName(userPost.getUserName())) {
            logger.warn("UserName {} already exists", userPost.getUserName());
            throw new IllegalArgumentException("用户名已存在");
        }
        
        // 检查邮箱是否已存在
        if (userPostRepository.existsByEmail(userPost.getEmail())) {
            logger.warn("Email {} already exists", userPost.getEmail());
            throw new IllegalArgumentException("邮箱已存在");
        }
        
        // 加密密码
        String encryptedPassword = passwordEncoder.encode(userPost.getPassword());
        userPost.setPassword(encryptedPassword);
        logger.info("Password encrypted for user {}", userPost.getUserName());
        
        // 设置登录次数为1（第一次注册算第一次登录）
        userPost.setLoginCount(1);
        logger.info("Set login count to 1 for new user {}", userPost.getUserName());
        
        // 设置创建时间为当前时间
        userPost.setCreateTime(new java.util.Date());
        logger.info("Set create time to current time for new user {}", userPost.getUserName());
        
        // 处理IP和IP归属地
        if (ip != null) {
            // 处理IP地址格式，将IPv6本地回环地址转换为IPv4格式
            String processedIp = processIpAddress(ip);
            userPost.setIp(processedIp);
            logger.info("Set IP address {} for user {}", processedIp, userPost.getUserName());
            String ipLocation = getIpLocation(processedIp);
            userPost.setIpLocation(ipLocation);
            logger.info("Set IP location {} for user {} with IP {}", ipLocation, userPost.getUserName(), processedIp);
        }
        
        // 保存用户信息
        UserPost savedUser = userPostRepository.save(userPost);
        logger.info("User {} registered successfully", savedUser.getUserName());
        return savedUser;
    }
    
    /**
     * 处理IP地址格式，将IPv6本地回环地址转换为IPv4格式
     * @param ip IP地址
     * @return 处理后的IP地址
     */
    private String processIpAddress(String ip) {
        // 处理IPv6本地回环地址，转换为IPv4格式
        if (ip != null && (ip.equals("0:0:0:0:0:0:0:1") || ip.equals("::1"))) {
            String ipv4Address = "127.0.0.1";
            logger.info("Converted IPv6 loopback address {} to IPv4: {}", ip, ipv4Address);
            return ipv4Address;
        }
        return ip;
    }
    
    /**
     * 获取IP归属地
     * @param ip IP地址
     * @return IP归属地
     */
    private String getIpLocation(String ip) {
        // 处理IP地址格式
        ip = processIpAddress(ip);
        
        // 这里实现IP归属地查询逻辑
        // 优先使用高德地图API获取真实IP归属地
        logger.info("Getting IP location for {}", ip);
        
        // 对于本地网络和局域网IP，直接返回固定值
        if (ip.startsWith("192.168.") || ip.equals("127.0.0.1")) {
            return "本地网络";
        } else if (ip.startsWith("10.") || ip.startsWith("172.16.")) {
            return "局域网";
        } else if (ip.contains(":")) {
            // 对于其他IPv6地址，暂时返回未知地区
            return "未知地区";
        }
        
        // 调用高德地图API获取公网IP归属地
        try {
            // 注意：API密钥从配置文件读取
            String url = "https://restapi.amap.com/v3/ip?key=" + amapApiKey + "&ip=" + ip;
            
            // 使用RestTemplate发送HTTP请求
            org.springframework.web.client.RestTemplate restTemplate = new org.springframework.web.client.RestTemplate();
            org.springframework.http.ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
            
            // 解析JSON响应
            com.fasterxml.jackson.databind.ObjectMapper objectMapper = new com.fasterxml.jackson.databind.ObjectMapper();
            java.util.Map<String, Object> resultMap = objectMapper.readValue(response.getBody(), java.util.Map.class);
            
            // 检查响应状态
            String status = (String) resultMap.get("status");
            if ("1".equals(status)) {
                // 解析省份和城市
                String province = (String) resultMap.get("province");
                String city = (String) resultMap.get("city");
                
                // 构建归属地信息
                StringBuilder location = new StringBuilder();
                if (province != null && !"[]".equals(province)) {
                    location.append(province);
                }
                if (city != null && !"[]".equals(city) && !city.equals(province)) {
                    location.append(city);
                }
                
                // 如果解析到归属地信息，返回它
                if (location.length() > 0) {
                    logger.info("Got IP location {} for IP {}", location.toString(), ip);
                    return location.toString();
                }
            }
            
            // 如果API调用失败或未获取到归属地信息，返回未知地区
            logger.warn("Failed to get IP location from API, using default");
            return "未知地区";
        } catch (Exception e) {
            logger.error("Failed to get IP location: {}", e.getMessage());
            return "未知地区";
        }
    }
    
    /**
     * 用户登录（带IP信息）
     * @param username 用户名或邮箱
     * @param password 密码
     * @param ip 用户IP地址
     * @return 登录成功的用户信息
     */
    @Override
    public UserPost loginUser(String username, String password, String ip) {
        // 查找用户：首先尝试通过用户名查找，如果找不到再尝试通过邮箱查找
        Optional<UserPost> optionalUser = userPostRepository.findByUserName(username);
        if (!optionalUser.isPresent()) {
            logger.info("Trying to find user by email: {}", username);
            optionalUser = userPostRepository.findByEmail(username);
            if (!optionalUser.isPresent()) {
                logger.warn("User not found during login with username/email: {}", username);
                throw new IllegalArgumentException("用户名或密码错误");
            }
        }
        
        UserPost userPost = optionalUser.get();
        
        // 验证密码
        if (!passwordEncoder.matches(password, userPost.getPassword())) {
            logger.warn("Password mismatch for user {}", userPost.getUserName());
            throw new IllegalArgumentException("用户名或密码错误");
        }
        
        // 密码正确，更新登录次数
        int currentLoginCount = userPost.getLoginCount() != null ? userPost.getLoginCount() : 0;
        userPost.setLoginCount(currentLoginCount + 1);
        
        // 检查 createTime 是否为空，如果为空则设置为当前时间
        if (userPost.getCreateTime() == null) {
            userPost.setCreateTime(new java.util.Date());
            logger.info("Set create time to current time for user {}", userPost.getUserName());
        }
        
        // 更新IP和IP归属地信息
        if (ip != null) {
            // 处理IP地址格式，将IPv6本地回环地址转换为IPv4格式
            String processedIp = processIpAddress(ip);
            userPost.setIp(processedIp);
            logger.info("Set IP address {} for user {}", processedIp, userPost.getUserName());
            String ipLocation = getIpLocation(processedIp);
            userPost.setIpLocation(ipLocation);
            logger.info("Set IP location {} for user {} with IP {}", ipLocation, userPost.getUserName(), processedIp);
        }
        
        // 设置登录时间为当前系统时间
        userPost.setLoginTime(new java.util.Date());
        logger.info("Set login time to current time for user {}", userPost.getUserName());
        
        // 保存用户信息并返回更新后的对象
        UserPost savedUser = userPostRepository.save(userPost);
        logger.info("User {} logged in successfully, login count updated to {}", savedUser.getUserName(), savedUser.getLoginCount());
        
        return savedUser;
    }
    
    /**
     * 用户登录
     * @param username 用户名或邮箱
     * @param password 密码
     * @return 登录成功的用户信息
     */
    @Override
    public UserPost loginUser(String username, String password) {
        return loginUser(username, password, null);
    }
    
    /**
     * 重置密码
     * @param email 邮箱
     * @param newPassword 新密码
     */
    @Override
    @Transactional
    public void resetPassword(String email, String newPassword) {
        // 检查邮箱是否存在
        if (!userPostRepository.existsByEmail(email)) {
            logger.warn("Email {} not found", email);
            throw new IllegalArgumentException("邮箱不存在");
        }
        
        // 加密新密码
        String encryptedPassword = passwordEncoder.encode(newPassword);
        
        // 更新用户密码
        try {
            userPostRepository.updatePasswordByEmail(email, encryptedPassword);
            logger.info("Password reset successfully for email {}", email);
        } catch (Exception e) {
            logger.error("Failed to update password for email {}: {}", email, e.getMessage());
            throw new RuntimeException("密码更新失败", e);
        }
    }
    
    /**
     * 更新用户信息
     * @param userId 用户ID
     * @param username 用户名
     * @param gender 性别
     * @param birthday 生日
     * @param personalProfile 个人简介
     * @return 更新后的用户信息
     */
    @Override
    @Transactional
    public UserPost updateUserInfo(Long userId, String username, Integer gender, String birthday, String personalProfile) {
        // 查找用户
        Optional<UserPost> optionalUser = userPostRepository.findById(userId);
        if (!optionalUser.isPresent()) {
            logger.warn("User not found with id: {}", userId);
            throw new IllegalArgumentException("用户不存在");
        }
        
        UserPost userPost = optionalUser.get();
        
        // 更新用户信息
        if (username != null && !username.isEmpty()) {
            // 检查用户名长度
            if (username.length() > 10) {
                logger.warn("Username {} is too long ({} characters)", username, username.length());
                throw new IllegalArgumentException("用户名长度不能超过10个字符");
            }
            // 检查用户名是否已被其他用户使用
            Optional<UserPost> existingUser = userPostRepository.findByUserName(username);
            if (existingUser.isPresent() && !existingUser.get().getId().equals(userId)) {
                logger.warn("Username {} already exists", username);
                throw new IllegalArgumentException("用户名已存在");
            }
            userPost.setUserName(username);
            logger.info("Updated username to {} for user id {}", username, userId);
        }
        
        if (gender != null) {
            userPost.setGender(gender);
            logger.info("Updated gender to {} for user id {}", gender, userId);
        }
        
        if (birthday != null && !birthday.isEmpty()) {
            userPost.setBirthday(birthday);
            logger.info("Updated birthday to {} for user id {}", birthday, userId);
        }
        
        if (personalProfile != null) {
            userPost.setPersonalProfile(personalProfile);
            logger.info("Updated personal profile for user id {}", userId);
        }
        
        // 保存更新后的用户信息
        UserPost updatedUser = userPostRepository.save(userPost);
        logger.info("User info updated successfully for user id {}", userId);
        
        return updatedUser;
    }

    /**
     * 上传用户头像
     * @param userId 用户ID
     * @param avatar 头像文件
     * @return 上传后的头像URL
     */
    @Override
    @Transactional
    public String uploadAvatar(Long userId, MultipartFile avatar) {
        try {
            // 检查用户是否存在
            Optional<UserPost> userPostOptional = userPostRepository.findById(userId);
            if (!userPostOptional.isPresent()) {
                logger.warn("User not found with id: {}", userId);
                throw new IllegalArgumentException("用户不存在");
            }
            
            // 检查头像文件是否为空
            if (avatar.isEmpty()) {
                logger.warn("Avatar file is empty");
                throw new IllegalArgumentException("头像文件不能为空");
            }
            
            // 检查COS配置是否存在
            if (bucketName == null || bucketName.isEmpty()) {
                logger.error("COS configuration is not set");
                throw new RuntimeException("COS配置未设置，无法上传头像");
            }
            
            // 获取用户当前的头像URL
            UserPost userPost = userPostOptional.get();
            String oldAvatarUrl = userPost.getAvatarUrl();
            
            // 如果用户已有头像，删除旧头像
            if (oldAvatarUrl != null && !oldAvatarUrl.isEmpty()) {
                try {
                    // 从URL中提取COS对象名称
                    String oldObjectName = extractObjectNameFromUrl(oldAvatarUrl);
                    if (oldObjectName != null && !oldObjectName.isEmpty()) {
                        // 删除旧头像文件
                        cosUtils.deleteFile(oldObjectName);
                        logger.info("Deleted old avatar file: {}", oldObjectName);
                    }
                } catch (Exception e) {
                    // 删除旧头像失败不影响新头像上传
                    logger.warn("Failed to delete old avatar file: {}", e.getMessage());
                }
            }
            
            // 生成文件名
            String originalFilename = avatar.getOriginalFilename();
            String fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
            String objectName = "UserProfile/UserAvatarImage/"+userId+"/" + System.currentTimeMillis() + fileExtension;
            logger.info("Generated object name: {}", objectName);
            
            // 上传文件到COS存储桶
            byte[] fileBytes = avatar.getBytes();
            String avatarUrl = cosUtils.uploadFile(fileBytes, objectName.substring(objectName.lastIndexOf("/") + 1), "UserProfile/UserAvatarImage/" + userId);
            logger.info("Uploaded avatar file to COS bucket: {}", bucketName);
            
            // 更新用户头像URL
            userPost.setAvatarUrl(avatarUrl);
            userPostRepository.save(userPost);
            logger.info("Updated avatar URL for user id: {}", userId);
            
            return avatarUrl;
        } catch (IOException e) {
            logger.error("Failed to upload avatar file: {}", e.getMessage());
            throw new RuntimeException("文件上传失败", e);
        } catch (Exception e) {
            logger.error("Failed to upload avatar: {}", e.getMessage());
            throw new RuntimeException("头像上传失败", e);
        }
    }

    /**
     * 更新用户背景图片URL
     * @param userId 用户ID
     * @param imageUrl 原始图片URL
     * @return 更新后的用户信息
     */
    @Override
    @Transactional
    public UserPost updateBackUrl(Long userId, String imageUrl) {
        try {
            // 检查用户是否存在
            Optional<UserPost> userPostOptional = userPostRepository.findById(userId);
            if (!userPostOptional.isPresent()) {
                logger.warn("User not found with id: {}", userId);
                throw new IllegalArgumentException("用户不存在");
            }
            
            // 获取用户信息
            UserPost userPost = userPostOptional.get();
            
            // 检查COS配置是否存在
            if (bucketName == null || bucketName.isEmpty()) {
                logger.error("COS configuration is not set");
                throw new RuntimeException("COS配置未设置，无法上传背景图片");
            }
            
            // 删除用户之前的背景图片（如果存在）
            String oldBackUrl = userPost.getBackUrl();
            if (oldBackUrl != null && !oldBackUrl.isEmpty()) {
                try {
                    // 从URL中提取COS对象名称（更灵活的方式）
                    String oldObjectName = extractObjectNameFromUrl(oldBackUrl);
                    if (oldObjectName != null && !oldObjectName.isEmpty()) {
                        // 删除旧背景图片文件
                        cosUtils.deleteFile(oldObjectName);
                        logger.info("Deleted old background image file: {}", oldObjectName);
                    } else {
                        logger.warn("Failed to extract object name from old back URL: {}", oldBackUrl);
                    }
                } catch (Exception e) {
                    // 删除旧背景图片失败不影响新背景图片上传
                    logger.warn("Failed to delete old background image file: {}", e.getMessage());
                }
            }

            // 下载图片（带重试机制）
            byte[] imageBytes = null;
            int maxRetries = 3;
            int retryCount = 0;
            
            while (retryCount < maxRetries) {
                try {
                    imageBytes = downloadImage(imageUrl);
                    logger.info("Downloaded image from URL: {}", imageUrl);
                    break;
                } catch (Exception e) {
                    retryCount++;
                    logger.warn("Failed to download image (attempt {}/{}): {}", retryCount, maxRetries, e.getMessage());
                    if (retryCount >= maxRetries) {
                        throw new RuntimeException("图片下载失败，已达到最大重试次数", e);
                    }
                    // 等待一段时间后重试
                    Thread.sleep(1000 * retryCount);
                }
            }
            
            // 生成文件名
            String fileExtension = getFileExtensionFromUrl(imageUrl);
            String objectName = "UserProfile/UserBackImage/"+userId+"/" + System.currentTimeMillis() + fileExtension;
            logger.info("Generated object name: {}", objectName);
            
            // 上传文件到COS存储桶
            String backUrl = cosUtils.uploadFile(imageBytes, objectName.substring(objectName.lastIndexOf("/") + 1), "UserProfile/UserBackImage/" + userId);
            logger.info("Uploaded background image to COS bucket: {}", bucketName);
            
            // 更新背景图片URL
            userPost.setBackUrl(backUrl);
            logger.info("Updated back URL to {} for user id {}", backUrl, userId);
            
            // 保存更新后的用户信息
            UserPost updatedUser = userPostRepository.save(userPost);
            logger.info("Back URL updated successfully for user id: {}", userId);
            
            return updatedUser;
        } catch (IllegalArgumentException e) {
            logger.error("Invalid argument when updating back URL: {}", e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            logger.error("Runtime error when updating back URL: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Failed to update back URL: {}", e.getMessage());
            throw new RuntimeException("背景图片URL更新失败", e);
        }
    }

    // 辅助方法：从URL中提取对象名称
    private String extractObjectNameFromUrl(String url) {
        // 尝试从不同位置提取对象名称
        try {
            // 解析URL
            URL parsedUrl = new URL(url);
            // 获取路径部分（包含所有路径和文件名）
            String path = parsedUrl.getPath();
            // 移除开头的斜杠
            if (path.startsWith("/")) {
                path = path.substring(1);
            }
            // 检查路径是否有效
            if (!path.isEmpty() && path.contains(".")) {
                return path;
            }
        } catch (Exception e) {
            logger.warn("Failed to parse URL: {}", e.getMessage());
            // 备用方案：尝试从URL中提取路径
            int bucketIndex = url.indexOf(".myqcloud.com/");
            if (bucketIndex > -1) {
                String path = url.substring(bucketIndex + ".myqcloud.com/".length());
                if (!path.isEmpty() && path.contains(".")) {
                    return path;
                }
            }
        }
        return null;
    }

    /**
     * 下载图片从指定URL
     * @param imageUrl 图片URL
     * @return 图片字节数组
     * @throws IOException 下载异常
     */
    private byte[] downloadImage(String imageUrl) throws IOException {
        URL url = new URL(imageUrl);
        HttpURLConnection connection = null;
        InputStream inputStream = null;
        
        try {
            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(15000); // 增加连接超时时间
            connection.setReadTimeout(20000);   // 增加读取超时时间
            connection.setInstanceFollowRedirects(true); // 自动跟随重定向
            connection.setUseCaches(false); // 禁用缓存
            
            // 添加请求头，模拟浏览器请求，绕过某些网站的访问限制
            connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36");
            connection.setRequestProperty("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,*/*;q=0.8");
            connection.setRequestProperty("Accept-Language", "zh-CN,zh;q=0.8,en-US;q=0.5,en;q=0.3");
            connection.setRequestProperty("Referer", imageUrl);
            connection.setRequestProperty("Connection", "keep-alive");
            
            // 检查响应码
            int responseCode = connection.getResponseCode();
            if (responseCode >= 200 && responseCode < 300) {
                inputStream = connection.getInputStream();
                // 使用缓冲流读取数据，提高性能
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
                byte[] buffer = new byte[4096];
                int bytesRead;
                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, bytesRead);
                }
                return outputStream.toByteArray();
            } else {
                throw new IOException("HTTP error code: " + responseCode);
            }
        } finally {
            // 确保资源正确关闭
            if (inputStream != null) {
                try {
                    inputStream.close();
                } catch (Exception e) {
                    logger.warn("Failed to close input stream: {}", e.getMessage());
                }
            }
            if (connection != null) {
                try {
                    connection.disconnect();
                } catch (Exception e) {
                    logger.warn("Failed to disconnect connection: {}", e.getMessage());
                }
            }
        }
    }

    /**
     * 从URL获取文件扩展名
     * @param url 图片URL
     * @return 文件扩展名（包含点号）
     */
    private String getFileExtensionFromUrl(String url) {
        int lastDotIndex = url.lastIndexOf('.');
        int lastSlashIndex = url.lastIndexOf('/');
        if (lastDotIndex > lastSlashIndex) {
            String extension = url.substring(lastDotIndex);
            // 确保扩展名长度合理，避免包含查询参数
            if (extension.length() <= 10) {
                return extension;
            }
        }
        return ".jpg"; // 默认扩展名
    }



    /**
     * 根据文件扩展名获取内容类型
     * @param extension 文件扩展名
     * @return 内容类型
     */
    private String getContentType(String extension) {
        switch (extension.toLowerCase()) {
            case ".jpg":
            case ".jpeg":
                return "image/jpeg";
            case ".png":
                return "image/png";
            case ".gif":
                return "image/gif";
            case ".webp":
                return "image/webp";
            case ".bmp":
                return "image/bmp";
            default:
                return "image/jpeg";
        }
    }

    @Override
    public String testCosConfig() {
        return cosUtils.getConfigStatus();
    }

}