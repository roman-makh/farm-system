package com.farm.controller;
import com.farm.service.StatisticsService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
/** Передаёт в HTML-модель четыре показателя StatisticsService для авторизованного пользователя. */
@Controller
public class StatisticsController {
    private final StatisticsService service;
    public StatisticsController(StatisticsService service) { this.service = service; }
    @GetMapping("/statistics") String statistics(Model model) { model.addAttribute("statistics", service.getStatistics()); return "statistics"; }
}
