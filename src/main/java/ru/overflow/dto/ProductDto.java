package ru.overflow.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class ProductDto {
    @NotBlank(message = "Название обязательно")
    private String name;

    private String description;

    @DecimalMin(value = "0.0", inclusive = false)
    private BigDecimal listPrice;

    @NotNull @Min(0)
    private Integer quantity;
}