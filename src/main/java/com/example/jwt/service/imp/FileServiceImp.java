package com.example.jwt.service.imp;

import com.example.jwt.service.FileServices;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
public class FileServiceImp implements FileServices {

    @Value("${file.path:uploads}")
    private String uploadPath;

    @Override
    public String saveFile(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("The uploaded file must not be empty");
        }

        Path uploadDirectory = Paths.get(uploadPath).toAbsolutePath().normalize();
        Files.createDirectories(uploadDirectory);

        String extension = getSafeExtension(file.getOriginalFilename());
        String storedFileName = UUID.randomUUID() + extension;
        Path destination = uploadDirectory.resolve(storedFileName).normalize();
        if (!destination.getParent().equals(uploadDirectory)) {
            throw new IOException("Invalid upload destination");
        }

        file.transferTo(destination);
        return storedFileName;
    }

    private String getSafeExtension(String originalFilename) {
        if (originalFilename == null || originalFilename.isBlank()) {
            return "";
        }

        String fileName = originalFilename.replace('\\', '/');
        fileName = fileName.substring(fileName.lastIndexOf('/') + 1);
        int extensionIndex = fileName.lastIndexOf('.');
        if (extensionIndex < 0 || extensionIndex == fileName.length() - 1) {
            return "";
        }

        String extension = fileName.substring(extensionIndex + 1);
        return extension.matches("[A-Za-z0-9]{1,10}") ? "." + extension : "";
    }
}
