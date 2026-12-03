package com.example.jwt.dto;

import com.example.jwt.enity.ProductEntity;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Setter
@Getter
public class ProductDto {

    private int id;
    private String name;
    private String images;
    private BigDecimal price;

    public static ProductDto mapToDTO(ProductEntity productEntity){
        ProductDto productDto = new ProductDto();
        productDto.setId(productEntity.getId());
        productDto.setName(productEntity.getName());
        Double price = productEntity.getPrice();
        productDto.setPrice(price == null ? null : BigDecimal.valueOf(price));
        productDto.setImages(productEntity.getVariants().isEmpty()? "" : productEntity.getVariants().getFirst().getImages());

        return productDto;
    }
}
