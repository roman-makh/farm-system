package com.farm.controller;
import com.farm.service.StatisticsService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
/**
 * Передаёт в HTML-модель четыре показателя StatisticsService для авторизованного пользователя.
 */
@Controller
public class StatisticsController {
    /**
     * Сервис бизнес-операций.
     */
    private final StatisticsService service;
    /**
     * Создаёт объект и инициализирует его зависимости или исходные данные.
     * @param service сервис бизнес-операций
     */
    public StatisticsController(StatisticsService service) { this.service = service; }
    /**
     * Передаёт показатели и данные диаграмм в шаблон статистики.
     * @param model модель HTML-страницы
     * @return имя HTML-шаблона или адрес перенаправления
     */
    @GetMapping("/statistics") String statistics(Model model) { model.addAttribute("statistics", service.getStatistics()); return "statistics"; }
}
