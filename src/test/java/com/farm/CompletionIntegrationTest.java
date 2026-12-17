package com.farm;

import com.farm.model.*;
import com.farm.repository.*;
import com.farm.service.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import static org.assertj.core.api.Assertions.*;
import static org.hamcrest.Matchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest @AutoConfigureMockMvc @Transactional
class CompletionIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired StatisticsService statistics;
    @Autowired UserManagementService management;
    @Autowired UserService registration;
    @Autowired UserRepository users;
    @Autowired LandPlotRepository plots;
    @Autowired CropRepository crops;
    @Autowired PlantingRepository plantings;
    @Autowired HarvestRepository harvests;
    @Autowired PasswordEncoder encoder;
    @Autowired JdbcTemplate jdbc;

    private void clearDomain() {
        jdbc.update("delete from harvests"); jdbc.update("delete from plantings");
        jdbc.update("delete from land_plots"); jdbc.update("delete from crops");
    }
    private User account(String email, Role role) {
        return users.saveAndFlush(new User("ФИО " + email, email, encoder.encode("LoginPassword123"), role));
    }
    private MockHttpSession login(String email) throws Exception {
        return (MockHttpSession) mvc.perform(post("/login").with(csrf()).param("email", email).param("password", "LoginPassword123"))
                .andExpect(authenticated().withUsername(email)).andReturn().getRequest().getSession(false);
    }

    @Test @WithMockUser(roles = "USER")
    void statisticsUsesActualRowsAndDecimalSums() throws Exception {
        clearDomain(); long originalUsers = users.count(); account("statistics@example.test", Role.USER);
        var a = new LandPlot(); a.setName("Статистика А"); a.setArea(new BigDecimal("10.25")); a.setLocation("Место"); a.setStatus("свободен"); plots.saveAndFlush(a);
        var b = new LandPlot(); b.setName("Статистика Б"); b.setArea(new BigDecimal("20.50")); b.setLocation("Место"); b.setStatus("используется"); plots.saveAndFlush(b);
        var crop = new Crop(); crop.setName("Культура"); crop.setType("Тип"); crops.saveAndFlush(crop);
        var planting = new Planting(); planting.setLandPlot(a); planting.setCrop(crop); planting.setPlantingDate(LocalDate.parse("2026-04-01")); plantings.saveAndFlush(planting);
        for (String weight : new String[]{"100.10", "200.25"}) {
            var h = new Harvest(); h.setPlanting(planting); h.setHarvestDate(LocalDate.parse("2026-08-01")); h.setWeight(new BigDecimal(weight)); harvests.saveAndFlush(h);
        }
        var result = statistics.getStatistics();
        assertThat(result.userCount()).isEqualTo(originalUsers + 1); assertThat(result.landPlotCount()).isEqualTo(2);
        assertThat(result.totalArea()).isEqualByComparingTo("30.75"); assertThat(result.totalWeight()).isEqualByComparingTo("300.35");
        assertThat(result.plotAreas()).extracting(StatisticsService.AreaBar::name).containsExactly("Статистика Б", "Статистика А");
        assertThat(result.plotAreas()).extracting(StatisticsService.AreaBar::width).containsExactly(100.0, 50.0);
        assertThat(result.cropHarvests()).hasSize(1);
        assertThat(result.cropHarvests().getFirst().weight()).isEqualByComparingTo("300.35");
        assertThat(result.cropHarvests().getFirst().height()).isEqualTo(180.0);
        assertThat(result.plotStatuses()).extracting(StatisticsService.StatusSlice::percentage).containsExactly(50.0, 50.0);
        mvc.perform(get("/statistics")).andExpect(status().isOk()).andExpect(content().string(containsString("Площадь участков"))).andExpect(content().string(containsString("Урожай по культурам"))).andExpect(content().string(containsString("Участки по статусам"))).andExpect(content().string(containsString("30,75"))).andExpect(content().string(containsString("300,35")));
    }

    @Test @WithMockUser(roles = "ADMIN")
    void statisticsHandlesCompletelyEmptyTables() throws Exception {
        clearDomain(); jdbc.update("delete from users");
        var result = statistics.getStatistics();
        assertThat(result.userCount()).isZero(); assertThat(result.landPlotCount()).isZero();
        assertThat(result.totalArea()).isEqualByComparingTo(BigDecimal.ZERO); assertThat(result.totalWeight()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(result.plotAreas()).isEmpty(); assertThat(result.cropHarvests()).isEmpty();
        assertThat(result.plotStatuses()).extracting(StatisticsService.StatusSlice::percentage).containsOnly(0.0);
        mvc.perform(get("/statistics")).andExpect(status().isOk()).andExpect(content().string(containsString("0,00")))
                .andExpect(content().string(containsString("Нет данных об участках.")))
                .andExpect(content().string(containsString("Нет данных об урожае.")))
                .andExpect(content().string(not(containsString("NaN"))));
    }

    @Test @WithMockUser(roles = "USER")
    void statisticsGroupsByCropIdentityAndHandlesSingleStatus() throws Exception {
        clearDomain();
        var plot = new LandPlot(); plot.setName("Поле"); plot.setArea(new BigDecimal("0.01")); plot.setLocation("Место"); plot.setStatus("используется"); plots.saveAndFlush(plot);
        for (String weight : new String[]{"10.00", "20.00"}) {
            var crop = new Crop(); crop.setName("Культура <script>"); crop.setType("Тип"); crops.saveAndFlush(crop);
            var planting = new Planting(); planting.setLandPlot(plot); planting.setCrop(crop); planting.setPlantingDate(LocalDate.parse("2026-04-01")); plantings.saveAndFlush(planting);
            var harvest = new Harvest(); harvest.setPlanting(planting); harvest.setHarvestDate(LocalDate.parse("2026-08-01")); harvest.setWeight(new BigDecimal(weight)); harvests.saveAndFlush(harvest);
        }
        var result = statistics.getStatistics();
        assertThat(result.cropHarvests()).extracting(StatisticsService.HarvestBar::weight).containsExactly(new BigDecimal("20.00"), new BigDecimal("10.00"));
        assertThat(result.cropHarvests()).extracting(StatisticsService.HarvestBar::height).containsExactly(180.0, 90.0);
        assertThat(result.plotStatuses()).extracting(StatisticsService.StatusSlice::percentage).containsExactly(0.0, 100.0);
        mvc.perform(get("/statistics")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Культура &lt;script&gt;")))
                .andExpect(content().string(not(containsString("Культура <script>"))));
    }

    @Test void roleChangesApplyAtNextAuthentication() throws Exception {
        var admin = account("roles-admin@example.test", Role.ADMIN);
        var target = account("roles-target@example.test", Role.USER);
        String hash = target.getPasswordHash();
        var oldSession = login(target.getEmail());
        mvc.perform(post("/users/" + target.getId() + "/role").with(user(admin.getEmail()).roles("ADMIN")).with(csrf()).param("role", "ADMIN"))
                .andExpect(redirectedUrl("/users"));
        assertThat(users.findById(target.getId()).orElseThrow().getRole()).isEqualTo(Role.ADMIN);
        assertThat(users.findById(target.getId()).orElseThrow().getPasswordHash()).isEqualTo(hash);
        mvc.perform(get("/users").session(oldSession)).andExpect(status().isForbidden());
        var adminSession = login(target.getEmail());
        mvc.perform(get("/users").session(adminSession)).andExpect(status().isOk())
                .andExpect(content().string(containsString(target.getEmail())))
                .andExpect(content().string(not(containsString(hash))))
                .andExpect(content().string(not(containsString("LoginPassword123"))))
                .andExpect(content().string(not(containsString("passwordHash"))));
        mvc.perform(post("/users/" + target.getId() + "/role").with(user(admin.getEmail()).roles("ADMIN")).with(csrf()).param("role", "USER"))
                .andExpect(redirectedUrl("/users"));
        var userSession = login(target.getEmail());
        mvc.perform(get("/users").session(userSession)).andExpect(status().isForbidden());
        mvc.perform(get("/statistics").session(userSession)).andExpect(status().isOk());
    }

    @Test void selfChangeAndInvalidRolesAreRejected() throws Exception {
        var admin = account("self-admin@example.test", Role.ADMIN); var target = account("invalid-target@example.test", Role.USER);
        for (String role : new String[]{"USER", "ADMIN"}) {
            mvc.perform(post("/users/" + admin.getId() + "/role").with(user(admin.getEmail()).roles("ADMIN")).with(csrf())
                    .param("role", role).param("email", target.getEmail()).param("id", target.getId().toString()))
                    .andExpect(status().isConflict()).andExpect(content().string(containsString("Свою роль изменять нельзя")));
        }
        assertThat(users.findById(admin.getId()).orElseThrow().getRole()).isEqualTo(Role.ADMIN);
        for (String role : new String[]{"ROOT", "admin", "", "ADMIN; DROP TABLE users"}) {
            mvc.perform(post("/users/" + target.getId() + "/role").with(user(admin.getEmail()).roles("ADMIN")).with(csrf()).param("role", role))
                    .andExpect(redirectedUrl("/users")).andExpect(flash().attribute("error", containsString("USER или ADMIN")));
        }
        mvc.perform(post("/users/" + target.getId() + "/role").with(user(admin.getEmail()).roles("ADMIN")).with(csrf()))
                .andExpect(redirectedUrl("/users")).andExpect(flash().attributeExists("error"));
        mvc.perform(post("/users/9223372036854775807/role").with(user(admin.getEmail()).roles("ADMIN")).with(csrf()).param("role", "USER"))
                .andExpect(status().isNotFound());
        assertThat(users.findById(target.getId()).orElseThrow().getRole()).isEqualTo(Role.USER);
    }

    @Test @WithMockUser(username = "ordinary@example.test", roles = "USER")
    void userCannotManageRolesAndNavigationIsRestricted() throws Exception {
        assertThatThrownBy(management::list).isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(() -> management.changeRole(1L, Role.ADMIN)).isInstanceOf(AccessDeniedException.class);
        mvc.perform(get("/users")).andExpect(status().isForbidden());
        mvc.perform(post("/users/1/role").with(csrf()).param("role", "ADMIN")).andExpect(status().isForbidden());
        mvc.perform(get("/about")).andExpect(status().isOk()).andExpect(content().string(containsString("Махновский Роман Витальевич")))
                .andExpect(content().string(containsString("ТРПО24-1")))
                .andExpect(content().string(containsString("245200@edu.fa.ru")))
                .andExpect(content().string(containsString("href=\"mailto:245200@edu.fa.ru\"")))
                .andExpect(content().string(containsString("15.11.2026")))
                .andExpect(content().string(containsString("Планируемая дата завершения")))
                .andExpect(content().string(containsString("16.12.2026")))
                .andExpect(content().string(containsString("В ходе обучения и выполнения курсовой работы")))
                .andExpect(content().string(containsString("проектирование баз данных и тестирование ПО.")))
                .andExpect(content().string(not(containsString("href=\"/users\""))));
        mvc.perform(get("/about").with(user("admin").roles("ADMIN"))).andExpect(content().string(containsString("href=\"/users\"")));
    }

    @Test void anonymousAndCsrf() throws Exception {
        for (String route : new String[]{"/statistics", "/users", "/about"}) mvc.perform(get(route)).andExpect(status().is3xxRedirection());
        mvc.perform(post("/users/1/role").with(user("admin").roles("ADMIN")).param("role", "USER")).andExpect(status().isForbidden());
    }

    @Test @WithMockUser(username = "bootstrap-actor@example.test", roles = "ADMIN")
    void bootstrapPreservesLegitimatelyChangedRole() {
        account("bootstrap-actor@example.test", Role.ADMIN); var initial = account("bootstrap-target@example.test", Role.ADMIN);
        String hash = initial.getPasswordHash(); management.changeRole(initial.getId(), Role.USER);
        var form = new RegistrationForm(); form.setEmail(initial.getEmail()); form.setFullName("Первоначальный администратор"); form.setPassword("AnotherPassword123");
        long count = users.count(); registration.ensureAdmin(form);
        assertThat(users.count()).isEqualTo(count);
        var reloaded = users.findById(initial.getId()).orElseThrow();
        assertThat(reloaded.getRole()).isEqualTo(Role.USER); assertThat(reloaded.getPasswordHash()).isEqualTo(hash);
    }
}
