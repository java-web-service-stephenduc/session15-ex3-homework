package com.re.btvn;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class BtvnApplicationTests {

    @Autowired
    private Environment environment;

    private final HttpClient client = HttpClient.newBuilder()
            .followRedirects(HttpClient.Redirect.NEVER) // Không tự động redirect để kiểm tra redirect tới trang login
            .build();

    private int getPort() {
        String portStr = environment.getProperty("local.server.port");
        return portStr != null ? Integer.parseInt(portStr) : 8080;
    }

    @Test
    void contextLoads() {
    }

    @Test
    void testRootPathIsPublic() throws Exception {
        int port = getPort();
        
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + "/"))
                .GET()
                .build();
        
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.body()).contains("Welcome to SmartRetail Hub!");
    }

    @Test
    void testProductsPathRequiresAuthentication() throws Exception {
        int port = getPort();
        
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + "/products"))
                .header("Accept", "text/html")
                .GET()
                .build();
        
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        // Do có cấu hình formLogin(), request không xác thực sẽ bị chuyển hướng sang trang login (302 Found)
        assertThat(response.statusCode()).isEqualTo(302);
        assertThat(response.headers().firstValue("Location")).isPresent();
        assertThat(response.headers().firstValue("Location").get()).contains("/login");
    }

    @Test
    void testProductsAllowedForAdminWithPropertiesCredentials() throws Exception {
        int port = getPort();
        
        // Encode thông tin đăng nhập "admin:password123" cho Basic Authentication
        String authHeader = "Basic " + Base64.getEncoder().encodeToString("admin:password123".getBytes());
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + "/products"))
                .header("Authorization", authHeader)
                .GET()
                .build();
        
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.body()).contains("Laptop Thinkpad", "Mouse Logitech", "Keyboard Akko");
    }
}
