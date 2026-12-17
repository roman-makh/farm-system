package com.farm.service;
import com.farm.repository.*;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
/**
 * Вычисляет показатели и данные SVG-диаграмм из согласованного снимка PostgreSQL.
 */
@Service
public class StatisticsService {
    /**
     * Данные участка и ширина горизонтальной полосы диаграммы.
     * @param name название
     * @param area площадь участка в гектарах
     * @param width ширина полосы в процентах
     */
    public record AreaBar(String name, BigDecimal area, double width) {}
    /**
     * Масса урожая культуры и высота столбца диаграммы.
     * @param name название
     * @param weight масса урожая в килограммах
     * @param height высота столбца в координатах SVG
     */
    public record HarvestBar(String name, BigDecimal weight, double height) {}
    /**
     * Количество участков и геометрия сегмента кольцевой диаграммы.
     * @param name название
     * @param count количество участков
     * @param percentage доля статуса в процентах
     * @param offset смещение сегмента кольца
     */
    public record StatusSlice(String name, long count, double percentage, double offset) {}
    /**
     * Четыре итоговых показателя и данные трёх диаграмм статистики.
     * @param userCount количество пользователей
     * @param landPlotCount количество участков
     * @param totalArea общая площадь в гектарах
     * @param totalWeight общая масса урожая в килограммах
     * @param plotAreas площади участков и размеры полос
     * @param cropHarvests масса урожая по культурам и размеры столбцов
     * @param plotStatuses распределение участков по статусам
     */
    public record Statistics(long userCount, long landPlotCount, BigDecimal totalArea, BigDecimal totalWeight,
            List<AreaBar> plotAreas, List<HarvestBar> cropHarvests, List<StatusSlice> plotStatuses) {}
    /**
     * Доступ к учётным записям.
     */
    private final UserRepository users;
    /**
     * Доступ к земельным участкам.
     */
    private final LandPlotRepository plots;
    /**
     * Доступ к урожаю.
     */
    private final HarvestRepository harvests;
    /**
     * Создаёт объект и инициализирует его зависимости или исходные данные.
     * @param users доступ к учётным записям
     * @param plots доступ к земельным участкам
     * @param harvests доступ к урожаю
     */
    public StatisticsService(UserRepository users, LandPlotRepository plots, HarvestRepository harvests) {
        this.users = users; this.plots = plots; this.harvests = harvests;
    }
    /**
     * Возвращает агрегаты и масштабированные значения диаграмм в одной транзакции REPEATABLE_READ.
     * @return показатели хозяйства и данные SVG-диаграмм
     */
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public Statistics getStatistics() {
        var areas = plots.findAreasForStatistics();
        var weights = harvests.sumWeightByCrop();
        double maxArea = areas.stream().map(LandPlotRepository.AreaRow::getArea).mapToDouble(BigDecimal::doubleValue).max().orElse(1);
        double maxWeight = weights.stream().map(HarvestRepository.CropWeight::getWeight).mapToDouble(BigDecimal::doubleValue).max().orElse(1);
        var areaBars = areas.stream().map(row -> new AreaBar(row.getName(), row.getArea(), row.getArea().doubleValue() / maxArea * 100)).toList();
        var harvestBars = weights.stream().map(row -> new HarvestBar(row.getName(), row.getWeight(), row.getWeight().doubleValue() / maxWeight * 180)).toList();
        long free = areas.stream().filter(row -> "свободен".equals(row.getStatus())).count();
        long used = areas.size() - free;
        double freePercent = areas.isEmpty() ? 0 : free * 100.0 / areas.size();
        double usedPercent = areas.isEmpty() ? 0 : 100 - freePercent;
        var statuses = List.of(new StatusSlice("Свободен", free, freePercent, 0),
                new StatusSlice("Используется", used, usedPercent, -freePercent));
        return new Statistics(users.count(), plots.count(), plots.sumArea(), harvests.sumWeight(), areaBars, harvestBars, statuses);
    }
}
