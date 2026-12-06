package ru.overflow.repository;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.overflow.entity.Sale;
import java.util.List;

public interface SaleRepository extends JpaRepository<Sale, Long> {
    List<Sale> findAllBySellerId(Long sellerId, Sort sort);
    List<Sale> findAllByProductIdAndSellerId(Long productId, Long sellerId, Sort sort);
}