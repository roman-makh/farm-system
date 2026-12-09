package com.farm;

import com.farm.model.*;
import com.farm.repository.*;
import com.farm.service.*;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import static org.assertj.core.api.Assertions.*;
import static org.hamcrest.Matchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest @AutoConfigureMockMvc @Transactional
class ProductionIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired LandPlotRepository plots;
    @Autowired CropRepository crops;
    @Autowired PlantingRepository plantings;
    @Autowired HarvestRepository harvests;
    @Autowired PlantingService plantingService;
    @Autowired HarvestService harvestService;
    @Autowired EntityManager em;

    private Planting fixture(String name, String date) {
        var plot = new LandPlot(); plot.setName(name); plot.setArea(new BigDecimal("10.00")); plot.setLocation("Место"); plot.setStatus("свободен"); plots.saveAndFlush(plot);
        var crop = new Crop(); crop.setName("ТЕСТОВАЯ КУЛЬТУРА"); crop.setType("Тестовый тип"); crops.saveAndFlush(crop);
        var planting = new Planting(); planting.setLandPlot(plot); planting.setCrop(crop); planting.setPlantingDate(LocalDate.parse(date));
        return plantings.saveAndFlush(planting);
    }
    private Harvest harvest(Planting planting, String date, String weight) {
        var value = new Harvest(); value.setPlanting(planting); value.setHarvestDate(LocalDate.parse(date)); value.setWeight(new BigDecimal(weight));
        return harvests.saveAndFlush(value);
    }

    @Test @WithMockUser(roles = "ADMIN")
    void plantingCrud() throws Exception {
        var fixture = fixture("Поле CRUD посева", "2026-04-01");
        Long plot = fixture.getLandPlot().getId(), crop = fixture.getCrop().getId();
        mvc.perform(get("/plantings/new")).andExpect(status().isOk()).andExpect(content().string(containsString("Поле CRUD посева")));
        mvc.perform(post("/plantings").with(csrf()).param("landPlotId", plot.toString()).param("cropId", crop.toString()).param("plantingDate", "2026-05-01"))
                .andExpect(redirectedUrl("/plantings"));
        em.flush(); em.clear();
        var created = plantings.findAll().stream().filter(x -> x.getPlantingDate().equals(LocalDate.parse("2026-05-01")) && x.getLandPlot().getId().equals(plot)).findFirst().orElseThrow();
        mvc.perform(get("/plantings/" + created.getId() + "/edit")).andExpect(status().isOk());
        mvc.perform(post("/plantings/" + created.getId()).with(csrf()).param("landPlotId", plot.toString()).param("cropId", crop.toString()).param("plantingDate", "2026-05-02"))
                .andExpect(redirectedUrl("/plantings"));
        em.flush(); em.clear();
        assertThat(plantings.findById(created.getId()).orElseThrow().getPlantingDate()).isEqualTo(LocalDate.parse("2026-05-02"));
        mvc.perform(post("/plantings/" + created.getId() + "/delete").with(csrf())).andExpect(redirectedUrl("/plantings"));
        assertThat(plantings.existsById(created.getId())).isFalse();
    }

    @Test @WithMockUser(roles = "ADMIN")
    void harvestCrudAndReassignment() throws Exception {
        var first = fixture("Поле CRUD урожая", "2026-04-01");
        var second = fixture("Другое поле", "2026-06-01");
        mvc.perform(get("/harvests/new")).andExpect(status().isOk()).andExpect(content().string(containsString("Поле CRUD урожая")));
        mvc.perform(post("/harvests").with(csrf()).param("plantingId", first.getId().toString()).param("harvestDate", "2026-04-01").param("weight", "0.01"))
                .andExpect(redirectedUrl("/harvests"));
        em.flush(); em.clear();
        var created = harvests.findAll().stream().filter(x -> x.getPlanting().getId().equals(first.getId())).findFirst().orElseThrow();
        mvc.perform(get("/harvests/" + created.getId() + "/edit")).andExpect(status().isOk());
        mvc.perform(post("/harvests/" + created.getId()).with(csrf()).param("plantingId", second.getId().toString()).param("harvestDate", "2026-05-31").param("weight", "5"))
                .andExpect(model().attributeHasFieldErrors("record", "harvestDate"));
        mvc.perform(post("/harvests/" + created.getId()).with(csrf()).param("plantingId", second.getId().toString()).param("harvestDate", "2026-06-01").param("weight", "9999999999.99"))
                .andExpect(redirectedUrl("/harvests"));
        em.flush(); em.clear();
        var updated = harvests.findById(created.getId()).orElseThrow();
        assertThat(updated.getPlanting().getId()).isEqualTo(second.getId());
        assertThat(updated.getWeight()).isEqualByComparingTo("9999999999.99");
        mvc.perform(post("/harvests/" + created.getId() + "/delete").with(csrf())).andExpect(redirectedUrl("/harvests"));
        assertThat(harvests.existsById(created.getId())).isFalse();
    }

    @Test @WithMockUser(roles = "ADMIN")
    void relationshipsAndDateRules() throws Exception {
        var p = fixture("Связанный участок", "2026-04-01"); var h = harvest(p, "2026-08-01", "100");
        Long plot = p.getLandPlot().getId(), crop = p.getCrop().getId();
        em.clear();
        assertThat(plots.findById(plot).orElseThrow().getPlantings()).extracting(Planting::getId).contains(p.getId());
        assertThat(crops.findById(crop).orElseThrow().getPlantings()).extracting(Planting::getId).contains(p.getId());
        assertThat(plantings.findById(p.getId()).orElseThrow().getHarvests()).extracting(Harvest::getId).contains(h.getId());
        mvc.perform(post("/plantings/" + p.getId()).with(csrf()).param("landPlotId", plot.toString()).param("cropId", crop.toString()).param("plantingDate", "2026-08-02"))
                .andExpect(model().attributeHasFieldErrors("record", "plantingDate"));
        assertThat(plantings.findById(p.getId()).orElseThrow().getPlantingDate()).isEqualTo(LocalDate.parse("2026-04-01"));
        mvc.perform(post("/land-plots/" + plot + "/delete").with(csrf())).andExpect(status().isConflict()).andExpect(content().string(containsString("связан посев")));
        mvc.perform(post("/crops/" + crop + "/delete").with(csrf())).andExpect(status().isConflict());
        mvc.perform(post("/plantings/" + p.getId() + "/delete").with(csrf())).andExpect(status().isConflict()).andExpect(content().string(containsString("связан урожай")));
        assertThat(harvests.existsById(h.getId())).isTrue(); assertThat(plantings.existsById(p.getId())).isTrue();
        mvc.perform(post("/plantings/" + p.getId()).with(csrf()).param("landPlotId", plot.toString()).param("cropId", crop.toString()).param("plantingDate", "2026-08-01"))
                .andExpect(redirectedUrl("/plantings"));
        mvc.perform(post("/harvests/" + h.getId() + "/delete").with(csrf())).andExpect(redirectedUrl("/harvests"));
        mvc.perform(post("/plantings/" + p.getId() + "/delete").with(csrf())).andExpect(redirectedUrl("/plantings"));
        mvc.perform(post("/land-plots/" + plot + "/delete").with(csrf())).andExpect(redirectedUrl("/land-plots"));
        mvc.perform(post("/crops/" + crop + "/delete").with(csrf())).andExpect(redirectedUrl("/crops"));
    }

    @Test @WithMockUser(roles = "ADMIN")
    void validationAndMissingReferences() throws Exception {
        var p = fixture("Поле валидации", "2026-04-01"); long pc=plantings.count(), hc=harvests.count();
        mvc.perform(post("/plantings").with(csrf())).andExpect(model().attributeHasFieldErrors("record", "landPlotId", "cropId", "plantingDate"));
        mvc.perform(post("/plantings").with(csrf()).param("landPlotId", "9223372036854775807").param("cropId", p.getCrop().getId().toString()).param("plantingDate", "2026-04-01"))
                .andExpect(model().attributeHasFieldErrors("record", "landPlotId"));
        mvc.perform(post("/plantings").with(csrf()).param("landPlotId", p.getLandPlot().getId().toString()).param("cropId", "9223372036854775807").param("plantingDate", "2026-04-01"))
                .andExpect(model().attributeHasFieldErrors("record", "cropId"));
        mvc.perform(post("/harvests").with(csrf()).param("plantingId", "9223372036854775807").param("harvestDate", "2026-08-01").param("weight", "1"))
                .andExpect(model().attributeHasFieldErrors("record", "plantingId"));
        mvc.perform(post("/harvests").with(csrf()).param("plantingId", p.getId().toString()).param("harvestDate", "2026-03-31").param("weight", "1"))
                .andExpect(model().attributeHasFieldErrors("record", "harvestDate"));
        for (String weight : new String[]{"0", "-1", "0.001", "10000000000", "bad", ""}) {
            mvc.perform(post("/harvests").with(csrf()).param("plantingId", p.getId().toString()).param("harvestDate", "2026-08-01").param("weight", weight))
                    .andExpect(model().attributeHasFieldErrors("record", "weight"));
        }
        mvc.perform(post("/harvests").with(csrf())).andExpect(model().attributeHasFieldErrors("record", "plantingId", "harvestDate", "weight"));
        mvc.perform(post("/plantings").with(csrf()).param("plantingDate", "2026-02-30")).andExpect(model().attributeHasFieldErrors("record", "plantingDate"));
        for (String route : new String[]{"/plantings", "/harvests"}) {
            mvc.perform(get(route).param("fromDate", "2026-08-01").param("toDate", "2026-04-01")).andExpect(model().attributeHasFieldErrors("filter", "rangeValid"));
            mvc.perform(get(route).param("fromDate", "bad")).andExpect(model().attributeHasFieldErrors("filter", "fromDate"));
            mvc.perform(get(route).param("cropId", "bad")).andExpect(model().attributeHasFieldErrors("filter", "cropId"));
            mvc.perform(get(route).param("sort", "DROP TABLE users")).andExpect(model().attributeHasFieldErrors("filter", "sort"));
            mvc.perform(get(route + "/9223372036854775807/edit")).andExpect(status().isNotFound());
            mvc.perform(post(route + "/9223372036854775807/delete").with(csrf())).andExpect(status().isNotFound());
        }
        assertThat(plantings.count()).isEqualTo(pc); assertThat(harvests.count()).isEqualTo(hc);
    }

    @Test @WithMockUser(roles = "ADMIN")
    void searchFiltersAndAllSortFields() throws Exception {
        var a = fixture("ПОИСК УЧАСТКА", "2026-04-01"); var b = fixture("Другой участок", "2026-05-01");
        harvest(a, "2026-08-01", "20.00"); harvest(a, "2026-08-02", "10.00"); harvest(b, "2026-08-01", "5.00");
        var filter = new ProductionFilter(); filter.setName("поиск участка"); filter.setLandPlotId(a.getLandPlot().getId()); filter.setCropId(a.getCrop().getId());
        filter.setFromDate(LocalDate.parse("2026-04-01")); filter.setToDate(LocalDate.parse("2026-04-01"));
        assertThat(plantingService.search(filter)).extracting(Planting::getId).containsExactly(a.getId());
        filter.setName("тестовая культура"); filter.setLandPlotId(null); filter.setFromDate(null); filter.setToDate(null); filter.setSort("weight"); filter.setDirection("desc");
        assertThat(harvestService.search(filter)).extracting(Harvest::getWeight).containsExactly(new BigDecimal("20.00"),new BigDecimal("10.00"));
        filter.setName("%' OR 1=1 --"); assertThat(harvestService.search(filter)).isEmpty();
        em.clear();
        mvc.perform(get("/plantings").param("name", "поиск участка").param("landPlotId", a.getLandPlot().getId().toString()).param("cropId", a.getCrop().getId().toString()).param("fromDate", "2026-04-01").param("toDate", "2026-04-01"))
                .andExpect(model().attribute("records", hasSize(1))).andExpect(content().string(containsString("ПОИСК УЧАСТКА")));
        mvc.perform(get("/harvests").param("name", "тестовая культура").param("cropId", a.getCrop().getId().toString()).param("fromDate", "2026-08-02").param("toDate", "2026-08-02"))
                .andExpect(model().attribute("records", hasSize(1))).andExpect(content().string(containsString("10.00")));
        for (String field : PlantingService.SORT_FIELDS) mvc.perform(get("/plantings").param("sort", field).param("direction", "desc")).andExpect(status().isOk());
        for (String field : HarvestService.SORT_FIELDS) mvc.perform(get("/harvests").param("sort", field).param("direction", "desc")).andExpect(status().isOk());
    }

    @Test @WithMockUser(roles = "USER")
    void userCannotMutate() throws Exception {
        assertThatThrownBy(() -> plantingService.delete(-1L)).isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(() -> harvestService.delete(-1L)).isInstanceOf(AccessDeniedException.class);
        for (String route : new String[]{"/plantings", "/harvests"}) {
            mvc.perform(get(route)).andExpect(status().isOk()).andExpect(content().string(not(containsString("Добавить запись"))));
            mvc.perform(get(route + "/new")).andExpect(status().isForbidden());
            mvc.perform(get(route + "/-1/edit")).andExpect(status().isForbidden());
            for (String suffix : new String[]{"", "/-1", "/-1/delete"}) mvc.perform(post(route + suffix).with(csrf())).andExpect(status().isForbidden());
        }
    }
    @Test void anonymousAndCsrf() throws Exception {
        for (String route : new String[]{"/plantings", "/harvests"}) {
            mvc.perform(get(route)).andExpect(status().is3xxRedirection());
            for (String suffix : new String[]{"", "/-1", "/-1/delete"}) mvc.perform(post(route + suffix).with(user("admin").roles("ADMIN"))).andExpect(status().isForbidden());
        }
    }
}
