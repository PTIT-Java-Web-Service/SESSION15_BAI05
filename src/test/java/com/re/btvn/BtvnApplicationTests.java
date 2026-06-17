package com.re.btvn;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class BtvnApplicationTests {

    @Autowired
    private Environment environment;

    private final HttpClient client = HttpClient.newHttpClient();

    private int getPort() {
        String portStr = environment.getProperty("local.server.port");
        return portStr != null ? Integer.parseInt(portStr) : 8080;
    }

    @Test
    void contextLoads() {
    }

    @Test
    void testRegisterAndLoginFlow() throws Exception {
        int port = getPort();

        // 1. Đăng ký tài khoản mới thành công -> Trả về 201 Created
        String registerJson = "{\"username\":\"testuser\",\"password\":\"testpass\"}";
        HttpRequest registerRequest = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + "/api/auth/register"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(registerJson))
                .build();
        HttpResponse<String> registerResponse = client.send(registerRequest, HttpResponse.BodyHandlers.ofString());
        assertThat(registerResponse.statusCode()).isEqualTo(201);
        assertThat(registerResponse.body()).contains("Registration successful");

        // 2. Đăng ký trùng username -> Trả về 409 Conflict
        HttpResponse<String> duplicateResponse = client.send(registerRequest, HttpResponse.BodyHandlers.ofString());
        assertThat(duplicateResponse.statusCode()).isEqualTo(409);
        assertThat(duplicateResponse.body()).contains("Username already exists");

        // 3. Đăng nhập thành công -> Trả về 200 OK
        String loginJson = "{\"username\":\"testuser\",\"password\":\"testpass\"}";
        HttpRequest loginRequest = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + "/api/auth/login"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(loginJson))
                .build();
        HttpResponse<String> loginResponse = client.send(loginRequest, HttpResponse.BodyHandlers.ofString());
        assertThat(loginResponse.statusCode()).isEqualTo(200);
        assertThat(loginResponse.body()).contains("Login successful");

        // 4. Đăng nhập thất bại do sai mật khẩu -> Trả về 401 Unauthorized
        String wrongLoginJson = "{\"username\":\"testuser\",\"password\":\"wrongpass\"}";
        HttpRequest wrongLoginRequest = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + "/api/auth/login"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(wrongLoginJson))
                .build();
        HttpResponse<String> wrongLoginResponse = client.send(wrongLoginRequest, HttpResponse.BodyHandlers.ofString());
        assertThat(wrongLoginResponse.statusCode()).isEqualTo(401);
        assertThat(wrongLoginResponse.body()).contains("Invalid username or password");
    }
}
