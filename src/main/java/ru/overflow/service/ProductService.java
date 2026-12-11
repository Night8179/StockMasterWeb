package ru.overflow.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.overflow.dto.AnalyticsDto;
import ru.overflow.dto.ProductDto;
import ru.overflow.dto.SaleDto;
import ru.overflow.entity.Product;
import ru.overflow.entity.Sale;
import ru.overflow.entity.User;
import ru.overflow.repository.ProductRepository;
import ru.overflow.repository.SaleRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final SaleRepository saleRepository;

    // --- ТОВАРЫ ---

    @Transactional(readOnly = true)
    public List<Product> listProducts(User seller, String sortBy, String dir) {
        return productRepository.findAllBySellerId(seller.getId(), buildSort(sortBy, dir));
    }

    @Transactional
    public Product create(User seller, ProductDto dto) {
        Product p = new Product();
        apply(p, dto);
        p.setSeller(seller);
        return productRepository.save(p);
    }

    @Transactional
    public Product update(User seller, Long id, ProductDto dto) {
        Product p = productRepository.findByIdAndSellerId(id, seller.getId())
                .orElseThrow(() -> new IllegalArgumentException("Товар не найден"));
        apply(p, dto);
        return productRepository.save(p);
    }

    @Transactional
    public void delete(User seller, Long id) {
        Product p = productRepository.findByIdAndSellerId(id, seller.getId())
                .orElseThrow(() -> new IllegalArgumentException("Товар не найден"));
        productRepository.delete(p);
    }

    // --- ПРОДАЖИ ---

    @Transactional
    public Sale registerSale(User seller, Long productId, SaleDto dto) {
        Product p = productRepository.findByIdAndSellerId(productId, seller.getId())
                .orElseThrow(() -> new IllegalArgumentException("Товар не найден"));

        if (p.getQuantity() < dto.getQuantity()) {
            throw new IllegalArgumentException("Недостаточно товара на складе");
        }

        p.setQuantity(p.getQuantity() - dto.getQuantity());
        productRepository.save(p);

        Sale sale = new Sale();
        sale.setProduct(p);
        sale.setSeller(seller);
        sale.setQuantity(dto.getQuantity());
        sale.setSoldPrice(dto.getSoldPrice());
        sale.setComment(dto.getComment());
        return saleRepository.save(sale);
    }

    @Transactional(readOnly = true)
    public List<Sale> listSales(User seller, String sortBy, String dir) {
        return saleRepository.findAllBySellerId(seller.getId(), buildSort(sortBy, dir));
    }

    // --- АДМИНКА ---

    @Transactional(readOnly = true)
    public List<Product> listAllProducts() {
        return productRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));
    }

    @Transactional(readOnly = true)
    public List<Sale> listAllSales() {
        return saleRepository.findAll(Sort.by(Sort.Direction.DESC, "soldAt"));
    }

    @Transactional
    public void deleteProductById(Long id) {
        productRepository.deleteById(id);
    }

    // --- АНАЛИТИКА ДЛЯ ПРОДАВЦА ---

    @Transactional(readOnly = true)
    public AnalyticsDto buildAnalytics(User seller, LocalDate dateFrom, LocalDate dateTo) {
        LocalDate today = LocalDate.now();
        if (dateTo == null) dateTo = today;
        if (dateFrom == null) dateFrom = dateTo.minusDays(29);

        if (dateFrom.isAfter(dateTo)) {
            LocalDate tmp = dateFrom;
            dateFrom = dateTo;
            dateTo = tmp;
        }

        LocalDateTime from = dateFrom.atStartOfDay();
        LocalDateTime to = dateTo.atTime(LocalTime.MAX);

        List<Sale> sales = saleRepository.findAllBySellerIdAndPeriod(seller.getId(), from, to);

        BigDecimal totalRevenue = BigDecimal.ZERO;
        long totalItemsSold = 0;
        for (Sale s : sales) {
            BigDecimal line = s.getSoldPrice().multiply(BigDecimal.valueOf(s.getQuantity()));
            totalRevenue = totalRevenue.add(line);
            totalItemsSold += s.getQuantity();
        }
        long totalSalesCount = sales.size();
        BigDecimal averageCheck = totalSalesCount == 0
                ? BigDecimal.ZERO
                : totalRevenue.divide(BigDecimal.valueOf(totalSalesCount), 2, RoundingMode.HALF_UP);

        Map<LocalDate, BigDecimal> revenueByDate = new TreeMap<>();
        for (LocalDate d = dateFrom; !d.isAfter(dateTo); d = d.plusDays(1)) {
            revenueByDate.put(d, BigDecimal.ZERO);
        }
        for (Sale s : sales) {
            LocalDate d = s.getSoldAt().toLocalDate();
            BigDecimal line = s.getSoldPrice().multiply(BigDecimal.valueOf(s.getQuantity()));
            revenueByDate.merge(d, line, BigDecimal::add);
        }
        List<String> dates = revenueByDate.keySet().stream()
                .map(LocalDate::toString).collect(Collectors.toList());
        List<BigDecimal> revenueByDay = new ArrayList<>(revenueByDate.values());

        List<Object[]> itemsRows = saleRepository.findItemsSoldByProduct(seller.getId(), from, to);
        List<String> productNames = new ArrayList<>();
        List<Long> itemsSoldByProduct = new ArrayList<>();
        for (Object[] row : itemsRows) {
            productNames.add((String) row[0]);
            itemsSoldByProduct.add(((Number) row[1]).longValue());
        }

        List<Object[]> topRows = saleRepository.findTopProductsByRevenue(seller.getId(), from, to);
        List<String> topProductNames = new ArrayList<>();
        List<BigDecimal> topProductRevenue = new ArrayList<>();
        int limit = Math.min(5, topRows.size());
        for (int i = 0; i < limit; i++) {
            Object[] row = topRows.get(i);
            topProductNames.add((String) row[0]);
            topProductRevenue.add((BigDecimal) row[1]);
        }

        return new AnalyticsDto(
                totalRevenue,
                totalRevenue,
                totalSalesCount,
                totalItemsSold,
                averageCheck,
                dates,
                revenueByDay,
                productNames,
                itemsSoldByProduct,
                topProductNames,
                topProductRevenue
        );
    }

    // --- helpers ---

    private void apply(Product p, ProductDto dto) {
        p.setName(dto.getName());
        p.setDescription(dto.getDescription());
        p.setListPrice(dto.getListPrice());
        p.setQuantity(dto.getQuantity());
    }

    private Sort buildSort(String sortBy, String dir) {
        Sort.Direction d = "desc".equalsIgnoreCase(dir) ? Sort.Direction.DESC : Sort.Direction.ASC;
        String field = switch (sortBy == null ? "" : sortBy) {
            case "name"      -> "name";
            case "quantity"  -> "quantity";
            case "listPrice" -> "listPrice";
            case "createdAt" -> "createdAt";
            default          -> "createdAt";
        };
        return Sort.by(d, field);
    }
}