package com.example.jwt.service.imp;

import com.example.jwt.dto.ProductDto;
import com.example.jwt.enity.BrandEntity;
import com.example.jwt.enity.ColorEntity;
import com.example.jwt.enity.ProductEntity;
import com.example.jwt.enity.SizeEntity;
import com.example.jwt.enity.VariantEntity;
import com.example.jwt.repository.BrandRepository;
import com.example.jwt.repository.ColorRepository;
import com.example.jwt.repository.ProductRepository;
import com.example.jwt.repository.SizeRepository;
import com.example.jwt.repository.VariantRepository;
import com.example.jwt.request.InsertProductRequest;
import com.example.jwt.service.FileServices;
import com.example.jwt.service.ProductService;
import com.example.jwt.utils.ChecksumUtil;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.time.Instant;
import java.util.List;

@Service
@Transactional
public class ProductServiceImp implements ProductService {
    private final FileServices fileServices;
    private final ProductRepository productRepository;
    private final VariantRepository variantRepository;
    private final BrandRepository brandRepository;
    private final ColorRepository colorRepository;
    private final SizeRepository sizeRepository;

    @org.springframework.beans.factory.annotation.Autowired
    public ProductServiceImp(
            FileServices fileServices,
            ProductRepository productRepository,
            VariantRepository variantRepository,
            BrandRepository brandRepository,
            ColorRepository colorRepository,
            SizeRepository sizeRepository) {
        this.fileServices = fileServices;
        this.productRepository = productRepository;
        this.variantRepository = variantRepository;
        this.brandRepository = brandRepository;
        this.colorRepository = colorRepository;
        this.sizeRepository = sizeRepository;
    }

    ProductServiceImp(FileServices fileServices) {
        this(fileServices, null, null, null, null, null);
    }

    @Override
    public String insertProduct(InsertProductRequest productRequest) throws IOException {
        if (productRequest == null || productRequest.file() == null || productRequest.file().isEmpty()) {
            throw new IllegalArgumentException("Tệp tải lên không được để trống");
        }

        String expectedChecksum = productRequest.checkSum();
        if (expectedChecksum != null && !expectedChecksum.isBlank()
                && !ChecksumUtil.sha256(productRequest.file()).equalsIgnoreCase(expectedChecksum.trim())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Checksum không khớp với nội dung file");
        }

        if (!hasProductDetails(productRequest)) {
            return fileServices.saveFile(productRequest.file());
        }
        validateProductDetails(productRequest);

        BrandEntity brand = brandRepository.findById(productRequest.idBrand())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy thương hiệu"));
        ColorEntity color = colorRepository.findById(productRequest.idColor())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy màu sắc"));
        SizeEntity size = sizeRepository.findById(productRequest.idSize())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy kích cỡ"));
        String storedFileName = fileServices.saveFile(productRequest.file());

        ProductEntity product = new ProductEntity();
        product.setName(productRequest.productName().trim());
        product.setDescription(productRequest.description());
        product.setPrice(productRequest.price().doubleValue());

        product.setBrand(brand);
        ProductEntity savedProduct = productRepository.save(product);

        VariantEntity variant = new VariantEntity();
        variant.setProduct(savedProduct);
        variant.setColor(color);
        variant.setSize(size);
        variant.setImages(storedFileName);
        variant.setQuantity(productRequest.quantity().intValue());
        variant.setPrice(productRequest.price());
        variant.setCreatedAt(Instant.now());
        variantRepository.save(variant);

        return storedFileName;
    }

    @Cacheable(value = "products", key = "'allProducts'")
    @Override
    @Transactional(readOnly = true)
    public List<ProductDto> getProducts() {
        return productRepository.findAll().stream()
                .map(ProductDto::mapToDTO)
                .toList();
    }

    private boolean hasProductDetails(InsertProductRequest request) {
        return request.productName() != null
                || request.description() != null
                || request.idBrand() != null
                || request.idColor() != null
                || request.idSize() != null
                || request.quantity() != null
                || request.price() != null;
    }

    private void validateProductDetails(InsertProductRequest request) {
        if (request.productName() == null || request.productName().isBlank()
                || request.idBrand() == null || request.idBrand() <= 0
                || request.idColor() == null || request.idColor() <= 0
                || request.idSize() == null || request.idSize() <= 0
                || request.quantity() == null || request.quantity() < 0
                || request.price() == null || request.price().signum() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Thông tin sản phẩm không hợp lệ");
        }
    }


}
