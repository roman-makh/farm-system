package com.farm.controller;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
/**
 * Направляет корневой маршрут к участкам и отображает отказ в доступе.
 */
@Controller
public class HomeController {
    /** Создаёт объект с исходными значениями полей. */
    public HomeController() {}

    /**
     * Перенаправляет с корневого адреса на список участков.
     * @return имя HTML-шаблона или адрес перенаправления
     */
    @GetMapping("/") String index() { return "redirect:/land-plots"; }
    /**
     * Принимает forward отказа с исходным HTTP-методом, сохраняя установленный Security статус 403.
     * @return имя HTML-шаблона или адрес перенаправления
     */
    @RequestMapping("/access-denied") String denied() { return "access-denied"; }
}
