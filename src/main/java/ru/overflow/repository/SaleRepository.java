package ru.overflow.repository;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.overflow.entity.Sale;

import java.time.LocalDateTime;
import java.util.List;

public interface SaleRepository extends JpaRepository<Sale, Long> {

    List<Sale> findAllBySellerId(Long sellerId, Sort sort);
    List<Sale> findAllByProductIdAndSellerId(Long productId, Long sellerId, Sort sort);

    // --- НОВОЕ: аналитика за период ---

    /** Все продажи продавца за период */
    @Query("SELECT s FROM Sale s WHERE s.seller.id = :sellerId " +
            "AND s.soldAt >= :from AND s.soldAt <= :to")
    List<Sale> findAllBySellerIdAndPeriod(@Param("sellerId") Long sellerId,
                                          @Param("from") LocalDateTime from,
                                          @Param("to") LocalDateTime to);

    /** Выручка по дням: [дата, сумма] — сумма = soldPrice * quantity */
    @Query("SELECT FUNCTION('DATE', s.soldAt) AS d, " +
            "SUM(s.soldPrice * s.quantity) " +
            "FROM Sale s WHERE s.seller.id = :sellerId " +
            "AND s.soldAt >= :from AND s.soldAt <= :to " +
            "GROUP BY FUNCTION('DATE', s.soldAt) " +
            "ORDER BY FUNCTION('DATE', s.soldAt)")
    List<Object[]> findRevenueByDay(@Param("sellerId") Long sellerId,
                                    @Param("from") LocalDateTime from,
                                    @Param("to") LocalDateTime to);

    /** Количество проданных единиц по товарам: [название, кол-во] */
    @Query("SELECT s.product.name, SUM(s.quantity) " +
            "FROM Sale s WHERE s.seller.id = :sellerId " +
            "AND s.soldAt >= :from AND s.soldAt <= :to " +
            "GROUP BY s.product.id, s.product.name " +
            "ORDER BY SUM(s.quantity) DESC")
    List<Object[]> findItemsSoldByProduct(@Param("sellerId") Long sellerId,
                                          @Param("from") LocalDateTime from,
                                          @Param("to") LocalDateTime to);

    /** Топ-5 товаров по выручке: [название, выручка] */
    @Query("SELECT s.product.name, SUM(s.soldPrice * s.quantity) " +
            "FROM Sale s WHERE s.seller.id = :sellerId " +
            "AND s.soldAt >= :from AND s.soldAt <= :to " +
            "GROUP BY s.product.id, s.product.name " +
            "ORDER BY SUM(s.soldPrice * s.quantity) DESC")
    List<Object[]> findTopProductsByRevenue(@Param("sellerId") Long sellerId,
                                            @Param("from") LocalDateTime from,
                                            @Param("to") LocalDateTime to);
}