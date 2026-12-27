package com.gmail.davideblade99.healthbar;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import org.bukkit.Bukkit;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Tests that the test server runs on the Paper API version it is built for.
 *
 * @since 2.0.10
 */
final class TestServerVersionTest {

    /**
     * File of the Paper API jar that holds the version of the Paper API
     *
     * @since 2.0.10
     */
    private static final String PAPER_API_VERSION_FILE = "apiVersioning.json";

    /**
     * Stops the test server
     *
     * @since 2.0.10
     */
    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    /**
     * Checks that the Paper API on the test classpath has the version that MockBukkit is built for, which MockBukkit
     * returns as the Bukkit version of its server
     *
     * @throws IOException if {@value #PAPER_API_VERSION_FILE} cannot be read
     *
     * @since 2.0.10
     */
    @Test
    @DisplayName("The Paper API of the tests is the one MockBukkit is built for")
    void paperApiMatchesMockBukkit() throws IOException {
        final ServerMock server = MockBukkit.mock();

        try (InputStream input = Bukkit.class.getClassLoader().getResourceAsStream(PAPER_API_VERSION_FILE)) {
            assertNotNull(input, PAPER_API_VERSION_FILE + " is missing from the test classpath");

            final JsonObject versioning = new Gson().fromJson(new InputStreamReader(input, StandardCharsets.UTF_8),
                    JsonObject.class);
            assertEquals(server.getBukkitVersion(), versioning.get("version").getAsString(),
                    "MockBukkit is built for another Paper API version: change the paper-api version in pom.xml");
        }
    }
}
