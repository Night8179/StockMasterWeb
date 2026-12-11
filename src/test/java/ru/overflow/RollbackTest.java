package ru.overflow;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import ru.overflow.dto.SaleDto;
import ru.overflow.entity.*;
import ru.overflow.repository.*;
import ru.overflow.service.ProductService;
import java.math.BigDecimal;
import java.util.UUID;
import static org.assertj.core.api.Assertions.*;

@SpringBootTest(properties = "spring.sql.init.data-locations=optional:classpath:/no-demo-data.sql")
@org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
class RollbackTest {
    @Autowired PlatformTransactionManager transactions;
    @Autowired ProductService service;
    @Autowired ProductRepository products;
    @Autowired UserRepository users;
    @Autowired SaleRepository sales;

    @Test void failedSaleInsertRollsBackStock() {
        var tx = new TransactionTemplate(transactions);
        var seller = new User();
        seller.setUsername(UUID.randomUUID().toString());
        seller.setFullName("QA");
        seller.setCompany("QA");
        seller.setPassword("TestOnly1");
        var product = new Product();
        product.setName("Rollback");
        product.setQuantity(5);
        product.setSeller(seller);
        tx.executeWithoutResult(status -> {
            users.save(seller);
            products.save(product);
        });
        try {
            var dto = new SaleDto();
            dto.setQuantity(2);
            dto.setSoldPrice(BigDecimal.TEN);
            // Force a real INSERT failure on the varchar(255) column.
            dto.setComment("x".repeat(256));
            assertThatThrownBy(() -> service.registerSale(seller, product.getId(), dto))
                .isInstanceOf(DataIntegrityViolationException.class);
            tx.executeWithoutResult(status -> {
                assertThat(products.findById(product.getId()).orElseThrow().getQuantity()).isEqualTo(5);
                assertThat(sales.findAllBySellerId(seller.getId(), org.springframework.data.domain.Sort.unsorted())).isEmpty();
            });
        } finally {
            tx.executeWithoutResult(status -> {
                sales.deleteAll(sales.findAllBySellerId(seller.getId(), org.springframework.data.domain.Sort.unsorted()));
                products.deleteById(product.getId());
                users.deleteById(seller.getId());
            });
        }
    }
}
