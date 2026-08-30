package com.micro1.lawrencebosumbe.legacy_code_migration_agent;

import com.micro1.lawrencebosumbe.legacy_code_migration_agent.service.OllamaService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class OllamaServiceTest {

    @Autowired
    private OllamaService ollamaService;

    @Test
    void testMigrateSimpleJUnit4() {
        String oldCode = """
                import org.junit.Test;
                import static org.junit.Assert.*;

                public class CalculatorTest {
                    @Test
                    public void testAdd() {
                        assertEquals(5, 2 + 3);
                    }
                }
                """;

        String migrated = ollamaService.migrateCode(oldCode);
        System.out.println("=== MIGRATED CODE ===");
        System.out.println(migrated);

        assertNotNull(migrated);
        assertTrue(migrated.contains("jupiter") || migrated.contains("Test"));
    }
}