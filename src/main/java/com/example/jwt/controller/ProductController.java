package com.example.jwt.controller;

import com.example.jwt.dto.ProductDto;
import com.example.jwt.request.InsertProductRequest;
import com.example.jwt.response.BaseResponse;
import com.example.jwt.service.ProductService;
import com.example.jwt.utils.ChecksumUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/products")
public class ProductController {
    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public List<ProductDto> getProducts() {
        return productService.getProducts();
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<BaseResponse> insertProduct(
            @ModelAttribute InsertProductRequest request) throws IOException {
        if (request.file() == null || request.file().isEmpty()) {
            throw new IllegalArgumentException("Tệp tải lên không được để trống");
        }

        String checksum = ChecksumUtil.sha256(request.file());
        String storedFileName = productService.insertProduct(request);
        BaseResponse response = new BaseResponse();
        response.setMessage("Insert product successfully");
        response.setData(storedFileName);
        return ResponseEntity.ok().header("X-Checksum-SHA256", checksum).body(response);
    }
}
