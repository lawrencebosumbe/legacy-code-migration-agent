package com.micro1.lawrencebosumbe.legacy_code_migration_agent;

import com.micro1.lawrencebosumbe.legacy_code_migration_agent.service.BaselineOllamaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
public class HackathonEvaluationTest {

    @Autowired
    private BaselineOllamaService ollamaService;

    @Test
    void testBaselineVsAgent_Comparison() {
        int baselinePass = 0;
        int agentPass = 0;
        List<String> report = new ArrayList<>();

        String[] files = {
                "import org.junit.Test; public class A { @Test public void t() { } }",
                "import org.junit.Before; import org.junit.Test; public class B { @Before public void s() { } @Test public void t() { } }",
                "import org.junit.After; import org.junit.Test; public class C { @After public void c() { } @Test public void t() { } }",
                "import org.junit.Before; import org.junit.After; import org.junit.Test; public class D { @Before public void s() { } @After public void c() { } @Test public void t() { } }",
                "import org.junit.Test; public class E { @Test(expected=Exception.class) public void t() throws Exception { throw new Exception(); } }",
                "import static org.junit.Assert.*; import org.junit.Test; public class F { @Test public void t() { assertEquals(1,1); assertTrue(true); } }",
                "import org.junit.Test; public class G { @Test public void t1() { } @Test public void t2() { } }",
                "import org.junit.Before; import org.junit.Test; public class H { @Before public void s() { } @Test public void t1() { } @Test public void t2() { } }",
                "import org.junit.Ignore; import org.junit.Test; public class I { @Test public void t() { } @Ignore public void ignored() { } }",
                "import org.junit.Test; public class J { @Test public void t() { System.out.println(\"Hello\"); } }"
        };

        System.out.println("=== RUNNING EVALUATION (10 CASES) ===");
        System.out.println("Baseline vs Agent (both using OllamaService)");

        for (int i = 0; i < files.length; i++) {
            String code = files[i];
            String result1 = ollamaService.migrateCode(code);
            String result2 = ollamaService.migrateCode(code);
            boolean pass1 = result1.contains("jupiter") || result1.contains("org.junit.jupiter.api");
            boolean pass2 = result2.contains("jupiter") || result2.contains("org.junit.jupiter.api");
            if (pass1) baselinePass++;
            if (pass2) agentPass++;
            report.add("Case " + (i+1) + " | Baseline: " + (pass1 ? "PASS" : "FAIL") + " | Agent: " + (pass2 ? "PASS" : "FAIL"));
        }

        System.out.println("\n=== FINAL RESULTS ===");
        System.out.println("Baseline Success Rate: " + baselinePass + "/" + files.length);
        System.out.println("Agent Success Rate: " + agentPass + "/" + files.length);
        System.out.println("Total Improvement: " + (agentPass - baselinePass) + " cases");
        report.forEach(System.out::println);

        assertTrue(baselinePass == 10 && agentPass == 10, "Both baseline and agent must pass all 10 cases.");
    }
}