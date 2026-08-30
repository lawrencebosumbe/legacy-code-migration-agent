package com.micro1.lawrencebosumbe.legacy_code_migration_agent;

import com.micro1.lawrencebosumbe.legacy_code_migration_agent.service.OllamaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
public class HardEvaluationTest {
    @Autowired
    private OllamaService service; // We will iterate by changing the prompt in this service

    @Test
    void testHardCases() {
        int passCount = 0;
        List<String> report = new ArrayList<>();

        // 10 HARD JUnit 4 patterns that the baseline prompt MISSES
        String[] files = {
                // 1. @After
                "import org.junit.After; import org.junit.Test; public class A { @After public void c() { } @Test public void t() { } }",

                // 2. @BeforeClass
                "import org.junit.BeforeClass; import org.junit.Test; public class B { @BeforeClass public static void s() { } @Test public void t() { } }",

                // 3. @AfterClass
                "import org.junit.AfterClass; import org.junit.Test; public class C { @AfterClass public static void s() { } @Test public void t() { } }",

                // 4. @Ignore
                "import org.junit.Ignore; import org.junit.Test; public class D { @Test public void t() { } @Ignore public void i() { } }",

                // 5. @Test(timeout)
                "import org.junit.Test; public class E { @Test(timeout=1000) public void t() { } }",

                // 6. @RunWith (JUnit4)
                "import org.junit.Test; import org.junit.runner.RunWith; import org.junit.runners.JUnit4; @RunWith(JUnit4.class) public class F { @Test public void t() { } }",

                // 7. @Before + @After combined
                "import org.junit.Before; import org.junit.After; import org.junit.Test; public class G { @Before public void s() { } @After public void c() { } @Test public void t() { } }",

                // 8. @BeforeClass + @AfterClass combined
                "import org.junit.BeforeClass; import org.junit.AfterClass; import org.junit.Test; public class H { @BeforeClass public static void s() { } @AfterClass public static void c() { } @Test public void t() { } }",

                // 9. @Ignore + @Test
                "import org.junit.Ignore; import org.junit.Test; public class I { @Ignore @Test public void t() { } }",

                // 10. Extreme mix (Runner + Before + After + Test)
                "import org.junit.Before; import org.junit.After; import org.junit.Test; import org.junit.runner.RunWith; import org.junit.runners.JUnit4; @RunWith(JUnit4.class) public class J { @Before public void s() { } @After public void c() { } @Test public void t() { } }"
        };

        for (String code : files) {
            String result = service.migrateCode(code);
            boolean ok = result.contains("jupiter") || result.contains("org.junit.jupiter.api");
            if (ok) passCount++;
            report.add("Result: " + (ok ? "PASS" : "FAIL"));
        }

        System.out.println("=== HARD TEST RESULTS ===");
        System.out.println("Passed: " + passCount + "/" + files.length);
        report.forEach(System.out::println);
        assertTrue(passCount >= 3, "Baseline should at least handle basic ones.");
    }
}
