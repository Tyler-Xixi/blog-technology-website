package com.tyler.blog.service;

import com.tyler.blog.entity.FileExtension;

import java.util.List;
import java.util.Optional;

public interface FileExtensionService {

    /**
     * 获取所有文件类型
     * @return 文件类型列表
     */
    List<FileExtension> getAllFileExtensions();

    /**
     * 根据扩展名获取文件类型
     * @param extension 文件扩展名
     * @return 文件类型实体
     */
    FileExtension getFileExtensionByExtension(String extension);

    /**
     * 添加文件类型
     * @param fileExtension 文件类型实体
     * @return 添加后的文件类型实体
     */
    FileExtension addFileExtension(FileExtension fileExtension);

    /**
     * 更新文件类型
     * @param fileExtension 文件类型实体
     * @return 更新后的文件类型实体
     */
    FileExtension updateFileExtension(FileExtension fileExtension);

    /**
     * 删除文件类型
     * @param id 文件类型ID
     */
    void deleteFileExtension(Integer id);

}
