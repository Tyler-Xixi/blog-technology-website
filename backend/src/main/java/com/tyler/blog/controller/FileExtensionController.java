package com.tyler.blog.controller;

import com.tyler.blog.entity.FileExtension;
import com.tyler.blog.service.FileExtensionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/file-extensions")
@CrossOrigin(origins = "*")
public class FileExtensionController {

    @Autowired
    private FileExtensionService fileExtensionService;

    /**
     * 获取所有文件类型
     * @return 文件类型列表
     */
    @GetMapping
    public ResponseEntity<List<FileExtension>> getAllFileExtensions() {
        List<FileExtension> fileExtensions = fileExtensionService.getAllFileExtensions();
        return ResponseEntity.ok(fileExtensions);
    }

    /**
     * 根据扩展名获取文件类型名称
     * @param extension 文件扩展名
     * @return 文件类型名称
     */
    @GetMapping("/type-name")
    public ResponseEntity<Map<String, String>> getTypeNameByExtension(@RequestParam String extension) {
        FileExtension fileExtension = fileExtensionService.getFileExtensionByExtension(extension);
        if (fileExtension == null) {
            return ResponseEntity.ok(Map.of("typeName", "未知文件类型"));
        }
        return ResponseEntity.ok(Map.of("typeName", fileExtension.getTypeName()));
    }

    /**
     * 添加文件类型
     * @param fileExtension 文件类型实体
     * @return 添加后的文件类型实体
     */
    @PostMapping
    public ResponseEntity<FileExtension> addFileExtension(@RequestBody FileExtension fileExtension) {
        FileExtension addedFileExtension = fileExtensionService.addFileExtension(fileExtension);
        return ResponseEntity.ok(addedFileExtension);
    }

    /**
     * 更新文件类型
     * @param fileExtension 文件类型实体
     * @return 更新后的文件类型实体
     */
    @PutMapping
    public ResponseEntity<FileExtension> updateFileExtension(@RequestBody FileExtension fileExtension) {
        FileExtension updatedFileExtension = fileExtensionService.updateFileExtension(fileExtension);
        return ResponseEntity.ok(updatedFileExtension);
    }

    /**
     * 删除文件类型
     * @param id 文件类型ID
     * @return 响应状态
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFileExtension(@PathVariable Integer id) {
        fileExtensionService.deleteFileExtension(id);
        return ResponseEntity.ok().build();
    }

}
