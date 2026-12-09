package com.farm;

import jakarta.servlet.RequestDispatcher;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import static org.hamcrest.Matchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest @AutoConfigureMockMvc @Transactional
class FinalRegressionTest {
    @Autowired MockMvc mvc;
    @Test @WithMockUser(roles = "ADMIN")
    void errorDispatchUsesRussianMessagesWithoutTechnicalDetails() throws Exception {
        mvc.perform(get("/missing-final-page")).andExpect(status().isNotFound());
        for (int code : new int[]{400, 403, 404, 500}) {
            mvc.perform(get("/error").accept(org.springframework.http.MediaType.TEXT_HTML).requestAttr(RequestDispatcher.ERROR_STATUS_CODE, code))
                    .andExpect(status().is(code)).andExpect(view().name("error"))
                    .andExpect(content().string(not(containsString("Whitelabel"))))
                    .andExpect(content().string(containsString("На страницу входа")));
        }
        mvc.perform(get("/error").accept(org.springframework.http.MediaType.TEXT_HTML).requestAttr(RequestDispatcher.ERROR_STATUS_CODE, 404))
                .andExpect(content().string(containsString("Страница не найдена")));
    }
    @Test void registrationRejectsOversizedAndBlankFields() throws Exception {
        mvc.perform(post("/register").with(csrf()).param("fullName", "x".repeat(151)).param("email", "x".repeat(250)+"@example.org").param("password", "x".repeat(73)))
                .andExpect(model().attributeHasFieldErrors("registration", "fullName", "email", "password"));
        mvc.perform(post("/register").with(csrf()).param("fullName", " ").param("email", " ").param("password", " "))
                .andExpect(model().attributeHasFieldErrors("registration", "fullName", "email", "password"));
    }
    @Test @WithMockUser(roles = "ADMIN")
    void allListsRejectInvalidSortAndLongSearch() throws Exception {
        for (String route : new String[]{"/land-plots", "/crops", "/plantings", "/harvests"}) {
            mvc.perform(get(route).param("direction", "wrong")).andExpect(model().attributeHasFieldErrors("filter", "direction"));
            mvc.perform(get(route).param("sort", "")).andExpect(model().attributeHasFieldErrors("filter", "sort"));
            mvc.perform(get(route).param("name", "x".repeat(101))).andExpect(model().attributeHasFieldErrors("filter", "name"));
        }
    }
}
