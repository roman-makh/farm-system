package com.farm;
import com.farm.model.Role;
import com.farm.repository.UserRepository;
import com.farm.service.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import static org.assertj.core.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest @AutoConfigureMockMvc
@org.springframework.transaction.annotation.Transactional
class AuthIntegrationTest {
 @Autowired MockMvc mvc;
 @Autowired UserRepository users;
 @Autowired UserService service;
 @Autowired PasswordEncoder encoder;
 @Test void registrationLoginAndLogout() throws Exception {
  mvc.perform(post("/register").with(csrf()).param("fullName", "Иван Иванов").param("email", " New@Example.org ").param("password", "StrongPass123").param("role", "ADMIN"))
   .andExpect(redirectedUrl("/login?registered"));
  var u = users.findByEmail("new@example.org").orElseThrow();
  assertThat(u.getRole()).isEqualTo(Role.USER);
  assertThat(u.getPasswordHash()).isNotEqualTo("StrongPass123");
  assertThat(encoder.matches("StrongPass123", u.getPasswordHash())).isTrue();
  mvc.perform(post("/register").with(csrf()).param("fullName", "Иван").param("email", "NEW@example.org").param("password", "StrongPass123"))
   .andExpect(status().isOk()).andExpect(model().attributeHasFieldErrors("registration", "email"));
  var result = mvc.perform(post("/login").with(csrf()).param("email", "NEW@example.org").param("password", "StrongPass123"))
   .andExpect(authenticated().withUsername("new@example.org")).andExpect(redirectedUrl("/land-plots")).andReturn();
  var session = (org.springframework.mock.web.MockHttpSession) result.getRequest().getSession(false);
  mvc.perform(get("/land-plots").session(session)).andExpect(status().isOk()).andExpect(content().string(org.hamcrest.Matchers.containsString("Земельные участки")));
  mvc.perform(post("/logout").session(session).with(csrf())).andExpect(unauthenticated()).andExpect(redirectedUrl("/login?logout"));
 }
 @Test void securityAndValidation() throws Exception {
  mvc.perform(get("/land-plots")).andExpect(status().is3xxRedirection());
  mvc.perform(get("/land-plots/new").with(user("user").roles("USER"))).andExpect(status().isForbidden());
  mvc.perform(get("/land-plots/new").with(user("admin").roles("ADMIN"))).andExpect(status().isOk());
  mvc.perform(get("/land-plots").with(user("admin").roles("ADMIN"))).andExpect(status().isOk());
  mvc.perform(post("/register")).andExpect(status().isForbidden());
  mvc.perform(post("/logout").with(user("user"))).andExpect(status().isForbidden());
  mvc.perform(post("/login").with(csrf()).param("email", "missing@example.org").param("password", "wrong"))
   .andExpect(unauthenticated()).andExpect(redirectedUrl("/login?error"));
  mvc.perform(post("/register").with(csrf()).param("fullName", " ").param("email", "bad").param("password", "short"))
   .andExpect(model().attributeHasFieldErrors("registration", "fullName", "email", "password"));
  mvc.perform(post("/register").with(csrf()).param("fullName", "Иван").param("email", "long@example.org").param("password", "я".repeat(37)))
   .andExpect(model().attributeHasFieldErrors("registration", "passwordWithinBcryptLimit"));
  mvc.perform(get("/login")).andExpect(status().isOk());
  mvc.perform(get("/register")).andExpect(status().isOk());
 }
 @Test void adminIsIdempotent() {
  var admin = users.findAll().stream().filter(u -> u.getRole() == Role.ADMIN).findFirst().orElseThrow();
  var form = new RegistrationForm(); form.setFullName(admin.getFullName()); form.setEmail(admin.getEmail()); form.setPassword("AnotherPass123");
  long before = users.count(); service.ensureAdmin(form); service.ensureAdmin(form);
  assertThat(users.count()).isEqualTo(before);
  assertThat(users.findByEmail(admin.getEmail()).orElseThrow().getPasswordHash()).isEqualTo(admin.getPasswordHash());
 }
}
