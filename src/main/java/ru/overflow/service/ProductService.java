package ru.overflow.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.overflow.dto.ProductDto;
import ru.overflow.dto.SaleDto;
import ru.overflow.entity.Product;
import ru.overflow.entity.Sale;
import ru.overflow.entity.User;
import ru.overflow.repository.ProductRepository;
import ru.overflow.repository.SaleRepository;

import java.util.List;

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

    // --- НОВОЕ: методы для админки ---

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