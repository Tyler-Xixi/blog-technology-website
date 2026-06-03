package com.tyler.blog.repository;

import com.tyler.blog.entity.UserPost;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserPostRepository extends JpaRepository<UserPost, Long> {

    // 根据用户名查找用户
    Optional<UserPost> findByUserName(String userName);

       // 根据邮箱查找用户
    Optional<UserPost> findByEmail(String email);

    // 查找所有用户名包含特定字符的用户
    List<UserPost> findByUserNameContaining(String userName);

    // 检查用户名是否存在
    boolean existsByUserName(String userName);

    // 根据用户名删除用户
    void deleteByUserName(String userName);

    // 根据用户ID删除用户
    void deleteById(Long id);

    // 检查邮箱是否存在
    boolean existsByEmail(String email);

    // 更新用户密码
    @Modifying
    @Query("UPDATE UserPost u SET u.password = ?2 WHERE u.email = ?1")
    void updatePasswordByEmail(String email, String newPassword);

 

}