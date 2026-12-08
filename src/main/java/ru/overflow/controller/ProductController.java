package ru.overflow.controller;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import ru.overflow.dto.ProductDto;
import ru.overflow.dto.SaleDto;
import ru.overflow.entity.Product;
import ru.overflow.entity.User;
import ru.overflow.service.ProductService;

@Controller
@RequestMapping("/seller/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    private User me(HttpSession s) { return (User) s.getAttribute("currentUser"); }

    // --- список товаров ---
    @GetMapping
    public String list(@RequestParam(defaultValue = "createdAt") String sortBy,
                       @RequestParam(defaultValue = "desc") String dir,
                       HttpSession s, Model m) {
        User u = me(s);
        if (u == null) return "redirect:/login?error=auth_required"; // ИСПРАВЛЕНО

        m.addAttribute("products", productService.listProducts(u, sortBy, dir));
        m.addAttribute("sortBy", sortBy);
        m.addAttribute("dir", dir);
        m.addAttribute("user", u);
        return "seller/products";
    }

    // --- форма создания / редактирования товара ---
    @GetMapping("/new")
    public String showNew(HttpSession s, Model m) {
        if (me(s) == null) return "redirect:/login?error=auth_required"; // ИСПРАВЛЕНО
        m.addAttribute("productDto", new ProductDto());
        return "seller/product-form";
    }

    @GetMapping("/{id}/edit")
    public String showEdit(@PathVariable Long id, HttpSession s, Model m) {
        User u = me(s);
        if (u == null) return "redirect:/login?error=auth_required"; // ИСПРАВЛЕНО
        Product p = productService.listProducts(u, "createdAt", "desc")
                .stream().filter(x -> x.getId().equals(id)).findFirst().orElse(null);
        if (p == null) return "redirect:/seller/products?error=product_not_found"; // ИСПРАВЛЕНО

        ProductDto dto = new ProductDto();
        dto.setName(p.getName());
        dto.setDescription(p.getDescription());
        dto.setListPrice(p.getListPrice());
        dto.setQuantity(p.getQuantity());
        m.addAttribute("productDto", dto);
        m.addAttribute("productId", id);
        return "seller/product-form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("productDto") ProductDto dto, BindingResult br,
                         HttpSession s, Model m) {
        User u = me(s);
        if (u == null) return "redirect:/login?error=auth_required"; // ИСПРАВЛЕНО
        if (br.hasErrors()) return "seller/product-form";
        productService.create(u, dto);
        return "redirect:/seller/products";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("productDto") ProductDto dto,
                         BindingResult br, HttpSession s, Model m) {
        User u = me(s);
        if (u == null) return "redirect:/login?error=auth_required"; // ИСПРАВЛЕНО
        if (br.hasErrors()) { m.addAttribute("productId", id); return "seller/product-form"; }
        try { productService.update(u, id, dto); }
        catch (Exception e) { m.addAttribute("errorMessage", e.getMessage()); m.addAttribute("productId", id); return "seller/product-form"; }
        return "redirect:/seller/products";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, HttpSession s) {
        User u = me(s);
        if (u == null) return "redirect:/login?error=auth_required"; // ИСПРАВЛЕНО
        productService.delete(u, id);
        return "redirect:/seller/products";
    }

    // --- фиксация продажи: "за сколько продался" ---
    @GetMapping("/{id}/sell")
    public String showSell(@PathVariable Long id, HttpSession s, Model m) {
        if (me(s) == null) return "redirect:/login?error=auth_required"; // ИСПРАВЛЕНО
        m.addAttribute("saleDto", new SaleDto());
        m.addAttribute("productId", id);
        return "seller/sale-form";
    }

    @PostMapping("/{id}/sell")
    public String sell(@PathVariable Long id, @Valid @ModelAttribute("saleDto") SaleDto dto,
                       BindingResult br, HttpSession s, Model m) {
        User u = me(s);
        if (u == null) return "redirect:/login?error=auth_required"; // ИСПРАВЛЕНО
        if (br.hasErrors()) { m.addAttribute("productId", id); return "seller/sale-form"; }
        try { productService.registerSale(u, id, dto); }
        catch (Exception e) {
            m.addAttribute("errorMessage", e.getMessage());
            m.addAttribute("productId", id);
            return "seller/sale-form";
        }
        return "redirect:/seller/products?success=sale_success"; // ИСПРАВЛЕНО
    }
}