package com.example.jwt.service;

import com.example.jwt.dto.ProductDto;
import com.example.jwt.request.InsertProductRequest;
import org.springframework.cache.annotation.Cacheable;

import java.io.IOException;
import java.util.List;

public interface ProductService {
    String insertProduct(InsertProductRequest request) throws IOException;

    List<ProductDto> getProducts();

}
