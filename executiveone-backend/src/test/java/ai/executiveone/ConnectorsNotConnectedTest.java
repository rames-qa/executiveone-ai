package ai.executiveone;

import ai.executiveone.core.integration.ExternalApiConnectors;
import ai.executiveone.core.integration.IntegrationResult;
import org.junit.jupiter.api.Test;
import org.springframework.web.reactive.function.client.WebClient;
import static org.junit.jupiter.api.Assertions.*;

class ConnectorsNotConnectedTest {
    @Test
    void returnsNotConnectedWhenCredentialsMissing() {
        ExternalApiConnectors connectors = new ExternalApiConnectors(
            WebClient.builder(), "", "", "", "", "", "", ""
        );
        IntegrationResult<?> res = connectors.chatCompletion("hello");
        assertEquals("NOT_CONNECTED", res.status());
    }
}
