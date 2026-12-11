package ru.overflow.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class SaleDto {

    @NotNull(message = "Количество обязательно")
    @Min(value = 1, message = "Минимум 1 штука")
    private Integer quantity = 1;

    @NotNull(message = "Цена продажи обязательна")
    @DecimalMin(value = "0.0", inclusive = false, message = "Цена должна быть > 0")
    private BigDecimal soldPrice;

    private String comment;
}