package com.tyler.blog.service;

import com.tyler.blog.entity.UserPost;

import java.util.List;
import java.util.Optional;

public interface UserPostService {

    /**
     * 获取所有用户列表
     * @return 包含所有用户的List集合
     */
    List<UserPost> getAllUsers();

    /**
     * 根据用户ID获取用户信息
     * @param id 用户ID
     * @return Optional包装的UserPost对象，如果用户不存在则返回空Optional
     */
    Optional<UserPost> getUserPostById(Long id);

    /**
     * 根据用户名删除用户
     * @param username 用户名
     */
    void deleteUserName(String username);
    
    /**
     * 根据用户ID删除用户
     * @param id 用户ID
     */
    void deleteById(Long id);
    /**
     * 检查用户名是否存在
     * @param username 待检查的用户名
     * @return 如果用户名存在返回true，否则返回false
     */
    boolean isUserNameExist(String username);

    /**
     * 检查邮箱是否存在
     * @param email 待检查的邮箱
     * @return 如果邮箱存在返回true，否则返回false
     */
    boolean isEmailExist(String email);

    /**
     * 根据用户名进行模糊搜索
     * @param username 搜索关键词（用户名的一部分）
     * @return 包含匹配用户名的用户列表
     */
    List<UserPost> searchUsersByUsername(String username);

    /**
     * 注册新用户
     * @param userPost 用户信息
     * @return 注册成功的用户信息
     */
    UserPost registerUser(UserPost userPost);
    
    /**
     * 注册新用户（带IP信息）
     * @param userPost 用户信息
     * @param ip 用户IP地址
     * @return 注册成功的用户信息
     */
    UserPost registerUser(UserPost userPost, String ip);
    
    /**
     * 用户登录
     * @param username 用户名
     * @param password 密码
     * @return 登录成功的用户信息
     */
    UserPost loginUser(String username, String password);
    
    /**
     * 用户登录（带IP信息）
     * @param username 用户名
     * @param password 密码
     * @param ip 用户IP地址
     * @return 登录成功的用户信息
     */
    UserPost loginUser(String username, String password, String ip);

    /**
     * 重置密码
     * @param email 邮箱
     * @param newPassword 新密码
     */
    void resetPassword(String email, String newPassword);

    /**
     * 更新用户信息
     * @param userId 用户ID
     * @param username 用户名
     * @param gender 性别
     * @param birthday 生日
     * @param personalProfile 个人简介
     * @return 更新后的用户信息
     */
    UserPost updateUserInfo(Long userId, String username, Integer gender, String birthday, String personalProfile);

    /**
     * 上传用户头像
     * @param userId 用户ID
     * @param avatar 头像文件
     * @return 上传后的头像URL
     */
    String uploadAvatar(Long userId, org.springframework.web.multipart.MultipartFile avatar);

    /**
     * 更新用户背景图片URL
     * @param userId 用户ID
     * @param backUrl 背景图片URL
     * @return 更新后的用户信息
     */
    UserPost updateBackUrl(Long userId, String backUrl);

    /**
     * 测试COS配置
     * @return 配置状态信息
     */
    String testCosConfig();

}