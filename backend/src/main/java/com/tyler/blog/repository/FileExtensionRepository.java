package com.tyler.blog.repository;

import com.tyler.blog.entity.FileExtension;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FileExtensionRepository extends JpaRepository<FileExtension, Integer> {

    /**
     * 根据文件扩展名获取文件类型
     * @param extension 文件扩展名
     * @return 文件类型实体
     */
    Optional<FileExtension> findByExtension(String extension);

}
