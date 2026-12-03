package com.example.jwt.service.imp;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FileServiceImpTest {
    @TempDir
    Path tempDir;

    @Test
    void savesFileWithGeneratedNameInsideUploadDirectory() throws IOException {
        FileServiceImp fileService = new FileServiceImp();
        ReflectionTestUtils.setField(fileService, "uploadPath", tempDir.toString());
        byte[] content = "test content".getBytes();
        MockMultipartFile file = new MockMultipartFile(
                "file", "../../sample.txt", "text/plain", content);

        String storedFileName = fileService.saveFile(file);

        Path savedFile = tempDir.resolve(storedFileName);
        assertTrue(storedFileName.matches("[0-9a-f-]{36}\\.txt"));
        assertTrue(Files.isRegularFile(savedFile));
        assertArrayEquals(content, Files.readAllBytes(savedFile));
        assertFalse(Files.exists(tempDir.resolve("sample.txt")));
    }

    @Test
    void rejectsEmptyFile() {
        FileServiceImp fileService = new FileServiceImp();
        ReflectionTestUtils.setField(fileService, "uploadPath", tempDir.toString());

        assertThrows(IllegalArgumentException.class,
                () -> fileService.saveFile(new MockMultipartFile("file", new byte[0])));
    }
}
