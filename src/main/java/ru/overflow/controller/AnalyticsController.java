package ru.overflow.controller;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import ru.overflow.dto.AnalyticsDto;
import ru.overflow.dto.AnalyticsFilterDto;
import ru.overflow.entity.User;
import ru.overflow.service.ProductService;

import java.time.LocalDate;

@Controller
@RequestMapping("/seller/analytics")
@RequiredArgsConstructor
public class AnalyticsController {

    private final ProductService productService;

    private User me(HttpSession s) { return (User) s.getAttribute("currentUser"); }

    /**
     * Страница аналитики. Если даты не переданы — берём последние 30 дней.
     * Данные отдаются как на сервер (Thymeleaf для сводки),
     * так и в JSON через отдельный endpoint для Chart.js.
     */
    @GetMapping
    public String showAnalytics(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,
            HttpSession session, Model model) {

        User u = me(session);
        if (u == null) return "redirect:/login?error=Сначала войдите";

        // Дефолт: последние 30 дней
        LocalDate today = LocalDate.now();
        LocalDate to = (dateTo != null) ? dateTo : today;
        LocalDate from = (dateFrom != null) ? dateFrom : to.minusDays(29);

        AnalyticsDto analytics = productService.buildAnalytics(u, from, to);

        AnalyticsFilterDto filter = new AnalyticsFilterDto();
        filter.setDateFrom(from);
        filter.setDateTo(to);

        model.addAttribute("analytics", analytics);
        model.addAttribute("filter", filter);
        model.addAttribute("user", u);
        return "seller/analytics";
    }

    /**
     * JSON-endpoint для Chart.js (если хотите грузить данные асинхронно).
     * Можно не использовать, если рендерить данные прямо в HTML через Thymeleaf.
     */
    @GetMapping("/data")
    @ResponseBody
    public AnalyticsDto getAnalyticsData(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,
            HttpSession session) {

        User u = me(session);
        if (u == null) throw new IllegalStateException("Не авторизован");

        LocalDate today = LocalDate.now();
        LocalDate to = (dateTo != null) ? dateTo : today;
        LocalDate from = (dateFrom != null) ? dateFrom : to.minusDays(29);
        return productService.buildAnalytics(u, from, to);
    }
}