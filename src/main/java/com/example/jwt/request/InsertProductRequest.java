package com.example.jwt.request;

import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;

public record InsertProductRequest (
    MultipartFile file,
    String productName,
    String checkSum,
    String description,
    Integer idBrand,
    Integer idColor,
    Integer idSize,
    Integer quantity,
    BigDecimal price
) {

    public InsertProductRequest(MultipartFile file) {
        this(file, null, null, null, null, null, null, null, null);
    }

    public InsertProductRequest(MultipartFile file, String checkSum) {
        this(file, null, checkSum, null, null, null, null, null, null);
    }

}
