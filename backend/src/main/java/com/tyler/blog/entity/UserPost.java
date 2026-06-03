package com.tyler.blog.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "user")
public class UserPost {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, name = "user_name")
    private String userName;  // userName

    @JsonIgnore
    @Column(nullable = false, name = "password")
    private String password;

    @Column(nullable = false, name = "email", length = 255)
    private String email;

    @Column(name = "user_type")
    private Integer userType;  // 添加用户类型字段

    @Column(name = "gender")
    private Integer gender;  // 添加性别字段

    @Column(nullable = false, name = "birthday")
    private String birthday;  // 添加生日字段

    @Column(name = "login_count")
    private Integer loginCount;  // 添加登录次数字段

    @Column(name = "create_time", nullable = true)
    private java.util.Date createTime;  // 添加创建时间字段

    @Column(name = "personal_profile", nullable = true, length = 255)
    private String personalProfile;  // 添加个人简介字段

    @Column(name = "ip", nullable = true, length = 50)
    private String ip;  // 添加IP地址字段

    @Column(name = "ip_location", nullable = true, length = 255)
    private String ipLocation;  // 添加IP归属地字段

    @Column(name = "avatar_url", nullable = true, length = 500)
    private String avatarUrl;  // 添加用户头像URL字段，存储OCC存储库中的头像链接

    @Column(name = "back_url", nullable = true, length = 500)
    private String backUrl;  // 添加用户背景URL字段，存储背景图片链接

    @Column(name = "login_time", nullable = true)
    private java.util.Date loginTime;  // 添加登录时间字段
}