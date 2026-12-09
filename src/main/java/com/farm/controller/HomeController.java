package com.farm.controller;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
/** Направляет корневой маршрут к участкам и отображает отказ в доступе. */
@Controller
public class HomeController {
    @GetMapping("/") String index() { return "redirect:/land-plots"; }
    /** Принимает forward отказа с исходным HTTP-методом, сохраняя установленный Security статус 403. */
    @RequestMapping("/access-denied") String denied() { return "access-denied"; }
}
