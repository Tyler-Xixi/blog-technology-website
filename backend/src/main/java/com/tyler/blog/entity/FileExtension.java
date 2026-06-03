package com.tyler.blog.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

@Entity
@Table(name = "file_type_mapping")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FileExtension {

    /**
     * ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, unique = true)
    private Integer id;

    /**
     * 文件扩展名
     */
    @Column(name = "extension", nullable = false, length = 20, unique = true)
    private String extension;

    /**
     * 文件类型名称
     */
    @Column(name = "type_name", nullable = false, length = 50)
    private String typeName;

}
