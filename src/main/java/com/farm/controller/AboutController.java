package com.farm.controller;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
/**
 * Отображает страницу со сведениями об авторе курсовой работы.
 */
@Controller
public class AboutController {
    /** Создаёт объект с исходными значениями полей. */
    public AboutController() {}

    /**
     * Отображает страницу автора курсовой работы.
     * @return имя HTML-шаблона или адрес перенаправления
     */
    @GetMapping("/about") String about() { return "about"; }
}
