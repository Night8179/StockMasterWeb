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

    private boolean isAdmin(HttpSession session) {
        User u = (User) session.getAttribute("currentUser");
        return u != null && u.isAdmin();
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        if (!isAdmin(session)) return "redirect:/login?error=access_denied"; // ИСПРАВЛЕНО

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

    @GetMapping("/users")
    public String listUsers(HttpSession session, Model model) {
        if (!isAdmin(session)) return "redirect:/login?error=access_denied";
        model.addAttribute("users", userService.getAllUsers());
        model.addAttribute("admin", session.getAttribute("currentUser"));
        return "admin/users";
    }

    @GetMapping("/users/{id}")
    public String userCard(@PathVariable Long id, HttpSession session, Model model) {
        if (!isAdmin(session)) return "redirect:/login?error=access_denied";
        User user = userService.getUserById(id);
        if (user == null) return "redirect:/admin/users?error=user_not_found"; // ИСПРАВЛЕНО
        model.addAttribute("user", user);
        model.addAttribute("admin", session.getAttribute("currentUser"));
        return "admin/user-card";
    }

    @PostMapping("/users/{id}/delete")
    public String deleteUser(@PathVariable Long id, HttpSession session) {
        if (!isAdmin(session)) return "redirect:/login?error=access_denied";
        userService.deleteUser(id);
        return "redirect:/admin/users?success=user_deleted"; // ИСПРАВЛЕНО
    }

    @GetMapping("/products")
    public String listAllProducts(HttpSession session, Model model) {
        if (!isAdmin(session)) return "redirect:/login?error=access_denied";
        model.addAttribute("products", productService.listAllProducts());
        model.addAttribute("admin", session.getAttribute("currentUser"));
        return "admin/products";
    }

    @PostMapping("/products/{id}/delete")
    public String deleteProduct(@PathVariable Long id, HttpSession session) {
        if (!isAdmin(session)) return "redirect:/login?error=access_denied";
        productService.deleteProductById(id);
        return "redirect:/admin/products?success=product_deleted"; // ИСПРАВЛЕНО
    }

    @GetMapping("/sales")
    public String listAllSales(HttpSession session, Model model) {
        if (!isAdmin(session)) return "redirect:/login?error=access_denied";
        model.addAttribute("sales", productService.listAllSales());
        model.addAttribute("admin", session.getAttribute("currentUser"));
        return "admin/sales";
    }
}