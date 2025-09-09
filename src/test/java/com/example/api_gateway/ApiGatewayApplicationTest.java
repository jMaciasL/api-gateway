package com.example.api_gateway;

import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import com.github.tomakehurst.wiremock.WireMockServer;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public class ApiGatewayApplicationTest {

    @Value("${local.server.port}")
    private int port;

    private WebTestClient webTestClient;

    static WireMockServer demoServiceMock = new WireMockServer(0);
    static WireMockServer notificationsServiceMock = new WireMockServer(0);

    @DynamicPropertySource
    static void registerProperties(DynamicPropertyRegistry registry) {
        demoServiceMock.start();
        notificationsServiceMock.start();
        registry.add("demo.service.url", () -> "http://localhost:" + demoServiceMock.port());
        registry.add("notifications.service.url", () -> "http://localhost:" + notificationsServiceMock.port());
    }

    @BeforeEach
    void setUp() {
        System.out.println("Demo mock port: " + demoServiceMock.port());
        System.out.println("Notifications mock port: " + notificationsServiceMock.port());
        webTestClient = WebTestClient.bindToServer()
                .baseUrl("http://localhost:" + port)
                .build();

        demoServiceMock.stubFor(get(urlPathMatching("/tasks/.*"))
                .willReturn(aResponse().withStatus(200).withBody("Demo OK")));

        notificationsServiceMock.stubFor(get(urlPathMatching("/notifications/.*"))
                .willReturn(aResponse().withStatus(200).withBody("Notifications OK")));
    }

    @AfterAll
    static void tearDown() {
        demoServiceMock.stop();
        notificationsServiceMock.stop();
    }

    @Test
    void testRouteToDemoService() {
        webTestClient.get().uri("/tasks/1")
                .exchange()
                .expectStatus().isOk()
                .expectBody(String.class).isEqualTo("Demo OK");
    }

    @Test
    void testRouteToNotificationsService() {
        webTestClient.get().uri("/notifications/1")
                .exchange()
                .expectStatus().isOk()
                .expectBody(String.class).isEqualTo("Notifications OK");
    }
}
