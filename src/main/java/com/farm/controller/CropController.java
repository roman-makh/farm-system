package com.farm.controller;
import com.farm.model.Crop;
import com.farm.service.*;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
/** Принимает HTML-формы культур и совместные параметры списка, делегируя операции сервису. */
@Controller @RequestMapping("/crops")
public class CropController {
    private final CropService service;
    public CropController(CropService service) { this.service = service; }
    @InitBinder("record") void recordBinder(WebDataBinder binder) { binder.setAllowedFields("name", "type"); }
    @GetMapping String list(@Valid @ModelAttribute("filter") CropFilter filter, BindingResult errors, Model model) {
        if (!CropService.SORT_FIELDS.contains(filter.getSort())) errors.rejectValue("sort", "invalid", "Некорректное поле сортировки");
        model.addAttribute("records", errors.hasErrors() ? List.of() : service.search(filter));
        model.addAttribute("types", service.types());
        return "crops";
    }
    @GetMapping("/new") String add(Model model) { model.addAttribute("record", new Crop()); return form(model, null); }
    @GetMapping("/{id}/edit") String edit(@PathVariable Long id, Model model) { model.addAttribute("record", service.get(id)); return form(model, id); }
    private String form(Model model, Long id) { model.addAttribute("recordId", id); return "crops-form"; }
    @PostMapping String create(@Valid @ModelAttribute("record") Crop input, BindingResult errors, Model model, RedirectAttributes flash) {
        if (errors.hasErrors()) return form(model, null);
        service.create(input); flash.addFlashAttribute("message", "Запись добавлена"); return "redirect:/crops";
    }
    @PostMapping("/{id}") String update(@PathVariable Long id, @Valid @ModelAttribute("record") Crop input, BindingResult errors, Model model, RedirectAttributes flash) {
        service.get(id);
        if (errors.hasErrors()) return form(model, id);
        service.update(id, input); flash.addFlashAttribute("message", "Изменения сохранены"); return "redirect:/crops";
    }
    @PostMapping("/{id}/delete") String delete(@PathVariable Long id, RedirectAttributes flash) {
        service.delete(id); flash.addFlashAttribute("message", "Запись удалена"); return "redirect:/crops";
    }
}
