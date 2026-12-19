package ai.executiveone.core.integration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import java.util.Map;

@Service
public class ExternalApiConnectors {
    private final WebClient webClient;
    private final String openAiKey;
    private final String googleMapsKey;
    private final String razorpayKeyId;
    private final String razorpayKeySecret;
    private final String whatsAppToken;
    private final String whatsAppPhoneId;
    private final String digiLockerClientId;

    public ExternalApiConnectors(
            WebClient.Builder builder,
            @Value("${executiveone.integrations.openai-api-key:}") String openAiKey,
            @Value("${executiveone.integrations.google-maps-api-key:}") String googleMapsKey,
            @Value("${executiveone.integrations.razorpay-key-id:}") String razorpayKeyId,
            @Value("${executiveone.integrations.razorpay-key-secret:}") String razorpayKeySecret,
            @Value("${executiveone.integrations.whatsapp-token:}") String whatsAppToken,
            @Value("${executiveone.integrations.whatsapp-phone-number-id:}") String whatsAppPhoneId,
            @Value("${executiveone.integrations.digilocker-client-id:}") String digiLockerClientId) {
        this.webClient = builder.build();
        this.openAiKey = openAiKey;
        this.googleMapsKey = googleMapsKey;
        this.razorpayKeyId = razorpayKeyId;
        this.razorpayKeySecret = razorpayKeySecret;
        this.whatsAppToken = whatsAppToken;
        this.whatsAppPhoneId = whatsAppPhoneId;
        this.digiLockerClientId = digiLockerClientId;
    }

    public IntegrationResult<Map<?, ?>> chatCompletion(String prompt) {
        if (openAiKey == null || openAiKey.isBlank()) {
            return IntegrationResult.notConnected("OPENAI_RESPONSES_API", "Set OPENAI_API_KEY.");
        }
        try {
            Map<?, ?> res = webClient.post()
                .uri("https://api.openai.com/v1/chat/completions")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + openAiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(Map.of(
                    "model", "gpt-4o-mini",
                    "messages", new Object[]{
                        Map.of("role", "system", "content", "You are ExecutiveOne AI. Be concise and factual."),
                        Map.of("role", "user", "content", prompt)
                    }
                ))
                .retrieve()
                .bodyToMono(Map.class)
                .block();
            return IntegrationResult.live("OPENAI_RESPONSES_API", res);
        } catch (Exception ex) {
            return IntegrationResult.unavailable("OPENAI_RESPONSES_API", ex.getMessage());
        }
    }

    public IntegrationResult<Map<?, ?>> directions(String origin, String destination) {
        if (googleMapsKey == null || googleMapsKey.isBlank()) {
            return IntegrationResult.notConnected("GOOGLE_MAPS_ROUTES", "Set GOOGLE_MAPS_API_KEY.");
        }
        try {
            Map<?, ?> res = webClient.get()
                .uri(u -> u.scheme("https").host("maps.googleapis.com")
                    .path("/maps/api/directions/json")
                    .queryParam("origin", origin)
                    .queryParam("destination", destination)
                    .queryParam("key", googleMapsKey)
                    .build())
                .retrieve()
                .bodyToMono(Map.class)
                .block();
            return IntegrationResult.live("GOOGLE_MAPS_ROUTES", res);
        } catch (Exception ex) {
            return IntegrationResult.unavailable("GOOGLE_MAPS_ROUTES", ex.getMessage());
        }
    }

    public IntegrationResult<Map<?, ?>> createRazorpayOrder(long amountPaise, String receipt) {
        if (razorpayKeyId == null || razorpayKeyId.isBlank() || razorpayKeySecret == null || razorpayKeySecret.isBlank()) {
            return IntegrationResult.notConnected("RAZORPAY_ORDERS_API", "Set RAZORPAY_KEY_ID and RAZORPAY_KEY_SECRET.");
        }
        try {
            Map<?, ?> res = webClient.post()
                .uri("https://api.razorpay.com/v1/orders")
                .headers(h -> h.setBasicAuth(razorpayKeyId, razorpayKeySecret))
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(Map.of("amount", amountPaise, "currency", "INR", "receipt", receipt))
                .retrieve()
                .bodyToMono(Map.class)
                .block();
            return IntegrationResult.live("RAZORPAY_ORDERS_API", res);
        } catch (Exception ex) {
            return IntegrationResult.unavailable("RAZORPAY_ORDERS_API", ex.getMessage());
        }
    }

    public IntegrationResult<Map<?, ?>> sendWhatsAppMessage(String toE164, String text) {
        if (whatsAppToken == null || whatsAppToken.isBlank() || whatsAppPhoneId == null || whatsAppPhoneId.isBlank()) {
            return IntegrationResult.notConnected("WHATSAPP_CLOUD_API", "Set WHATSAPP_ACCESS_TOKEN and WHATSAPP_PHONE_NUMBER_ID.");
        }
        try {
            Map<?, ?> res = webClient.post()
                .uri("https://graph.facebook.com/v21.0/" + whatsAppPhoneId + "/messages")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + whatsAppToken)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(Map.of(
                    "messaging_product", "whatsapp",
                    "to", toE164,
                    "type", "text",
                    "text", Map.of("body", text)
                ))
                .retrieve()
                .bodyToMono(Map.class)
                .block();
            return IntegrationResult.live("WHATSAPP_CLOUD_API", res);
        } catch (Exception ex) {
            return IntegrationResult.unavailable("WHATSAPP_CLOUD_API", ex.getMessage());
        }
    }

    public IntegrationResult<String> digiLockerStatus() {
        if (digiLockerClientId == null || digiLockerClientId.isBlank()) {
            return IntegrationResult.notConnected("DIGILOCKER_OAUTH", "Set DIGILOCKER_CLIENT_ID and DIGILOCKER_CLIENT_SECRET.");
        }
        return IntegrationResult.live("DIGILOCKER_OAUTH", "OAuth client configured; user consent token required for document fetch.");
    }
}
