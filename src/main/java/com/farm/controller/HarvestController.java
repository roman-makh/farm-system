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
/** Обрабатывает формы урожая, выбор посева и сообщения бизнес-валидации через сервисы. */
@Controller @RequestMapping("/harvests")
public class HarvestController {
    private final HarvestService service;
    private final CropService crops;
    private final PlantingService plantings;
    public HarvestController(HarvestService service, CropService crops, PlantingService plantings) {
        this.service = service; this.crops = crops; this.plantings = plantings;
    }
    @InitBinder("record") void binder(WebDataBinder binder) { binder.setAllowedFields("plantingId", "harvestDate", "weight"); }
    private void choices(Model model) { model.addAttribute("crops", crops.choices()); model.addAttribute("plantings", plantings.choices()); }
    @GetMapping String list(@Valid @ModelAttribute("filter") ProductionFilter filter, BindingResult errors, Model model) {
        if (!HarvestService.SORT_FIELDS.contains(filter.getSort())) errors.rejectValue("sort", "invalid", "Некорректное поле сортировки");
        model.addAttribute("records", errors.hasErrors() ? List.of() : service.search(filter)); choices(model); return "harvests";
    }
    private String form(Model model, Long id) { choices(model); model.addAttribute("recordId", id); return "harvests-form"; }
    @GetMapping("/new") String add(Model model) { model.addAttribute("record", new HarvestForm()); return form(model, null); }
    @GetMapping("/{id}/edit") String edit(@PathVariable Long id, Model model) { model.addAttribute("record", HarvestForm.from(service.get(id))); return form(model, id); }
    private void businessError(BindingResult errors, BusinessRuleException ex) {
        if (ex.getField() == null) errors.reject("business", ex.getMessage());
        else errors.rejectValue(ex.getField(), "business", ex.getMessage());
    }
    @PostMapping String create(@Valid @ModelAttribute("record") HarvestForm input, BindingResult errors, Model model, RedirectAttributes flash) {
        if (!errors.hasErrors()) { try { service.create(input); } catch (BusinessRuleException ex) { businessError(errors, ex); } }
        if (errors.hasErrors()) return form(model, null);
        flash.addFlashAttribute("message", "Запись добавлена"); return "redirect:/harvests";
    }
    @PostMapping("/{id}") String update(@PathVariable Long id, @Valid @ModelAttribute("record") HarvestForm input, BindingResult errors, Model model, RedirectAttributes flash) {
        service.get(id);
        if (!errors.hasErrors()) { try { service.update(id, input); } catch (BusinessRuleException ex) { businessError(errors, ex); } }
        if (errors.hasErrors()) return form(model, id);
        flash.addFlashAttribute("message", "Изменения сохранены"); return "redirect:/harvests";
    }
    @PostMapping("/{id}/delete") String delete(@PathVariable Long id, RedirectAttributes flash) {
        service.delete(id); flash.addFlashAttribute("message", "Запись удалена"); return "redirect:/harvests";
    }
}
