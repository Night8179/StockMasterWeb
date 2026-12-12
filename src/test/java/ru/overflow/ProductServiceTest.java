package ru.overflow;

import org.junit.jupiter.api.Test;
import ru.overflow.dto.SaleDto;
import ru.overflow.entity.*;
import ru.overflow.repository.*;
import ru.overflow.service.ProductService;
import java.math.BigDecimal;
import java.util.Optional;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProductServiceTest {
    final ProductRepository products = mock(ProductRepository.class);
    final SaleRepository sales = mock(SaleRepository.class);
    final ProductService service = new ProductService(products, sales);
    final User owner = new User();

    @Test void exactMoney() {
        Sale sale = new Sale();
        sale.setSoldPrice(new BigDecimal("19.99"));
        sale.setQuantity(3);
        assertThat(sale.getTotal()).isEqualByComparingTo("59.97");
    }

    @Test void shortageDoesNotWrite() {
        owner.setId(1L);
        Product product = new Product();
        product.setQuantity(0);
        when(products.findByIdAndSellerId(2L, 1L)).thenReturn(Optional.of(product));
        assertThatThrownBy(() -> service.registerSale(owner, 2L, new SaleDto()))
            .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("Недостаточно");
        verify(products, never()).save(any());
        verifyNoInteractions(sales);
    }

    @Test void cannotDeleteAnotherSellersProduct() {
        owner.setId(1L);
        assertThatThrownBy(() -> service.delete(owner, 2L)).isInstanceOf(IllegalArgumentException.class);
        verify(products).findByIdAndSellerId(2L, 1L);
        verify(products, never()).delete(any());
    }
}
