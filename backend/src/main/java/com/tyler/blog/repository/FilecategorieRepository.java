package com.tyler.blog.repository;

import com.tyler.blog.entity.FileCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.List;

@Repository
public interface FilecategorieRepository extends JpaRepository<FileCategory, Integer>, JpaSpecificationExecutor<FileCategory> {
    
    // 获取所有分类（默认按ID排序）
    List<FileCategory> findAll();
    
    // 根据ID获取分类
    Optional<FileCategory> findById(Integer id);
    
}
