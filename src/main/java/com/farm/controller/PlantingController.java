package com.farm.controller;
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
 * Обрабатывает формы посевов и получает записи и варианты связей через сервисный слой.
 */
@Controller @RequestMapping("/plantings")
public class PlantingController {
    /**
     * Сервис бизнес-операций.
     */
    private final PlantingService service;
    /**
     * Доступ к земельным участкам.
     */
    private final LandPlotService plots;
    /**
     * Доступ к культурам.
     */
    private final CropService crops;
    /**
     * Создаёт объект и инициализирует его зависимости или исходные данные.
     * @param service сервис бизнес-операций
     * @param plots доступ к земельным участкам
     * @param crops доступ к культурам
     */
    public PlantingController(PlantingService service, LandPlotService plots, CropService crops) {
        this.service = service; this.plots = plots; this.crops = crops;
    }
    /**
     * Ограничивает привязку запроса разрешёнными полями формы.
     * @param binder настройки привязки полей HTTP-запроса
     */
    @InitBinder("record") void binder(WebDataBinder binder) { binder.setAllowedFields("landPlotId", "cropId", "plantingDate"); }
    /**
     * Возвращает доступные записи для выбора связанных сущностей в форме.
     * @param model модель HTML-страницы
     */
    private void choices(Model model) { model.addAttribute("plots", plots.choices()); model.addAttribute("crops", crops.choices()); }
    /**
     * Отображает список записей с учётом доступных пользователю действий.
     * @param filter совместные условия поиска и сортировки
     * @param errors результат привязки и проверки формы
     * @param model модель HTML-страницы
     * @return имя HTML-шаблона или адрес перенаправления
     */
    @GetMapping String list(@Valid @ModelAttribute("filter") ProductionFilter filter, BindingResult errors, Model model) {
        if (!PlantingService.SORT_FIELDS.contains(filter.getSort())) errors.rejectValue("sort", "invalid", "Некорректное поле сортировки");
        model.addAttribute("records", errors.hasErrors() ? List.of() : service.search(filter)); choices(model); return "plantings";
    }
    /**
     * Подготавливает модель и выбирает шаблон формы записи.
     * @param model модель HTML-страницы
     * @param id идентификатор записи
     * @return имя HTML-шаблона или адрес перенаправления
     */
    private String form(Model model, Long id) { choices(model); model.addAttribute("recordId", id); return "plantings-form"; }
    /**
     * Подготавливает пустую форму добавления записи.
     * @param model модель HTML-страницы
     * @return имя HTML-шаблона или адрес перенаправления
     */
    @GetMapping("/new") String add(Model model) { model.addAttribute("record", new PlantingForm()); return form(model, null); }
    /**
     * Загружает существующую запись в форму редактирования.
     * @param id идентификатор записи
     * @param model модель HTML-страницы
     * @return имя HTML-шаблона или адрес перенаправления
     */
    @GetMapping("/{id}/edit") String edit(@PathVariable Long id, Model model) { model.addAttribute("record", PlantingForm.from(service.get(id))); return form(model, id); }
    /**
     * Связывает нарушение бизнес-правила с ошибкой поля или формы.
     * @param errors результат привязки и проверки формы
     * @param ex обрабатываемое исключение
     */
    private void businessError(BindingResult errors, BusinessRuleException ex) {
        if (ex.getField() == null) errors.reject("business", ex.getMessage());
        else errors.rejectValue(ex.getField(), "business", ex.getMessage());
    }
    /**
     * Проверяет форму, создаёт запись и перенаправляет к списку.
     * @param input данные создаваемой или изменяемой записи
     * @param errors результат привязки и проверки формы
     * @param model модель HTML-страницы
     * @param flash сообщения для следующего запроса после перенаправления
     * @return имя HTML-шаблона или адрес перенаправления
     */
    @PostMapping String create(@Valid @ModelAttribute("record") PlantingForm input, BindingResult errors, Model model, RedirectAttributes flash) {
        if (!errors.hasErrors()) { try { service.create(input); } catch (BusinessRuleException ex) { businessError(errors, ex); } }
        if (errors.hasErrors()) return form(model, null);
        flash.addFlashAttribute("message", "Запись добавлена"); return "redirect:/plantings";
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
    @PostMapping("/{id}") String update(@PathVariable Long id, @Valid @ModelAttribute("record") PlantingForm input, BindingResult errors, Model model, RedirectAttributes flash) {
        service.get(id);
        if (!errors.hasErrors()) { try { service.update(id, input); } catch (BusinessRuleException ex) { businessError(errors, ex); } }
        if (errors.hasErrors()) return form(model, id);
        flash.addFlashAttribute("message", "Изменения сохранены"); return "redirect:/plantings";
    }
    /**
     * Удаляет запись через сервис и перенаправляет к списку.
     * @param id идентификатор записи
     * @param flash сообщения для следующего запроса после перенаправления
     * @return имя HTML-шаблона или адрес перенаправления
     */
    @PostMapping("/{id}/delete") String delete(@PathVariable Long id, RedirectAttributes flash) {
        service.delete(id); flash.addFlashAttribute("message", "Запись удалена"); return "redirect:/plantings";
    }
}
