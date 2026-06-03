package com.tyler.blog.controller;
import com.tyler.blog.entity.UserPost;
import com.tyler.blog.service.tools.EmailService;
import com.tyler.blog.service.UserPostService;
import com.tyler.blog.utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import java.util.Optional;
import java.util.HashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author Administrator
 */

@RestController
@CrossOrigin(originPatterns = "*")
@RequestMapping({"/userPost", "/api/users"})
public class UserPostController {

    private static final Logger logger = LoggerFactory.getLogger(UserPostController.class);

    @Autowired
    private UserPostService userPostService;

    @Autowired
    private EmailService emailService;

    @Autowired
    private JwtUtils jwtUtils;

    // 注册接口
    @PostMapping(value = "/register")
    public ResponseEntity<Map<String, String>> registerUser(
            HttpServletRequest httpRequest,
            @RequestParam(value = "username", required = false) String username,
            @RequestParam(value = "email", required = false) String email,
            @RequestParam(value = "password", required = false) String password,
            @RequestParam(value = "verificationCode", required = false) String verificationCode,
            @RequestParam(value = "userimage", required = false) MultipartFile userimage) {
        try {
            // 从请求参数中提取参数
            if (username == null) {
                username = httpRequest.getParameter("username");
                email = httpRequest.getParameter("email");
                password = httpRequest.getParameter("password");
                verificationCode = httpRequest.getParameter("verificationCode");
            }
            
            // 验证参数完整性
            if (username == null || username.isEmpty() || password == null || password.isEmpty() || 
                email == null || email.isEmpty() || verificationCode == null || verificationCode.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "所有字段不能为空"));
            }
            // 检查用户名是否已存在
            if (userPostService.isUserNameExist(username)) {
                return ResponseEntity.badRequest().body(Map.of("error", "用户名已存在"));
            }          
            // 检查邮箱是否已存在
            if (userPostService.isEmailExist(email)) {
                return ResponseEntity.badRequest().body(Map.of("error", "邮箱已存在"));
            }           
            // 验证验证码
            if (!emailService.verifyCode(email, verificationCode)) {
                return ResponseEntity.badRequest().body(Map.of("error", "验证码错误或已过期"));
            }            
            // 获取用户IP
            String userIp = httpRequest.getRemoteAddr();
            // 创建用户对象
            UserPost userPost = new UserPost();
            userPost.setUserName(username);
            userPost.setPassword(password);
            userPost.setEmail(email);
            // 设置默认值
            userPost.setGender(1);  // 默认值0（未知）
            userPost.setBirthday("2000-01-01");
            userPost.setLoginCount(0);
            userPost.setUserType(0);  // 默认值0（普通用户）            
            // 注册用户
            UserPost registeredUser = userPostService.registerUser(userPost, userIp);
            
            // 处理头像上传
            if (userimage != null && !userimage.isEmpty()) {
                try {
                    String avatarUrl = userPostService.uploadAvatar(registeredUser.getId(), userimage);
                    registeredUser.setAvatarUrl(avatarUrl);
                } catch (Exception e) {
                    System.out.println("头像上传失败: " + e.getMessage());
                    // 头像上传失败不影响注册结果
                }
            }
            
            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("message", "注册成功", "userId", registeredUser.getId().toString()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            System.out.println("注册失败: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body(Map.of("error", "注册失败"));
        }
    }

        // 登录接口
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> loginUser(@RequestBody Map<String, String> loginRequest, HttpServletRequest httpRequest) {
        try {
            String username = loginRequest.get("username");
            String password = loginRequest.get("password");
            
            // 验证参数完整性
            if (username == null || username.isEmpty() || password == null || password.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "用户名和密码不能为空"));
            }
            
            // 获取用户IP
            String userIp = httpRequest.getRemoteAddr();
            
            // 登录用户并更新IP信息
            UserPost userPost = userPostService.loginUser(username, password, userIp);
            
            // 生成JWT token
            String token = jwtUtils.generateToken(userPost.getId());
            
            // 构建响应数据
            Map<String, Object> response = new java.util.HashMap<>();
            response.put("message", "登录成功");
            response.put("token", token);
            response.put("userId", userPost.getId().toString());
            response.put("username", userPost.getUserName());
            response.put("email", userPost.getEmail());
            response.put("userType", userPost.getUserType() != null ? userPost.getUserType().toString() : "0");
            response.put("gender", userPost.getGender() != null ? userPost.getGender().toString() : "");
            response.put("birthday", userPost.getBirthday());
            response.put("createTime", userPost.getCreateTime() != null ? userPost.getCreateTime().toString() : "");
            response.put("loginCount", userPost.getLoginCount() != null ? userPost.getLoginCount().toString() : "0");
            response.put("ip", userPost.getIp() != null ? userPost.getIp() : "");
            response.put("ipLocation", userPost.getIpLocation() != null ? userPost.getIpLocation() : "未知地区");
            response.put("personalProfile", userPost.getPersonalProfile() != null ? userPost.getPersonalProfile() : "");
            response.put("avatarUrl", userPost.getAvatarUrl() != null ? userPost.getAvatarUrl() : "");
            response.put("backUrl", userPost.getBackUrl() != null ? userPost.getBackUrl() : "");
            
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", "登录失败: " + e.getMessage()));
        }
    }

    // 发送验证码接口
    @PostMapping({"/sendVerificationCode", "/verification-code"})
    public ResponseEntity<Map<String, String>> sendVerificationCode(@RequestBody Map<String, String> request) {
        try {
            String email = request.get("email");
            if (email == null || email.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "邮箱不能为空"));
            }
            
            String code = emailService.sendVerificationCode(email);
            return ResponseEntity.ok(Map.of("message", "验证码发送成功", "code", code));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", "验证码发送失败"));
        }
    }
    
    // 验证验证码接口
    @PostMapping({"/verifyCode", "/verification-code/verify"})
    public ResponseEntity<Map<String, String>> verifyCode(@RequestBody Map<String, String> request){
        try {
            String email = request.get("email");
            String verificationCode = request.get("verificationCode");
            if (email == null || email.isEmpty() || verificationCode == null || verificationCode.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "邮箱和验证码不能为空"));
            }
            // 验证验证码
            if (!emailService.verifyCode(email, verificationCode)) {
                return ResponseEntity.badRequest().body(Map.of("error", "验证码错误或已过期"));
            }
            return ResponseEntity.ok(Map.of("message", "验证码验证成功"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", "验证码验证失败"));
        }
    }

    // 重置密码接口
    @PostMapping({"/resetPassword", "/password/reset"})
    public ResponseEntity<Map<String, String>> resetPassword(@RequestBody Map<String, String> request) {
        try {
            String email = request.get("email");
            String newPassword = request.get("newPassword");
            String verificationCode = request.get("verificationCode");
            if (email == null || email.isEmpty() || newPassword == null || newPassword.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "邮箱和新密码不能为空"));
            }
           if (!emailService.verifyCode(email, verificationCode)) {
                return ResponseEntity.badRequest().body(Map.of("error", "验证码错误或已过期"));
            }
            // 重置密码
            userPostService.resetPassword(email, newPassword);
            return ResponseEntity.ok(Map.of("message", "密码重置成功"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", "密码重置失败"));
        }
    }

    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> getCurrentUserInfo() {
        Long currentUserId = getCurrentUserId();
        if (currentUserId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "请先登录"));
        }

        Optional<UserPost> userPostOptional = userPostService.getUserPostById(currentUserId);
        if (!userPostOptional.isPresent()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "用户不存在"));
        }

        return ResponseEntity.ok(buildCurrentUserResponse(userPostOptional.get()));
    }

    @PutMapping("/me")
    public ResponseEntity<Map<String, Object>> updateCurrentUserInfo(@RequestBody Map<String, Object> request) {
        Long currentUserId = getCurrentUserId();
        if (currentUserId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "请先登录"));
        }

        try {
            String username = (String) request.get("username");
            Object genderObj = request.get("gender");
            String birthday = (String) request.get("birthday");
            String bio = (String) request.get("bio");
            if (bio == null) {
                bio = (String) request.get("personalProfile");
            }

            Integer gender = null;
            if (genderObj != null) {
                try {
                    if (genderObj instanceof Number) {
                        gender = ((Number) genderObj).intValue();
                    } else {
                        gender = Integer.parseInt(genderObj.toString());
                    }
                } catch (NumberFormatException e) {
                    return ResponseEntity.badRequest().body(Map.of("error", "性别格式错误"));
                }
            }

            UserPost updatedUser = userPostService.updateUserInfo(currentUserId, username, gender, birthday, bio);
            Map<String, Object> response = new HashMap<>();
            response.put("message", "用户信息更新成功");
            response.put("userId", updatedUser.getId().toString());
            response.put("username", updatedUser.getUserName());
            response.put("gender", updatedUser.getGender() != null ? updatedUser.getGender().toString() : null);
            response.put("birthday", updatedUser.getBirthday());
            response.put("bio", updatedUser.getPersonalProfile());
            response.put("personalProfile", updatedUser.getPersonalProfile());
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body(Map.of("error", "用户信息更新失败: " + e.getMessage()));
        }
    }

    @PostMapping("/me/avatar")
    public ResponseEntity<Map<String, Object>> updateCurrentUserAvatar(@RequestParam("avatar") MultipartFile avatar) {
        Long currentUserId = getCurrentUserId();
        if (currentUserId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "请先登录"));
        }

        try {
            String avatarUrl = userPostService.uploadAvatar(currentUserId, avatar);
            Map<String, Object> response = new HashMap<>();
            response.put("message", "头像更新成功");
            response.put("avatarUrl", avatarUrl);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body(Map.of("error", "头像更新失败: " + e.getMessage()));
        }
    }

    @PutMapping("/me/background")
    public ResponseEntity<Map<String, Object>> updateCurrentUserBackground(@RequestBody Map<String, String> request) {
        Long currentUserId = getCurrentUserId();
        if (currentUserId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "请先登录"));
        }

        try {
            String imageUrl = request.get("imageUrl");
            if (imageUrl == null || imageUrl.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "背景图片URL不能为空"));
            }

            UserPost updatedUser = userPostService.updateBackUrl(currentUserId, imageUrl);
            Map<String, Object> response = new HashMap<>();
            response.put("message", "背景图片更新成功");
            response.put("backUrl", updatedUser.getBackUrl());
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            logger.error("Exception in updateCurrentUserBackground: {}", e.getMessage(), e);
            return ResponseEntity.status(500).body(Map.of("error", "背景图片更新失败: " + e.getMessage()));
        }
    }
    
    // 更新用户信息接口
    @PostMapping("/updateUserInfo")
    public ResponseEntity<Map<String, Object>> updateUserInfo(@RequestBody Map<String, Object> request) {
        try {
            // 获取请求参数
            Object userIdObj = request.get("userId");
            // 同时支持id参数
            if (userIdObj == null) {
                userIdObj = request.get("id");
            }
            String username = (String) request.get("username");
            Object genderObj = request.get("gender");
            String birthday = (String) request.get("birthday");
            String bio = (String) request.get("bio"); // 前端使用的字段名是bio
            
            // 验证userId参数
            if (userIdObj == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "用户ID不能为空"));
            }
            
            // 转换userId为Long类型
            Long userId;
            try {
                if (userIdObj instanceof Number) {
                    userId = ((Number) userIdObj).longValue();
                } else {
                    userId = Long.parseLong(userIdObj.toString());
                }
            } catch (NumberFormatException e) {
                return ResponseEntity.badRequest().body(Map.of("error", "用户ID格式错误"));
            }

            Long currentUserId = getCurrentUserId();
            if (currentUserId != null && !currentUserId.equals(userId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "不能修改其他用户信息"));
            }
            if (currentUserId != null) {
                userId = currentUserId;
            }
            
            // 转换gender为Integer类型
            Integer gender = null;
            if (genderObj != null) {
                try {
                    if (genderObj instanceof Number) {
                        gender = ((Number) genderObj).intValue();
                    } else {
                        gender = Integer.parseInt(genderObj.toString());
                    }
                } catch (NumberFormatException e) {
                    return ResponseEntity.badRequest().body(Map.of("error", "性别格式错误"));
                }
            }
            
            // 调用服务层更新用户信息
            UserPost updatedUser = userPostService.updateUserInfo(userId, username, gender, birthday, bio);
            
            // 构建响应数据
            Map<String, Object> response = new HashMap<>();
            response.put("message", "用户信息更新成功");
            response.put("userId", updatedUser.getId().toString());
            response.put("username", updatedUser.getUserName());
            response.put("gender", updatedUser.getGender() != null ? updatedUser.getGender().toString() : null);
            response.put("birthday", updatedUser.getBirthday());
            response.put("bio", updatedUser.getPersonalProfile()); // 返回bio字段
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body(Map.of("error", "用户信息更新失败: " + e.getMessage()));
        }
    }
    
    //通过用户ID获取其他用户的昵称、头像、个人简介、性别、生日、注册时间、登录时间、背景URL、ip归属地、用户类型
    @GetMapping({"/getOtherUserInfo/{id}", "/{id}"})
    public ResponseEntity<Map<String,Object>> getOtherUserInfo(@PathVariable String id){
        try{
            Long userId;
            try{
                userId = Long.parseLong(id);
            }catch (NumberFormatException e){
                return ResponseEntity.badRequest().body(Map.of("error", "用户ID格式错误"));
            }
            // 调用服务层获取用户信息
            Optional<UserPost> userPostOptional = userPostService.getUserPostById(userId);
            if (!userPostOptional.isPresent()){
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "用户不存在"));
            }
            UserPost userpost = userPostOptional.get();

            // 构建响应数据
            Map<String, Object> response = new java.util.HashMap<>();
            response.put("userId", userpost.getId().toString());
            response.put("username", userpost.getUserName());
            response.put("avatarUrl", userpost.getAvatarUrl());
            response.put("personalProfile", userpost.getPersonalProfile());
            response.put("gender", userpost.getGender() != null ? userpost.getGender().toString() : null);
            response.put("birthday", userpost.getBirthday());
            response.put("createTime", userpost.getCreateTime());
            response.put("loginTime", userpost.getLoginTime());
            response.put("ipLocation", userpost.getIpLocation());
            response.put("userType", userpost.getUserType() != null ? userpost.getUserType().toString() : null);
            response.put("backUrl", userpost.getBackUrl());
            return ResponseEntity.ok(response);
        }catch (Exception e){
            e.printStackTrace();
            return ResponseEntity.badRequest().body(Map.of("error", "获取用户信息失败: " + e.getMessage()));
        }
    }
    // 通过用户ID获取用户昵称和头像接口
    @GetMapping("/getUserInfo/{id}")
    public ResponseEntity<Map<String, Object>> getUserInfoById(@PathVariable String id) {
        try {
            // 转换用户ID为Long类型
            Long userId;
            try {
                userId = Long.parseLong(id);
            } catch (NumberFormatException e) {
                return ResponseEntity.badRequest().body(Map.of("error", "用户ID格式错误"));
            }
            
            // 调用服务层获取用户信息
            Optional<UserPost> userPostOptional = userPostService.getUserPostById(userId);
            
            // 检查用户是否存在
            if (!userPostOptional.isPresent()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "用户不存在"));
            }
            
            // 获取用户信息
            UserPost userPost = userPostOptional.get();
            
            // 构建响应数据，只返回昵称和头像
            Map<String, Object> response = new java.util.HashMap<>();
            response.put("userId", userPost.getId().toString());
            response.put("username", userPost.getUserName());
            response.put("avatarUrl", userPost.getAvatarUrl());
            response.put("personalProfile", userPost.getPersonalProfile());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body(Map.of("error", "获取用户信息失败: " + e.getMessage()));
        }
    }
    
    // 更换头像接口
    @PostMapping("/updateAvatar")
    public ResponseEntity<Map<String, Object>> updateAvatar(@RequestParam("userId") String userIdStr, @RequestParam("avatar") MultipartFile avatar) {
        try {
            // 转换用户ID为Long类型
            Long userId;
            try {
                userId = Long.parseLong(userIdStr);
            } catch (NumberFormatException e) {
                return ResponseEntity.badRequest().body(Map.of("error", "用户ID格式错误"));
            }

            Long currentUserId = getCurrentUserId();
            if (currentUserId != null && !currentUserId.equals(userId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "不能修改其他用户头像"));
            }
            if (currentUserId != null) {
                userId = currentUserId;
            }
            
            // 调用Service层的上传头像方法
            String avatarUrl = userPostService.uploadAvatar(userId, avatar);
            
            // 构建响应数据
            Map<String, Object> response = new java.util.HashMap<>();
            response.put("message", "头像更新成功");
            response.put("avatarUrl", avatarUrl);
            
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body(Map.of("error", "头像更新失败: " + e.getMessage()));
        }
    }

    // 更新背景图片URL接口
    @PostMapping("/updateBackUrl")
    public ResponseEntity<Map<String, Object>> updateBackUrl(@RequestBody Map<String, String> request) {
        try {
            // 记录请求开始
            logger.info("Received updateBackUrl request: {}", request);
            
            // 获取请求参数
            String userIdStr = request.get("userId");
            String imageUrl = request.get("imageUrl");
            
            // 验证参数完整性
            if (userIdStr == null || userIdStr.isEmpty() || imageUrl == null || imageUrl.isEmpty()) {
                logger.warn("Missing required parameters: userId={}, imageUrl={}", userIdStr, imageUrl);
                return ResponseEntity.badRequest().body(Map.of("error", "用户ID和背景图片URL不能为空"));
            }
            
            // 转换用户ID为Long类型
            Long userId;
            try {
                userId = Long.parseLong(userIdStr);
                logger.info("Parsed userId: {}", userId);
            } catch (NumberFormatException e) {
                logger.warn("Invalid userId format: {}", userIdStr, e);
                return ResponseEntity.badRequest().body(Map.of("error", "用户ID格式错误"));
            }

            Long currentUserId = getCurrentUserId();
            if (currentUserId != null && !currentUserId.equals(userId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "不能修改其他用户背景"));
            }
            if (currentUserId != null) {
                userId = currentUserId;
            }
            
            // 调用Service层的更新背景图片URL方法
            logger.info("Calling updateBackUrl service with userId: {} and imageUrl: {}", userId, imageUrl);
            UserPost updatedUser = userPostService.updateBackUrl(userId, imageUrl);
            logger.info("Service call completed successfully");
            
            // 构建响应数据
            Map<String, Object> response = new java.util.HashMap<>();
            response.put("message", "背景图片更新成功");
            response.put("userId", updatedUser.getId().toString());
            response.put("backUrl", updatedUser.getBackUrl());
            
            logger.info("Returning success response: {}", response);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            logger.error("IllegalArgumentException in updateBackUrl: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            logger.error("Exception in updateBackUrl: {}", e.getMessage(), e);
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("error", "背景图片更新失败: " + e.getMessage()));

        }
    }

    @GetMapping("/testCosConfig")
    public ResponseEntity<Map<String, String>> testCosConfig() {
        Map<String, String> config = new HashMap<>();
        try {
            String result = userPostService.testCosConfig();
            config.put("status", "success");
            config.put("message", result);
            return ResponseEntity.ok(config);
        } catch (Exception e) {
            config.put("status", "error");
            config.put("message", e.getMessage());
            return ResponseEntity.status(500).body(config);
        }
    }

    @GetMapping({"", "/all"})
    public ResponseEntity<Map<String, Object>> getAllUsers() {
        Map<String, Object> response = new HashMap<>();
        try {
            java.util.List<UserPost> users = userPostService.getAllUsers();
            response.put("success", true);
            response.put("data", users);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    @DeleteMapping({"/delete/{id}", "/{id}"})
    public ResponseEntity<Map<String, Object>> deleteUser(@PathVariable Long id) {
        try {
            userPostService.deleteById(id);
            return ResponseEntity.ok(Map.of("message", "用户删除成功"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }

        Object principal = authentication.getPrincipal();
        if (principal == null || "anonymousUser".equals(principal)) {
            return null;
        }
        if (principal instanceof Long) {
            return (Long) principal;
        }
        if (principal instanceof Number) {
            return ((Number) principal).longValue();
        }

        try {
            return Long.parseLong(principal.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Map<String, Object> buildCurrentUserResponse(UserPost userPost) {
        Map<String, Object> response = new HashMap<>();
        response.put("userId", userPost.getId().toString());
        response.put("username", userPost.getUserName());
        response.put("email", userPost.getEmail());
        response.put("userType", userPost.getUserType() != null ? userPost.getUserType().toString() : "0");
        response.put("gender", userPost.getGender() != null ? userPost.getGender().toString() : "");
        response.put("birthday", userPost.getBirthday());
        response.put("createTime", userPost.getCreateTime() != null ? userPost.getCreateTime().toString() : "");
        response.put("loginCount", userPost.getLoginCount() != null ? userPost.getLoginCount().toString() : "0");
        response.put("ip", userPost.getIp() != null ? userPost.getIp() : "");
        response.put("ipLocation", userPost.getIpLocation() != null ? userPost.getIpLocation() : "未知地区");
        response.put("personalProfile", userPost.getPersonalProfile() != null ? userPost.getPersonalProfile() : "");
        response.put("bio", userPost.getPersonalProfile() != null ? userPost.getPersonalProfile() : "");
        response.put("avatarUrl", userPost.getAvatarUrl() != null ? userPost.getAvatarUrl() : "");
        response.put("backUrl", userPost.getBackUrl() != null ? userPost.getBackUrl() : "");
        return response;
    }

    // 举报记录存储（用于频率限制）
    private static final Map<String, ReportRecord> reportRecords = new HashMap<>();
    private static final long RATE_LIMIT_DURATION = 10 * 60 * 1000; // 10分钟
    private static final int MAX_REPORTS_PER_IP = 5; // 最多5次

    // 举报记录内部类
    private static class ReportRecord {
        int count;
        long lastTime;
        ReportRecord(int count, long lastTime) {
            this.count = count;
            this.lastTime = lastTime;
        }
    }

    /**
     * Report submit API
     * URL: submit
     * Method: POST
     * Content-Type: application/json
     * Authentication: Not required
     */
    @PostMapping({"/submit"})
    public ResponseEntity<Map<String, Object>> submitReport(@RequestBody Map<String, String> request, HttpServletRequest httpRequest) {
        try {
            // 获取客户端IP
            String clientIp = httpRequest.getRemoteAddr();
            
            // 频率限制检查
            synchronized (reportRecords) {
                ReportRecord record = reportRecords.get(clientIp);
                long now = System.currentTimeMillis();
                
                if (record != null) {
                    // 检查是否在时间窗口内
                    if (now - record.lastTime < RATE_LIMIT_DURATION) {
                        if (record.count >= MAX_REPORTS_PER_IP) {
                            return ResponseEntity.badRequest().body(Map.of(
                                "code", 400,
                                "message", "您的举报过于频繁，请10分钟后再试"
                            ));
                        }
                        record.count++;
                    } else {
                        // 时间窗口已过，重置计数
                        record.count = 1;
                        record.lastTime = now;
                    }
                } else {
                    reportRecords.put(clientIp, new ReportRecord(1, now));
                }
            }

            // 参数提取
            String type = request.get("type");
            String authorName = request.get("authorName");
            String content = request.get("content");
            String contact = request.get("contact");

            // 参数校验
            if (type == null || type.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of(
                    "code", 400,
                    "message", "举报类型不能为空"
                ));
            }
            if (content == null || content.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of(
                    "code", 400,
                    "message", "举报内容不能为空"
                ));
            }

            // 构建邮件内容
            String emailContent = String.format(
                "【网站举报】%s\n\n" +
                "举报类型：%s\n" +
                "举报作者：%s\n" +
                "提交时间：%s\n" +
                "举报人IP：%s\n" +
                "联系方式：%s\n\n" +
                "详细说明：\n%s",
                type,
                type,
                authorName != null ? authorName : "匿名",
                java.time.LocalDateTime.now().toString(),
                clientIp,
                contact != null ? contact : "未提供",
                content
            );

            // 发送邮件
            emailService.sendSimpleMail("tylerxixi2003@163.com", "【网站举报】" + type, emailContent);

            // 记录日志
            logger.info("举报提交成功 - 类型: {}, 作者: {}, IP: {}", type, authorName, clientIp);

            // 返回成功响应
            return ResponseEntity.ok(Map.of(
                "code", 200,
                "message", "举报提交成功，管理员将尽快处理！"
            ));

        } catch (Exception e) {
            logger.error("举报提交失败: {}", e.getMessage(), e);
            return ResponseEntity.status(500).body(Map.of(
                "code", 500,
                "message", "举报提交失败，请稍后重试"
            ));
        }
    }

}
