package com.farm.service;
import com.farm.model.*;
import com.farm.repository.*;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
/** Управляет посевами и проверяет дату относительно урожая под блокировкой строки посева. */
@Service @Validated @Transactional(readOnly = true)
public class PlantingService {
    public static final Set<String> SORT_FIELDS = Set.of("id", "landPlot.name", "crop.name", "plantingDate");
    private final PlantingRepository repository;
    private final LandPlotRepository plots;
    private final CropRepository crops;
    private final HarvestRepository harvests;
    private final EntityManager em;
    public PlantingService(PlantingRepository repository, LandPlotRepository plots, CropRepository crops, HarvestRepository harvests, EntityManager em) {
        this.repository = repository; this.plots = plots; this.crops = crops; this.harvests = harvests; this.em = em;
    }
    /** Объединяет заданные фильтры и применяет только разрешённую сортировку. */
    public List<Planting> search(@Valid ProductionFilter filter) { return repository.findAll(ProductionSearch.specification(filter, false), ProductionSearch.sort(filter, SORT_FIELDS)); }
    /** Возвращает варианты выбора связанной сущности в стабильном порядке для HTML-форм. */
    public List<Planting> choices() { return repository.findAll(Sort.by("plantingDate", "id")); }
    /** Возвращает запись по id или сообщает об её отсутствии. */
    public Planting get(Long id) { return repository.findById(id).orElseThrow(RecordNotFoundException::new); }
    /** Блокирует посев до завершения транзакции и перечитывает дату для согласования с урожаем. */
    @PreAuthorize("hasRole('ADMIN')") @Transactional
    public Planting lock(Long id) {
        var planting = repository.lockById(id).orElseThrow(() -> new BusinessRuleException("plantingId", "Выбранный посев не существует"));
        // Refresh also handles an entity already loaded before a concurrent transaction committed.
        em.refresh(planting, LockModeType.PESSIMISTIC_WRITE);
        return planting;
    }
    private void apply(Planting current, PlantingForm form) {
        current.setLandPlot(plots.findById(form.getLandPlotId()).orElseThrow(() -> new BusinessRuleException("landPlotId", "Выбранный участок не существует")));
        current.setCrop(crops.findById(form.getCropId()).orElseThrow(() -> new BusinessRuleException("cropId", "Выбранная культура не существует")));
        current.setPlantingDate(form.getPlantingDate());
    }
    /** Создаёт запись после проверки формы; изменение разрешено только ADMIN. */
    @PreAuthorize("hasRole('ADMIN')") @Transactional
    public void create(@Valid PlantingForm form) { var value = new Planting(); apply(value, form); repository.saveAndFlush(value); }
    /** Изменяет существующую запись с проверкой бизнес-ограничений; отсутствие записи считается ошибкой. */
    @PreAuthorize("hasRole('ADMIN')") @Transactional
    public void update(Long id, @Valid PlantingForm form) {
        get(id);
        var current = lock(id);
        if (harvests.existsByPlantingIdAndHarvestDateBefore(id, form.getPlantingDate()))
            throw new BusinessRuleException("plantingDate", "Дата посева не может быть позже даты уже собранного урожая");
        apply(current, form); repository.flush();
    }
    /** Удаляет запись только ADMIN; наличие зависимостей отклоняется без каскадного удаления. */
    @PreAuthorize("hasRole('ADMIN')") @Transactional
    public void delete(Long id) {
        get(id); var current = lock(id);
        if (harvests.existsByPlantingId(id)) throw new BusinessRuleException("Нельзя удалить посев: с ним связан урожай");
        repository.delete(current); repository.flush();
    }
}
