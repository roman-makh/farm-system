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
/** Принимает HTML-формы участков, проверяет ввод и делегирует работу сервису. */
@Controller @RequestMapping("/land-plots")
public class LandPlotController {
    private final LandPlotService service;
    public LandPlotController(LandPlotService service) { this.service = service; }
    @InitBinder("record") void recordBinder(WebDataBinder binder) { binder.setAllowedFields("name", "area", "location", "status"); }
    @GetMapping String list(@Valid @ModelAttribute("filter") LandPlotFilter filter, BindingResult errors, Model model) {
        if (!LandPlotService.SORT_FIELDS.contains(filter.getSort())) errors.rejectValue("sort", "invalid", "Некорректное поле сортировки");
        model.addAttribute("records", errors.hasErrors() ? List.of() : service.search(filter));
        
        return "land-plots";
    }
    @GetMapping("/new") String add(Model model) { model.addAttribute("record", new LandPlot()); return form(model, null); }
    @GetMapping("/{id}/edit") String edit(@PathVariable Long id, Model model) { model.addAttribute("record", service.get(id)); return form(model, id); }
    private String form(Model model, Long id) { model.addAttribute("recordId", id); return "land-plots-form"; }
    @PostMapping String create(@Valid @ModelAttribute("record") LandPlot input, BindingResult errors, Model model, RedirectAttributes flash) {
        if (errors.hasErrors()) return form(model, null);
        service.create(input); flash.addFlashAttribute("message", "Запись добавлена"); return "redirect:/land-plots";
    }
    @PostMapping("/{id}") String update(@PathVariable Long id, @Valid @ModelAttribute("record") LandPlot input, BindingResult errors, Model model, RedirectAttributes flash) {
        service.get(id);
        if (errors.hasErrors()) return form(model, id);
        service.update(id, input); flash.addFlashAttribute("message", "Изменения сохранены"); return "redirect:/land-plots";
    }
    @PostMapping("/{id}/delete") String delete(@PathVariable Long id, RedirectAttributes flash) {
        service.delete(id); flash.addFlashAttribute("message", "Запись удалена"); return "redirect:/land-plots";
    }
}
