package com.farm;

import com.farm.model.Role;
import com.farm.model.User;
import com.farm.repository.LandPlotRepository;
import com.farm.repository.UserRepository;
import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.security.crypto.password.PasswordEncoder;
import static org.assertj.core.api.Assertions.*;

/** Проверяет servlet forward настоящим HTTP, который MockMvc не выполняет повторно. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class AccessDeniedHttpIntegrationTest {
    private static final String PASSWORD = "Fr01TestPassword123";
    private final String marker = "FR01-" + UUID.randomUUID();
    private final List<Long> createdUsers = new ArrayList<>();
    @LocalServerPort int port;
    @Autowired UserRepository users;
    @Autowired LandPlotRepository plots;
    @Autowired PasswordEncoder encoder;

    private URI uri(String path) { return URI.create("http://127.0.0.1:" + port + path); }
    private HttpResponse<String> get(HttpClient client, String path) throws Exception {
        return client.send(HttpRequest.newBuilder(uri(path)).header("Accept", "text/html").GET().build(), HttpResponse.BodyHandlers.ofString());
    }
    private String token(HttpClient client) throws Exception {
        String html = get(client, "/land-plots").body();
        var match = Pattern.compile("name=\"_csrf\"[^>]*value=\"([^\"]+)\"").matcher(html);
        assertThat(match.find()).as("Real server rendered a CSRF token").isTrue();
        return match.group(1);
    }
    private HttpResponse<String> send(HttpClient client, String method, String path, Map<String, String> fields) throws Exception {
        String body = fields.entrySet().stream().map(e -> URLEncoder.encode(e.getKey(), StandardCharsets.UTF_8) + "=" + URLEncoder.encode(e.getValue(), StandardCharsets.UTF_8)).collect(Collectors.joining("&"));
        return client.send(HttpRequest.newBuilder(uri(path)).header("Accept", "text/html").header("Content-Type", "application/x-www-form-urlencoded")
            .method(method, HttpRequest.BodyPublishers.ofString(body)).build(), HttpResponse.BodyHandlers.ofString());
    }
    private HttpClient login(Role role) throws Exception {
        String email = marker.toLowerCase(Locale.ROOT) + "@example.test";
        var account = users.saveAndFlush(new User("FR01 fixture", email, encoder.encode(PASSWORD), role));
        createdUsers.add(account.getId());
        var client = HttpClient.newBuilder().cookieHandler(new CookieManager(null, CookiePolicy.ACCEPT_ALL)).followRedirects(HttpClient.Redirect.NORMAL).build();
        var match = Pattern.compile("name=\"_csrf\"[^>]*value=\"([^\"]+)\"").matcher(get(client, "/login").body());
        assertThat(match.find()).isTrue();
        var response = send(client, "POST", "/login", Map.of("email", email, "password", PASSWORD, "_csrf", match.group(1)));
        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.uri().getPath()).isEqualTo("/land-plots");
        return client;
    }
    private Map<String, String> validPlot(String csrf) {
        return Map.of("name", marker, "area", "1.25", "location", "Место проверки", "status", "свободен", "_csrf", csrf);
    }
    @AfterEach void cleanup() {
        plots.findAll().stream().filter(p -> marker.equals(p.getName())).forEach(plots::delete);
        createdUsers.forEach(users::deleteById);
    }
    @Test void userPostForbiddenKeepsDataAndRussianMessage() throws Exception {
        var client = login(Role.USER); long before = plots.count();
        var response = send(client, "POST", "/land-plots", validPlot(token(client)));
        assertThat(plots.count()).as("Forbidden POST does not insert data").isEqualTo(before);
        assertThat(users.findById(createdUsers.getFirst()).orElseThrow().getRole()).isEqualTo(Role.USER);
        assertThat(response.statusCode()).isEqualTo(403);
        assertThat(response.body()).contains("Доступ запрещён", "У вашей учётной записи нет прав");
    }
    @Test void samePostAndTokenWorkForAdmin() throws Exception {
        var client = login(Role.ADMIN); long before = plots.count();
        var response = send(client, "POST", "/land-plots", validPlot(token(client)));
        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.uri().getPath()).isEqualTo("/land-plots");
        assertThat(plots.count()).isEqualTo(before + 1);
        assertThat(response.body()).contains(marker, "Запись добавлена");
    }
    @Test void realUnsupportedMethodsStay405AndCsrfIsRequired() throws Exception {
        var client = login(Role.ADMIN); String csrf = token(client); long before = plots.count();
        assertThat(send(client, "POST", "/statistics", Map.of("_csrf", csrf)).statusCode()).isEqualTo(405);
        assertThat(get(client, "/land-plots/-1/delete").statusCode()).isEqualTo(405);
        var fields = new HashMap<>(validPlot(csrf)); fields.remove("_csrf");
        var denied = send(client, "POST", "/land-plots", fields);
        assertThat(denied.statusCode()).isEqualTo(403);
        assertThat(denied.body()).contains("Доступ запрещён");
        assertThat(plots.count()).isEqualTo(before);
    }
}
