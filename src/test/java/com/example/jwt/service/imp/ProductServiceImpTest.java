package com.example.jwt.service.imp;

import com.example.jwt.request.InsertProductRequest;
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
import com.example.jwt.service.FileServices;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.server.ResponseStatusException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ProductServiceImpTest {
    private static final String ABC_SHA256 = "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad";

    @Test
    void acceptsMatchingSha256() throws Exception {
        ProductServiceImp service = new ProductServiceImp(file -> "stored.txt");
        assertEquals("stored.txt", service.insertProduct(new InsertProductRequest(
                new MockMultipartFile("file", "abc".getBytes()), ABC_SHA256.toUpperCase())));
    }

    @Test
    void rejectsWrongAndMalformedChecksumBeforeSaving() {
        AtomicBoolean saved = new AtomicBoolean(false);
        ProductServiceImp service = new ProductServiceImp(file -> {
            saved.set(true);
            return "stored.txt";
        });
        for (String checksum : new String[]{"0".repeat(64), "invalid"}) {
            ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                    () -> service.insertProduct(new InsertProductRequest(
                            new MockMultipartFile("file", "abc".getBytes()), checksum)));
            assertEquals(400, exception.getStatusCode().value());
            assertEquals(false, saved.get());
        }
    }
    @Test
    void savesProductFileAndReturnsStoredFileName() throws Exception {
        FileServices fileServices = file -> "stored-image.png";
        ProductServiceImp productService = new ProductServiceImp(fileServices);
        InsertProductRequest request = new InsertProductRequest(
                new MockMultipartFile("file", "image.png", "image/png", new byte[]{1}));

        assertEquals("stored-image.png", productService.insertProduct(request));
    }

    @Test
    void rejectsMissingOrEmptyProductFile() {
        ProductServiceImp productService = new ProductServiceImp(file -> "stored-image.png");

        assertThrows(IllegalArgumentException.class, () -> productService.insertProduct(null));
        assertThrows(IllegalArgumentException.class, () -> productService.insertProduct(
                new InsertProductRequest(new MockMultipartFile("file", new byte[0]))));
    }

    @Test
    void persistsProductAndVariantDetailsAfterValidatingReferences() throws Exception {
        BrandRepository brands = mock(BrandRepository.class);
        ColorRepository colors = mock(ColorRepository.class);
        SizeRepository sizes = mock(SizeRepository.class);
        ProductRepository products = mock(ProductRepository.class);
        VariantRepository variants = mock(VariantRepository.class);
        BrandEntity brand = new BrandEntity();
        ColorEntity color = new ColorEntity();
        SizeEntity size = new SizeEntity();
        when(brands.findById(1)).thenReturn(Optional.of(brand));
        when(colors.findById(2)).thenReturn(Optional.of(color));
        when(sizes.findById(3)).thenReturn(Optional.of(size));
        when(products.save(any(ProductEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));
        ProductServiceImp service = new ProductServiceImp(file -> "stored.png", products, variants,
                brands, colors, sizes);
        InsertProductRequest request = new InsertProductRequest(
                new MockMultipartFile("file", "image.png", "image/png", new byte[]{1}),
                "Test product", null, "Description", 1, 2, 3, 5,
                new java.math.BigDecimal("12.50"));

        assertEquals("stored.png", service.insertProduct(request));

        verify(products).save(any(ProductEntity.class));
        org.mockito.ArgumentCaptor<VariantEntity> variantCaptor =
                org.mockito.ArgumentCaptor.forClass(VariantEntity.class);
        verify(variants).save(variantCaptor.capture());
        VariantEntity savedVariant = variantCaptor.getValue();
        assertEquals("stored.png", savedVariant.getImages());
        assertEquals(5, savedVariant.getQuantity());
        assertEquals(new java.math.BigDecimal("12.50"), savedVariant.getPrice());
        assertEquals(color, savedVariant.getColor());
        assertEquals(size, savedVariant.getSize());
    }
}
