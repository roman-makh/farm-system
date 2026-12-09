package com.farm.service;
import com.farm.model.*;
import com.farm.repository.HarvestRepository;
import jakarta.persistence.EntityManager;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
/** Управляет урожаем, проверяет даты и синхронизирует изменения блокировками родительских посевов. */
@Service @Validated @Transactional(readOnly = true)
public class HarvestService {
    public static final Set<String> SORT_FIELDS = Set.of("id", "planting.landPlot.name", "planting.crop.name", "planting.plantingDate", "harvestDate", "weight");
    private final HarvestRepository repository;
    private final PlantingService plantings;
    private final EntityManager em;
    public HarvestService(HarvestRepository repository, PlantingService plantings, EntityManager em) { this.repository = repository; this.plantings = plantings; this.em = em; }
    /** Объединяет заданные фильтры и применяет только разрешённую сортировку. */
    public List<Harvest> search(@Valid ProductionFilter filter) { return repository.findAll(ProductionSearch.specification(filter, true), ProductionSearch.sort(filter, SORT_FIELDS)); }
    /** Возвращает запись по id или сообщает об её отсутствии. */
    public Harvest get(Long id) { return repository.findById(id).orElseThrow(RecordNotFoundException::new); }
    private void apply(Harvest value, HarvestForm form, Planting planting) {
        if (form.getHarvestDate().isBefore(planting.getPlantingDate()))
            throw new BusinessRuleException("harvestDate", "Дата сбора не может предшествовать дате посева");
        value.setPlanting(planting); value.setHarvestDate(form.getHarvestDate()); value.setWeight(form.getWeight());
    }
    /** Создаёт запись после проверки формы; изменение разрешено только ADMIN. */
    @PreAuthorize("hasRole('ADMIN')") @Transactional
    public void create(@Valid HarvestForm form) {
        var planting = plantings.lock(form.getPlantingId());
        var value = new Harvest(); apply(value, form, planting); repository.saveAndFlush(value);
    }
    private Harvest lockParents(Long id, Long newParent) {
        var current = get(id); Long oldParent = current.getPlanting().getId();
        // Stable lock order avoids deadlocks when records move between two plantings.
        var ids = new TreeSet<Long>(); ids.add(oldParent); if (newParent != null) ids.add(newParent);
        ids.forEach(plantings::lock);
        em.refresh(current);
        if (!current.getPlanting().getId().equals(oldParent))
            throw new BusinessRuleException("Запись изменена другим запросом. Откройте её заново и повторите действие.");
        return current;
    }
    /** Изменяет существующую запись с проверкой бизнес-ограничений; отсутствие записи считается ошибкой. */
    @PreAuthorize("hasRole('ADMIN')") @Transactional
    public void update(Long id, @Valid HarvestForm form) {
        var value = lockParents(id, form.getPlantingId());
        apply(value, form, plantings.lock(form.getPlantingId())); repository.flush();
    }
    /** Удаляет запись только ADMIN; наличие зависимостей отклоняется без каскадного удаления. */
    @PreAuthorize("hasRole('ADMIN')") @Transactional
    public void delete(Long id) { repository.delete(lockParents(id, null)); repository.flush(); }
}
