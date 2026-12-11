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

    // ИЗМЕНЕНО: EAGER вместо LAZY
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    // ИЗМЕНЕНО: EAGER вместо LAZY
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "seller_id", nullable = false)
    private User seller;

    @Column(nullable = false)
    private Integer quantity = 1;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal soldPrice;

    @Column(nullable = false)
    private LocalDateTime soldAt = LocalDateTime.now();

    private String comment;

    public BigDecimal getTotal() {
        return soldPrice.multiply(BigDecimal.valueOf(quantity));
    }
}