package com.example.jwt.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.server.ResponseStatusException;
import com.example.jwt.response.ApiExceptionHandler;
import com.example.jwt.service.ProductService;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;

class ProductControllerTest {
    private MockMvc mvc;
    private ProductService productService;

    @BeforeEach
    void setUp() throws Exception {
        productService = mock(ProductService.class);
        when(productService.insertProduct(any())).thenReturn("stored-file.png");
        mvc = MockMvcBuilders.standaloneSetup(new ProductController(productService))
                .setControllerAdvice(new ApiExceptionHandler())
                .build();
    }

    @Test
    void uploadsMultipartFile() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file", "image.png", "image/png", new byte[]{1, 2, 3});

        mvc.perform(multipart("/products").file(file))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Checksum-SHA256", "039058c6f2c0cb492c533b0a4d14ef77cc0f78abccced5287d84a1a2011cfb81"))
                .andExpect(jsonPath("$.data").value("stored-file.png"));
    }

    @Test
    void rejectsEmptyMultipartFile() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file", "empty.png", "image/png", new byte[0]);

        mvc.perform(multipart("/products").file(file))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400));
    }

    @Test
    void returnsConsistentErrorResponseForInvalidChecksum() throws Exception {
        when(productService.insertProduct(any()))
                .thenThrow(new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid checksum"));
        MockMultipartFile file = new MockMultipartFile(
                "file", "image.png", "image/png", new byte[]{1, 2, 3});

        mvc.perform(multipart("/products").file(file))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("Invalid checksum"));
    }
}
