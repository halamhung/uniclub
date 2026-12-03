package com.example.jwt.service;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface FileServices {
    String saveFile(MultipartFile file) throws IOException;
}
