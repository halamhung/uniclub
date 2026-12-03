package com.example.jwt.enity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.time.Instant;


@Getter
@Setter
@Entity(name = "variant")
public class VariantEntity {

    @Id
    @Column(name = "sku")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String images;
    private int quantity;
    private BigDecimal price;
    @Column(name = "create_date")
    private Instant createdAt;

    @ManyToOne
    @JoinColumn(name = "id_product")
    private ProductEntity product;

    @ManyToOne
    @JoinColumn(name = "id_color")
    private ColorEntity color;

    @ManyToOne
    @JoinColumn(name = "id_size")
    private SizeEntity size;

}
