package com.kordyk.arrangementservice.integrationTest.webClient;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.mockserver.client.MockServerClient;
import org.mockserver.integration.ClientAndServer;

abstract class BaseWebclientIT {
    private static ClientAndServer mockServer;
    protected static int port;

    protected MockServerClient client;

    @BeforeAll
    static void beforeAll() {
        mockServer = ClientAndServer.startClientAndServer(0);
        port = mockServer.getLocalPort();
    }

    @AfterAll
    static void afterAll() {
        if (mockServer != null) {
            mockServer.stop();
        }
    }

    @BeforeEach
    void setUp() {
        client = new MockServerClient("localhost", port);
        client.reset();
    }
}
