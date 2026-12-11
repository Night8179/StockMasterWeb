package ru.overflow.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "sales")
@Data
@NoArgsConstructor
public class Sale {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "seller_id", nullable = false)
    private User seller;

    @Column(nullable = false)
    private Integer quantity = 1;

    // за сколько реально продан (за единицу или за всю партию — решаем: за единицу)
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal soldPrice;

    @Column(nullable = false)
    private LocalDateTime soldAt = LocalDateTime.now();

    private String comment;
}