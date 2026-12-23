package br.edu.uefs.pbl.backend;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;

class HealthEndpointTest {

    @Test
    void healthEndpointReturnsUp() throws Exception {
        SpringApplication application = new SpringApplication(BackendApplication.class);

        try (ConfigurableApplicationContext context = application.run("--server.port=0")) {
            Integer port = context.getEnvironment().getProperty("local.server.port", Integer.class);
            assertNotNull(port);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:" + port + "/actuator/health"))
                    .GET()
                    .build();

            HttpResponse<String> response = HttpClient.newHttpClient()
                    .send(request, HttpResponse.BodyHandlers.ofString());

            assertEquals(200, response.statusCode());
            assertTrue(Pattern.compile("\"status\"\\s*:\\s*\"UP\"")
                    .matcher(response.body())
                    .find());
        }
    }
}
