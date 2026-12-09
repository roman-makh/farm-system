package com.farm;

import com.farm.model.*;
import com.farm.repository.*;
import com.farm.service.*;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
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
class CatalogIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired LandPlotRepository plots;
    @Autowired CropRepository crops;
    @Autowired UserRepository users;
    @Autowired LandPlotService plotService;
    @Autowired CropService cropService;
    @Autowired EntityManager em;
    @Autowired DataSource dataSource;

    @Test @WithMockUser(roles = "ADMIN")
    void plotCrudPersistsAndRenders() throws Exception {
        mvc.perform(get("/land-plots/new")).andExpect(status().isOk());
        mvc.perform(post("/land-plots").with(csrf()).param("name", "Тестовое поле").param("area", "12.50")
                .param("location", "У деревни").param("status", "свободен").param("id", "-1"))
                .andExpect(redirectedUrl("/land-plots"));
        em.flush(); em.clear();
        var plot = plots.findAll().stream().filter(p -> p.getName().equals("Тестовое поле")).findFirst().orElseThrow();
        assertThat(plot.getId()).isPositive();
        assertThat(plot.getArea()).isEqualByComparingTo("12.50");
        mvc.perform(get("/land-plots/" + plot.getId() + "/edit")).andExpect(status().isOk());
        mvc.perform(post("/land-plots/" + plot.getId()).with(csrf()).param("name", "Изменённое поле").param("area", "99999999.99")
                .param("location", "Новое место").param("status", "используется"))
                .andExpect(redirectedUrl("/land-plots"));
        em.flush(); em.clear();
        assertThat(plots.findById(plot.getId()).orElseThrow().getArea()).isEqualByComparingTo("99999999.99");
        mvc.perform(get("/land-plots").param("name", "Изменённое")).andExpect(content().string(containsString("Изменённое поле")));
        mvc.perform(post("/land-plots/" + plot.getId() + "/delete").with(csrf())).andExpect(redirectedUrl("/land-plots"));
        em.flush(); em.clear();
        assertThat(plots.existsById(plot.getId())).isFalse();
    }

    @Test @WithMockUser(roles = "ADMIN")
    void cropCrudEscapesHtml() throws Exception {
        mvc.perform(get("/crops/new")).andExpect(status().isOk());
        mvc.perform(post("/crops").with(csrf()).param("name", "<script>alert(1)</script>").param("type", "Овощные"))
                .andExpect(redirectedUrl("/crops"));
        em.flush(); em.clear();
        var crop = crops.findAll().stream().filter(c -> c.getName().startsWith("<script>")).findFirst().orElseThrow();
        mvc.perform(get("/crops")).andExpect(content().string(containsString("&lt;script&gt;")))
                .andExpect(content().string(not(containsString("<script>alert(1)</script>"))));
        mvc.perform(get("/crops/" + crop.getId() + "/edit")).andExpect(status().isOk());
        mvc.perform(post("/crops/" + crop.getId()).with(csrf()).param("name", "Рожь").param("type", "Зерновые"))
                .andExpect(redirectedUrl("/crops"));
        em.flush(); em.clear();
        assertThat(crops.findById(crop.getId()).orElseThrow().getName()).isEqualTo("Рожь");
        mvc.perform(post("/crops/" + crop.getId() + "/delete").with(csrf())).andExpect(redirectedUrl("/crops"));
        em.flush(); em.clear();
        assertThat(crops.existsById(crop.getId())).isFalse();
    }

    @Test @WithMockUser(roles = "ADMIN")
    void combinedFiltersAndSorting() throws Exception {
        for (String area : new String[]{"10.00", "20.00", "30.00"}) {
            var plot = new LandPlot(); plot.setName("ТЕСТ " + area); plot.setArea(new BigDecimal(area));
            plot.setLocation("Место"); plot.setStatus(area.equals("30.00") ? "используется" : "свободен"); plotService.create(plot);
        }
        var filter = new LandPlotFilter(); filter.setName("тест"); filter.setStatus("свободен");
        filter.setMinArea(new BigDecimal("10")); filter.setMaxArea(new BigDecimal("20")); filter.setSort("area"); filter.setDirection("desc");
        assertThat(plotService.search(filter)).extracting(LandPlot::getArea).containsExactly(new BigDecimal("20.00"), new BigDecimal("10.00"));
        for (String name : new String[]{"Тест А", "Тест Б"}) {
            var crop = new Crop(); crop.setName(name); crop.setType("Тестовый тип"); cropService.create(crop);
        }
        var cf = new CropFilter(); cf.setName("тест"); cf.setType("Тестовый тип"); cf.setDirection("desc");
        assertThat(cropService.search(cf)).extracting(Crop::getName).containsExactly("Тест Б", "Тест А");
        cf.setName("%' OR 1=1 --"); assertThat(cropService.search(cf)).isEmpty();
        mvc.perform(get("/land-plots").param("name", "тест").param("status", "свободен").param("minArea", "10").param("maxArea", "20").param("sort", "area").param("direction", "desc"))
                .andExpect(status().isOk()).andExpect(model().attribute("records", hasSize(2)));
        mvc.perform(get("/crops").param("name", "тест").param("type", "Тестовый тип").param("direction", "desc"))
                .andExpect(status().isOk()).andExpect(model().attribute("records", hasSize(2)));

        mvc.perform(get("/land-plots").param("name", "%")).andExpect(model().attribute("records", hasSize(0)));
    }

    @Test @WithMockUser(roles = "ADMIN")
    void invalidFormsAndFilters() throws Exception {
        long before = plots.count();
        for (String area : new String[]{"0", "-1", "0.001", "100000000", "abc", ""}) {
            mvc.perform(post("/land-plots").with(csrf()).param("name", "Поле").param("area", area).param("location", "Место").param("status", "свободен"))
                    .andExpect(status().isOk()).andExpect(model().attributeHasFieldErrors("record", "area"));
        }
        mvc.perform(post("/land-plots").with(csrf()).param("name", " ").param("area", "1").param("location", "x".repeat(256)).param("status", "плохой"))
                .andExpect(model().attributeHasFieldErrors("record", "name", "location", "status"));
        mvc.perform(post("/crops").with(csrf()).param("name", "x".repeat(101)).param("type", " "))
                .andExpect(model().attributeHasFieldErrors("record", "name", "type"));
        mvc.perform(post("/crops").with(csrf()).param("name", " ").param("type", "x".repeat(51)))
                .andExpect(model().attributeHasFieldErrors("record", "name", "type"));
        mvc.perform(get("/land-plots").param("minArea", "20").param("maxArea", "10"))
                .andExpect(model().attributeHasFieldErrors("filter", "rangeValid"));
        mvc.perform(get("/land-plots").param("minArea", "abc")).andExpect(model().attributeHasFieldErrors("filter", "minArea"));
        mvc.perform(get("/land-plots").param("status", "other")).andExpect(model().attributeHasFieldErrors("filter", "status"));
        for (String route : new String[]{"/land-plots", "/crops"}) {
            mvc.perform(get(route).param("sort", "name; DROP TABLE users")).andExpect(model().attributeHasFieldErrors("filter", "sort"));
            mvc.perform(get(route).param("direction", "wrong")).andExpect(model().attributeHasFieldErrors("filter", "direction"));
            mvc.perform(get(route + "/9223372036854775807/edit")).andExpect(status().isNotFound());
            mvc.perform(post(route + "/9223372036854775807/delete").with(csrf())).andExpect(status().isNotFound());
            mvc.perform(get(route + "/invalid/edit")).andExpect(status().isBadRequest());
        }
        assertThat(plots.count()).isEqualTo(before);
    }

    @Test @WithMockUser(roles = "USER")
    void userCanReadButCannotMutate() throws Exception {
        long pc = plots.count(), cc = crops.count();
        assertThatThrownBy(() -> plotService.create(new LandPlot())).isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(() -> cropService.delete(-1L)).isInstanceOf(AccessDeniedException.class);

        for (String route : new String[]{"/land-plots", "/crops"}) {
            mvc.perform(get(route)).andExpect(status().isOk()).andExpect(content().string(not(containsString("Добавить запись"))))
                    .andExpect(content().string(not(containsString("Редактировать"))));
            mvc.perform(get(route + "/new")).andExpect(status().isForbidden());
            mvc.perform(get(route + "/-1/edit")).andExpect(status().isForbidden());
            for (String suffix : new String[]{"", "/-1", "/-1/delete"}) {
                mvc.perform(post(route + suffix).with(csrf())).andExpect(status().isForbidden());
            }
        }
        assertThat(plots.count()).isEqualTo(pc); assertThat(crops.count()).isEqualTo(cc);
    }

    @Test void anonymousAndCsrf() throws Exception {
        for (String route : new String[]{"/land-plots", "/crops"}) {
            mvc.perform(get(route)).andExpect(status().is3xxRedirection());
            mvc.perform(post(route).with(user("admin").roles("ADMIN"))).andExpect(status().isForbidden());
            mvc.perform(post(route + "/-1").with(user("admin").roles("ADMIN"))).andExpect(status().isForbidden());
            mvc.perform(post(route + "/-1/delete").with(user("admin").roles("ADMIN"))).andExpect(status().isForbidden());
        }
    }

    @Test @WithMockUser(roles = "ADMIN")
    void seedRerunPreservesChangesAndUsers() {
        long pc = plots.count(), cc = crops.count(), uc = users.count();
        var plot = plots.findById(-1L).orElseThrow(); plot.setName("Отредактированный демо-участок");
        em.flush(); em.clear();
        var sql = new ResourceDatabasePopulator(new ClassPathResource("schema.sql"));
        sql.setSeparator("@@");
        sql.execute(dataSource); sql.execute(dataSource);
        assertThat(plots.count()).isEqualTo(pc); assertThat(crops.count()).isEqualTo(cc); assertThat(users.count()).isEqualTo(uc);
        assertThat(plots.findById(-1L).orElseThrow().getName()).isEqualTo("Отредактированный демо-участок");
    }
}
