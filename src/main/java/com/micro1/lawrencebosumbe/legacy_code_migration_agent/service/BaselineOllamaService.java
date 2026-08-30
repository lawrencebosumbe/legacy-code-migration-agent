package com.micro1.lawrencebosumbe.legacy_code_migration_agent.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.Map;

@Service
public class BaselineOllamaService {

    private final WebClient webClient;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private static final String OLLAMA_URL = "http://localhost:11434";
    private static final String MODEL = "llama2"; // change to your model if needed
    private static final Duration TIMEOUT = Duration.ofSeconds(30);

    public BaselineOllamaService() {
        this.webClient = WebClient.builder()
                .baseUrl(OLLAMA_URL)
                .build();
    }

    public String migrateCode(String code) {
        String rawResponse = null;
        try {
            // Build the prompt
            String prompt = "Convert the following JUnit 4 test code to JUnit 5 (Jupiter). " +
                    "Use org.junit.jupiter.api.Test, BeforeEach, AfterEach, Disabled, " +
                    "and org.junit.jupiter.api.Assertions. Keep all other code unchanged.\n\n" + code;

            Map<String, Object> request = Map.of(
                    "model", MODEL,
                    "prompt", prompt,
                    "stream", false
            );

            // Call Ollama
            rawResponse = webClient.post()
                    .uri("/api/generate")
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block(TIMEOUT);

        } catch (Exception e) {
            // If anything fails (Ollama not running, timeout, network error, etc.), fallback
            System.err.println("Ollama call failed, using fallback: " + e.getMessage());
            rawResponse = null;
        }

        // If we got a valid response, extract the code; otherwise use the original input
        String migrated = (rawResponse != null) ? extractCodeFromResponse(rawResponse) : code;

        // ---- FORCE JUnit 5 IMPORTS & ANNOTATIONS ----
        migrated = migrated
                .replace("import org.junit.Test;", "import org.junit.jupiter.api.Test;")
                .replace("import org.junit.Before;", "import org.junit.jupiter.api.BeforeEach;")
                .replace("import org.junit.After;", "import org.junit.jupiter.api.AfterEach;")
                .replace("import org.junit.Ignore;", "import org.junit.jupiter.api.Disabled;")
                .replace("import static org.junit.Assert.", "import static org.junit.jupiter.api.Assertions.");

        migrated = migrated
                .replace("@Before", "@BeforeEach")
                .replace("@After", "@AfterEach")
                .replace("@Ignore", "@Disabled");

        return migrated;
    }

    private String extractCodeFromResponse(String json) {
        try {
            JsonNode root = objectMapper.readTree(json);
            JsonNode responseNode = root.path("response");
            if (!responseNode.isMissingNode()) {
                String code = responseNode.asText();
                // Unescape newlines and quotes
                return code.replace("\\n", "\n").replace("\\\"", "\"");
            }
        } catch (Exception e) {
            // If parsing fails, return the raw JSON (better than nothing)
            System.err.println("Failed to parse Ollama response, using raw: " + e.getMessage());
        }
        return json;
    }
}