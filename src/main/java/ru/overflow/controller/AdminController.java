package ru.overflow.controller;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import ru.overflow.entity.Product;
import ru.overflow.entity.Sale;
import ru.overflow.entity.User;
import ru.overflow.repository.ProductRepository;
import ru.overflow.repository.SaleRepository;
import ru.overflow.service.ProductService;
import ru.overflow.service.UserService;

import java.math.BigDecimal;
import java.util.List;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserService userService;
    private final ProductService productService;
    private final ProductRepository productRepository;
    private final SaleRepository saleRepository;

    /** Проверка: в сессии именно администратор */
    private boolean isAdmin(HttpSession session) {
        User u = (User) session.getAttribute("currentUser");
        return u != null && u.isAdmin();
    }

    /** SCR-01: Дашборд */
    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        if (!isAdmin(session)) return "redirect:/login?error=Доступ запрещен";

        List<User> users = userService.getAllUsers();
        List<Product> products = productRepository.findAll();
        List<Sale> sales = saleRepository.findAll();

        BigDecimal totalRevenue = sales.stream()
                .map(s -> s.getSoldPrice().multiply(BigDecimal.valueOf(s.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        model.addAttribute("userCount", users.size());
        model.addAttribute("productCount", products.size());
        model.addAttribute("salesCount", sales.size());
        model.addAttribute("totalRevenue", totalRevenue);
        model.addAttribute("admin", session.getAttribute("currentUser"));
        return "admin/dashboard";
    }

    /** SCR-10: Пользователи — список */
    @GetMapping("/users")
    public String listUsers(HttpSession session, Model model) {
        if (!isAdmin(session)) return "redirect:/login";
        model.addAttribute("users", userService.getAllUsers());
        return "admin/users";
    }

    /** SCR-11: Пользователь — карточка */
    @GetMapping("/users/{id}")
    public String userCard(@PathVariable Long id, HttpSession session, Model model) {
        if (!isAdmin(session)) return "redirect:/login";
        User user = userService.getUserById(id);
        if (user == null) return "redirect:/admin/users?error=Пользователь не найден";
        model.addAttribute("user", user);
        return "admin/user-card";
    }

    /** SCR-12: Удаление пользователя */
    @PostMapping("/users/{id}/delete")
    public String deleteUser(@PathVariable Long id, HttpSession session) {
        if (!isAdmin(session)) return "redirect:/login";
        userService.deleteUser(id);
        return "redirect:/admin/users?success=Пользователь удален";
    }

    /** SCR-14: Товары — список всех товаров */
    @GetMapping("/products")
    public String listAllProducts(HttpSession session, Model model) {
        if (!isAdmin(session)) return "redirect:/login";
        model.addAttribute("products", productService.listAllProducts());
        return "admin/products";
    }

    /** SCR-16: Удаление товара админом */
    @PostMapping("/products/{id}/delete")
    public String deleteProduct(@PathVariable Long id, HttpSession session) {
        if (!isAdmin(session)) return "redirect:/login";
        productService.deleteProductById(id);
        return "redirect:/admin/products?success=Товар удален";
    }

    /** SCR-20 / SCR-22: Все продажи */
    @GetMapping("/sales")
    public String listAllSales(HttpSession session, Model model) {
        if (!isAdmin(session)) return "redirect:/login";
        model.addAttribute("sales", productService.listAllSales());
        return "admin/sales";
    }
}