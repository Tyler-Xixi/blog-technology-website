package com.tyler.blog.service.impl;

import com.tyler.blog.entity.FileExtension;
import com.tyler.blog.repository.FileExtensionRepository;
import com.tyler.blog.service.FileExtensionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FileExtensionServiceImpl implements FileExtensionService {

    @Autowired
    private FileExtensionRepository fileExtensionRepository;

    @Override
    public List<FileExtension> getAllFileExtensions() {
        return fileExtensionRepository.findAll();
    }

    @Override
    public FileExtension getFileExtensionByExtension(String extension) {
        return fileExtensionRepository.findByExtension(extension).orElse(null);
    }

    @Override
    public FileExtension addFileExtension(FileExtension fileExtension) {
        return fileExtensionRepository.save(fileExtension);
    }

    @Override
    public FileExtension updateFileExtension(FileExtension fileExtension) {
        return fileExtensionRepository.save(fileExtension);
    }

    @Override
    public void deleteFileExtension(Integer id) {
        fileExtensionRepository.deleteById(id);
    }

}
