package ai.executiveone.core.integration;

import java.time.Instant;

public record IntegrationResult<T>(
    String provider,
    String status, // CONNECTED_LIVE | NOT_CONNECTED | SERVICE_UNAVAILABLE | PENDING_APPROVAL
    String dataSource,
    Instant syncedAt,
    T data,
    String message
) {
    public static <T> IntegrationResult<T> notConnected(String provider, String detail) {
        return new IntegrationResult<>(provider, "NOT_CONNECTED", "NONE", Instant.now(), null,
            "NOT CONNECTED – API credentials or authorization required. " + detail);
    }
    public static <T> IntegrationResult<T> unavailable(String provider, String detail) {
        return new IntegrationResult<>(provider, "SERVICE_UNAVAILABLE", "NONE", Instant.now(), null,
            "SERVICE UNAVAILABLE – Unable to retrieve live information. " + detail);
    }
    public static <T> IntegrationResult<T> live(String provider, T data) {
        return new IntegrationResult<>(provider, "CONNECTED_LIVE", "EXTERNAL_API_LIVE", Instant.now(), data, "OK");
    }
}
