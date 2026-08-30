package com.micro1.lawrencebosumbe.legacy_code_migration_agent.service;

import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;

@Service
public class OllamaService {

    private final WebClient webClient;

    public OllamaService() {
        this.webClient = WebClient.create("http://localhost:11434");
    }

    public String migrateCode(String code) {
        String prompt = buildPrompt(code);
        var request = new OllamaRequest("llama3.2", prompt, false);

        try {
            //Calling Ollama and block for the response
            String jsonResponse = webClient.post()
                    .uri("/api/generate")
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();  // Blocking the thread to get the response

            if (jsonResponse == null) {
                return "Error: Null response from Ollama";
            }

            //Manual JSON parsing and no Jackson dependency needed
            int start = jsonResponse.indexOf("\"response\":\"") + 12;
            int end = jsonResponse.indexOf("\"", start);
            String result = jsonResponse.substring(start, end);

            //Fixing newline characters
            return result.replace("\\n", "\n");

        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }

    // =============================================================
    //  FOR EACH ITERATION, I EDIT THIS METHOD AND ADD ONE NEW RULE
    //  Then re-run HardEvaluationTest to see the improvement.
    // =============================================================

    private String buildPrompt(String code) {
        String rules = """
            - Replace 'org.junit.Test' with 'org.junit.jupiter.api.Test'
            - Remove 'public' from test methods
            - Replace 'org.junit.Before' with 'org.junit.jupiter.api.BeforeEach'
            """;

        // ALL RULES UNCOMMENTED (FINAL VERSION)
        rules += "- Replace 'org.junit.After' with 'org.junit.jupiter.api.AfterEach'\n";
        rules += "- Replace 'org.junit.Ignore' with 'org.junit.jupiter.api.Disabled'\n";
        rules += "- Replace 'org.junit.BeforeClass' with 'org.junit.jupiter.api.BeforeAll'\n";
        rules += "- Replace 'org.junit.AfterClass' with 'org.junit.jupiter.api.AfterAll'\n";
        rules += "- For @Test(timeout=...), replace with 'assertTimeout' and remove the timeout annotation.\n";
        rules += "- If @RunWith is present, remove it.\n";

        // RETURN the final prompt (DO NOT call cleanResult here)
        return """
            You are a Java migration expert.
            Convert the following JUnit 4 test code to JUnit 5.
            Follow these rules strictly:
            %s
            - Return ONLY the migrated code, no explanations, no markdown.
            - Keep all other imports and code exactly as they are.

            Code to migrate:
            %s
            """.formatted(rules, code);
    }

    record OllamaRequest(String model, String prompt, boolean stream) {}
}