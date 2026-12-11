package ru.overflow.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AnalyticsDto {

    // Сводные показатели за период
    private BigDecimal totalRevenue;      // общая выручка
    private BigDecimal totalProfit;       // общая прибыль (выручка - себестоимость? нет себестоимости — считаем как выручку)
    private long totalSalesCount;         // количество продаж (сделок)
    private long totalItemsSold;          // количество проданных единиц товара
    private BigDecimal averageCheck;      // средний чек

    // Данные для линейного графика "выручка по дням"
    private List<String> dates;           // ["2024-01-01", "2024-01-02", ...]
    private List<BigDecimal> revenueByDay;

    // Данные для круговой диаграммы "продажи по товарам"
    private List<String> productNames;
    private List<Long> itemsSoldByProduct;

    // Данные для столбчатой диаграммы "топ-5 товаров по выручке"
    private List<String> topProductNames;
    private List<BigDecimal> topProductRevenue;
}