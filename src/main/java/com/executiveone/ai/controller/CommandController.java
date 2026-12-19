package com.executiveone.ai.controller;
import com.executiveone.ai.ExecutiveOneMain;
import com.executiveone.ai.module.AssistantConfig;
import java.time.Instant;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class CommandController {

    public record CommandRequest(String command) {}
    public record CommandResponse(String response, String status, String timestamp) {}

    // Application health check
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        return ResponseEntity.ok(Map.of(
            "status", "UP",
            "app", AssistantConfig.ASSISTANT_NAME,
            "version", AssistantConfig.VERSION,
            "timestamp", Instant.now().toString()
        ));
    }

    @GetMapping("/modules")
    public ResponseEntity<CommandResponse> modules() {
        String output = ExecutiveOneMain.dispatch("modules");
        return ResponseEntity.ok(new CommandResponse(output, "OK", Instant.now().toString()));
    }

    @PostMapping("/command")
    public ResponseEntity<CommandResponse> handleCommand(@RequestBody(required = false) CommandRequest request) {
        String input = (request != null && request.command() != null) ? request.command().trim() : "";
        if (input.isEmpty()) {
            return ResponseEntity.badRequest()
                .body(new CommandResponse("Please enter a command.", "EMPTY", Instant.now().toString()));
        }
        String output = ExecutiveOneMain.dispatch(input);
        return ResponseEntity.ok(new CommandResponse(output, "OK", Instant.now().toString()));
    }
}