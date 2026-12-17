package com.farm.controller;
import com.farm.model.LandPlot;
import com.farm.service.*;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
/**
 * Принимает HTML-формы участков, проверяет ввод и делегирует работу сервису.
 */
@Controller @RequestMapping("/land-plots")
public class LandPlotController {
    /**
     * Сервис бизнес-операций.
     */
    private final LandPlotService service;
    /**
     * Создаёт объект и инициализирует его зависимости или исходные данные.
     * @param service сервис бизнес-операций
     */
    public LandPlotController(LandPlotService service) { this.service = service; }
    /**
     * Ограничивает привязку запроса предметными полями записи.
     * @param binder настройки привязки полей HTTP-запроса
     */
    @InitBinder("record") void recordBinder(WebDataBinder binder) { binder.setAllowedFields("name", "area", "location", "status"); }
    /**
     * Отображает список записей с учётом доступных пользователю действий.
     * @param filter совместные условия поиска и сортировки
     * @param errors результат привязки и проверки формы
     * @param model модель HTML-страницы
     * @return имя HTML-шаблона или адрес перенаправления
     */
    @GetMapping String list(@Valid @ModelAttribute("filter") LandPlotFilter filter, BindingResult errors, Model model) {
        if (!LandPlotService.SORT_FIELDS.contains(filter.getSort())) errors.rejectValue("sort", "invalid", "Некорректное поле сортировки");
        model.addAttribute("records", errors.hasErrors() ? List.of() : service.search(filter));
        
        return "land-plots";
    }
    /**
     * Подготавливает пустую форму добавления записи.
     * @param model модель HTML-страницы
     * @return имя HTML-шаблона или адрес перенаправления
     */
    @GetMapping("/new") String add(Model model) { model.addAttribute("record", new LandPlot()); return form(model, null); }
    /**
     * Загружает существующую запись в форму редактирования.
     * @param id идентификатор записи
     * @param model модель HTML-страницы
     * @return имя HTML-шаблона или адрес перенаправления
     */
    @GetMapping("/{id}/edit") String edit(@PathVariable Long id, Model model) { model.addAttribute("record", service.get(id)); return form(model, id); }
    /**
     * Подготавливает модель и выбирает шаблон формы записи.
     * @param model модель HTML-страницы
     * @param id идентификатор записи
     * @return имя HTML-шаблона или адрес перенаправления
     */
    private String form(Model model, Long id) { model.addAttribute("recordId", id); return "land-plots-form"; }
    /**
     * Проверяет форму, создаёт запись и перенаправляет к списку.
     * @param input данные создаваемой или изменяемой записи
     * @param errors результат привязки и проверки формы
     * @param model модель HTML-страницы
     * @param flash сообщения для следующего запроса после перенаправления
     * @return имя HTML-шаблона или адрес перенаправления
     */
    @PostMapping String create(@Valid @ModelAttribute("record") LandPlot input, BindingResult errors, Model model, RedirectAttributes flash) {
        if (errors.hasErrors()) return form(model, null);
        service.create(input); flash.addFlashAttribute("message", "Запись добавлена"); return "redirect:/land-plots";
    }
    /**
     * Проверяет форму, сохраняет изменения записи и перенаправляет к списку.
     * @param id идентификатор записи
     * @param input данные создаваемой или изменяемой записи
     * @param errors результат привязки и проверки формы
     * @param model модель HTML-страницы
     * @param flash сообщения для следующего запроса после перенаправления
     * @return имя HTML-шаблона или адрес перенаправления
     */
    @PostMapping("/{id}") String update(@PathVariable Long id, @Valid @ModelAttribute("record") LandPlot input, BindingResult errors, Model model, RedirectAttributes flash) {
        service.get(id);
        if (errors.hasErrors()) return form(model, id);
        service.update(id, input); flash.addFlashAttribute("message", "Изменения сохранены"); return "redirect:/land-plots";
    }
    /**
     * Удаляет запись через сервис и перенаправляет к списку.
     * @param id идентификатор записи
     * @param flash сообщения для следующего запроса после перенаправления
     * @return имя HTML-шаблона или адрес перенаправления
     */
    @PostMapping("/{id}/delete") String delete(@PathVariable Long id, RedirectAttributes flash) {
        service.delete(id); flash.addFlashAttribute("message", "Запись удалена"); return "redirect:/land-plots";
    }
}
