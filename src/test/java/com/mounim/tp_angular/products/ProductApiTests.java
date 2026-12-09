package com.mounim.tp_angular.products;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ProductApiTests {

    @LocalServerPort
    private int port;

    private final HttpClient client = HttpClient.newHttpClient();

    @Test
    void returnsTheInitialCatalogue() throws Exception {
        HttpResponse<String> response = send("GET", "/products", null);

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.body()).contains("Ordinateur Portable", "Imprimante Multifonction", "Smartphone 5G");
    }

    @Test
    void createsSelectsAndDeletesAProduct() throws Exception {
        HttpResponse<String> created = send("POST", "/products", """
                {"name":"  Clavier mécanique  ","price":79.90,"selected":false}
                """);

        assertThat(created.statusCode()).isEqualTo(201);
        String location = created.headers().firstValue("Location").orElseThrow();
        assertThat(created.body()).contains("\"name\":\"Clavier mécanique\"", "\"selected\":false");
        assertThat(send("GET", location, null).statusCode()).isEqualTo(200);

        HttpResponse<String> selected = send("PATCH", location, "{\"selected\":true}");
        assertThat(selected.statusCode()).isEqualTo(200);
        assertThat(selected.body()).contains("\"selected\":true", "\"price\":79.90");
        assertThat(send("GET", location, null).body()).contains("\"selected\":true");

        HttpResponse<String> unselected = send("PATCH", location, "{\"selected\":false}");
        assertThat(unselected.statusCode()).isEqualTo(200);
        assertThat(unselected.body()).contains("\"selected\":false");

        HttpResponse<String> deleted = send("DELETE", location, null);
        assertThat(deleted.statusCode()).isEqualTo(204);
        assertThat(deleted.body()).isEmpty();
        assertThat(send("GET", location, null).statusCode()).isEqualTo(404);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{\"name\":\"   \",\"price\":10}",
            "{\"name\":\" a \",\"price\":10}",
            "{\"name\":\"Clavier\",\"price\":-1}",
            "{\"name\":\"Clavier\",\"price\":12.345}",
            "{\"name\":\"Clavier\",\"price\":10000000000}",
            "{\"name\":\"Clavier\"}"
    })
    void rejectsInvalidProducts(String json) throws Exception {
        HttpResponse<String> response = send("POST", "/products", json);

        assertThat(response.statusCode()).isEqualTo(400);
        assertThat(response.body()).contains("\"errors\"", "Les données du produit sont invalides.");
    }

    @Test
    void requiresAnExplicitSelectionValue() throws Exception {
        HttpResponse<String> response = send("PATCH", "/products/1", "{}");

        assertThat(response.statusCode()).isEqualTo(400);
        assertThat(response.body()).contains("Le champ selected est obligatoire.");
    }

    @ParameterizedTest
    @ValueSource(strings = {"GET", "PATCH", "DELETE"})
    void reportsUnknownProducts(String method) throws Exception {
        HttpResponse<String> response = send(method, "/products/999999",
                method.equals("PATCH") ? "{\"selected\":true}" : null);

        assertThat(response.statusCode()).isEqualTo(404);
        assertThat(response.body()).contains("Produit introuvable");
    }

    @ParameterizedTest
    @ValueSource(strings = {"GET", "POST", "PATCH", "DELETE"})
    void allowsAngularCorsPreflight(String method) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(uri(method.equals("POST") ? "/products" : "/products/1"))
                .header("Origin", "http://localhost:4200")
                .header("Access-Control-Request-Method", method)
                .header("Access-Control-Request-Headers", "content-type")
                .method("OPTIONS", HttpRequest.BodyPublishers.noBody())
                .timeout(Duration.ofSeconds(10))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.headers().firstValue("Access-Control-Allow-Origin"))
                .contains("http://localhost:4200");
        assertThat(response.headers().firstValue("Access-Control-Allow-Methods").orElseThrow())
                .contains(method);
    }

    private HttpResponse<String> send(String method, String path, String json) throws Exception {
        HttpRequest.Builder builder = HttpRequest.newBuilder(uri(path))
                .timeout(Duration.ofSeconds(10))
                .header("Content-Type", "application/json");
        HttpRequest.BodyPublisher body = json == null
                ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofString(json);
        return client.send(builder.method(method, body).build(), HttpResponse.BodyHandlers.ofString());
    }

    private URI uri(String path) {
        return URI.create("http://localhost:" + port + path);
    }
}
