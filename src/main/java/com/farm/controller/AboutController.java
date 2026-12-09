package com.farm.controller;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
/** Отображает страницу со сведениями об авторе курсовой работы. */
@Controller
public class AboutController {
    @GetMapping("/about") String about() { return "about"; }
}
