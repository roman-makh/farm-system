package com.farm.service;
import com.farm.repository.*;
import java.math.BigDecimal;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
/** Вычисляет четыре показателя из согласованного снимка PostgreSQL; пустые суммы равны нулю. */
@Service
public class StatisticsService {
    public record Statistics(long userCount, long landPlotCount, BigDecimal totalArea, BigDecimal totalWeight) {}
    private final UserRepository users;
    private final LandPlotRepository plots;
    private final HarvestRepository harvests;
    public StatisticsService(UserRepository users, LandPlotRepository plots, HarvestRepository harvests) {
        this.users = users; this.plots = plots; this.harvests = harvests;
    }
    /** Возвращает COUNT и SUM в одной транзакции REPEATABLE_READ; пустые суммы заменяет нулями. */
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public Statistics getStatistics() {
        return new Statistics(users.count(), plots.count(), plots.sumArea(), harvests.sumWeight());
    }
}
