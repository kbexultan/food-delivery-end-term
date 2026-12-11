// Ответственный по плану: Bexultan. Написал: Bexultan.
package com.fooddelivery.gateway.security;

import com.fooddelivery.common.security.JwtProperties;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.reactive.server.WebTestClient;

import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Поднимаем gateway на случайном порту и "фальшивый сервис" (HttpServer из JDK) за ним.
 * Роут /api/v1/echo/** ведёт на фальшивый сервис. Проверяем, что:
 * - без токена / с плохим токеном gateway отвечает 401 и запрос до сервиса не доходит;
 * - с хорошим токеном запрос доходит, и заголовок Authorization передан как есть;
 * - открытые пути и CORS работают.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class GatewaySecurityTest {

    private static final AtomicInteger backendCalls = new AtomicInteger();
    private static volatile String receivedAuthorization;
    private static volatile String receivedCorrelationId;
    private static final HttpServer backend = startBackend();

    private static HttpServer startBackend() {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
            server.createContext("/", exchange -> {
                backendCalls.incrementAndGet();
                receivedAuthorization = exchange.getRequestHeaders().getFirst("Authorization");
                receivedCorrelationId = exchange.getRequestHeaders().getFirst("X-Correlation-Id");
                byte[] body = "ok".getBytes(StandardCharsets.UTF_8);
                exchange.sendResponseHeaders(200, body.length);
                exchange.getResponseBody().write(body);
                exchange.close();
            });
            server.start();
            return server;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    // Тестовый роут на фальшивый сервис (настоящие роуты описывает Жигер в application.yaml)
    @DynamicPropertySource
    static void routes(DynamicPropertyRegistry registry) {
        registry.add("spring.cloud.gateway.server.webflux.routes[0].id", () -> "echo");
        registry.add("spring.cloud.gateway.server.webflux.routes[0].uri",
                () -> "http://localhost:" + backend.getAddress().getPort());
        registry.add("spring.cloud.gateway.server.webflux.routes[0].predicates[0]", () -> "Path=/api/v1/echo/**");
    }

    @AfterAll
    static void stopBackend() {
        backend.stop(0);
    }

    @Autowired
    WebTestClient client;

    @Autowired
    JwtProperties jwtProperties;

    @BeforeEach
    void reset() {
        backendCalls.set(0);
        receivedAuthorization = null;
        receivedCorrelationId = null;
    }

    @Test
    void correlationIdIsGeneratedAndPassedToService() {
        String returned = client.get().uri("/api/v1/echo/hello")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + validToken())
                .exchange()
                .expectStatus().isOk()
                .returnResult(String.class).getResponseHeaders().getFirst("X-Correlation-Id");

        assertThat(returned).isNotBlank();
        assertThat(receivedCorrelationId).isEqualTo(returned); // сервис получил тот же id
    }

    @Test
    void clientCorrelationIdIsKeptEvenOn401() {
        client.get().uri("/api/v1/echo/hello")
                .header("X-Correlation-Id", "my-trace-42")
                .exchange()
                .expectStatus().isUnauthorized()
                .expectHeader().valueEquals("X-Correlation-Id", "my-trace-42");
    }

    private String validToken(SecretKeySpec key, String issuer) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(issuer)
                .issuedAt(now)
                .expiresAt(now.plusSeconds(300))
                .subject(UUID.randomUUID().toString())
                .claim("role", "CUSTOMER")
                .build();
        return new NimbusJwtEncoder(new ImmutableSecret<>(key))
                .encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
                .getTokenValue();
    }

    private String validToken() {
        return validToken((SecretKeySpec) jwtProperties.secretKey(), jwtProperties.issuer());
    }

    @Test
    void requestWithoutToken_isRejectedWith401BeforeRouting() {
        client.get().uri("/api/v1/echo/hello")
                .exchange()
                .expectStatus().isUnauthorized()
                .expectHeader().valueEquals(HttpHeaders.WWW_AUTHENTICATE, "Bearer")
                .expectHeader().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)
                .expectBody().jsonPath("$.status").isEqualTo(401);

        assertThat(backendCalls.get()).isZero();
    }

    @Test
    void requestWithGarbageToken_isRejectedWith401() {
        client.get().uri("/api/v1/echo/hello")
                .header(HttpHeaders.AUTHORIZATION, "Bearer not-a-real-token")
                .exchange()
                .expectStatus().isUnauthorized();

        assertThat(backendCalls.get()).isZero();
    }

    @Test
    void tokenSignedWithAnotherKey_isRejectedWith401() {
        SecretKeySpec otherKey = new SecretKeySpec(
                (UUID.randomUUID() + "" + UUID.randomUUID()).getBytes(StandardCharsets.UTF_8), "HmacSHA256");

        client.get().uri("/api/v1/echo/hello")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + validToken(otherKey, jwtProperties.issuer()))
                .exchange()
                .expectStatus().isUnauthorized();

        assertThat(backendCalls.get()).isZero();
    }

    @Test
    void tokenWithWrongIssuer_isRejectedWith401() {
        client.get().uri("/api/v1/echo/hello")
                .header(HttpHeaders.AUTHORIZATION,
                        "Bearer " + validToken((SecretKeySpec) jwtProperties.secretKey(), "someone-else"))
                .exchange()
                .expectStatus().isUnauthorized();
    }

    @Test
    void validToken_isRoutedAndAuthorizationHeaderIsForwarded() {
        String token = validToken();

        client.get().uri("/api/v1/echo/hello")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .exchange()
                .expectStatus().isOk();

        assertThat(backendCalls.get()).isEqualTo(1);
        assertThat(receivedAuthorization).isEqualTo("Bearer " + token);
    }

    @Test
    void authEndpoints_arePublic() {
        // Роута на identity в тесте нет, поэтому ждём 404, но главное — не 401
        client.post().uri("/api/v1/auth/login")
                .exchange()
                .expectStatus().value(status -> assertThat(status).isNotIn(401, 403));
    }

    @Test
    void healthEndpoint_isPublic() {
        client.get().uri("/actuator/health")
                .exchange()
                .expectStatus().isOk();
    }

    @Test
    void corsPreflight_fromAllowedOrigin_isAccepted() {
        client.method(HttpMethod.OPTIONS).uri("/api/v1/echo/hello")
                .header(HttpHeaders.ORIGIN, "http://localhost:3000")
                .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "GET")
                .header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS, "Authorization")
                .exchange()
                .expectStatus().isOk()
                .expectHeader().valueEquals(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "http://localhost:3000");
    }

    @Test
    void corsPreflight_fromOtherOrigin_isRejected() {
        client.method(HttpMethod.OPTIONS).uri("/api/v1/echo/hello")
                .header(HttpHeaders.ORIGIN, "http://evil.example.com")
                .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "GET")
                .exchange()
                .expectStatus().isForbidden()
                .expectHeader().doesNotExist(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN);
    }
}
