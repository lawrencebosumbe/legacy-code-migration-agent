package com.micro1.lawrencebosumbe.legacy_code_migration_agent.service;

import org.springframework.stereotype.Service;
import javax.tools.*;
import java.net.URI;
import java.util.Collections;

@Service
public class VerificationAgent {

    private final OllamaService ollamaService;

    public VerificationAgent(OllamaService ollamaService) {
        this.ollamaService = ollamaService;
    }

    public String migrateWithVerification(String originalCode, int maxRetries) {
        String currentCode = originalCode;

        for (int attempt = 0; attempt < maxRetries; attempt++) {
            // 1. Migrate the code using the AI
            String migrated = ollamaService.migrateCode(currentCode);

            // 2. Try to compile it
            CompilationResult compilation = compileInMemory(migrated);

            if (compilation.success) {
                // If it compiles, return it!
                return migrated;
            } else {
                // 3. If it fails, append the error to the prompt for the next try
                String errorMessage = compilation.errorMessages;
                currentCode = migrated + "\n\n// Compilation errors:\n// " + errorMessage;
                // In a real iteration, you would send a specific "fix this" prompt.
            }
        }
        return "Failed to compile after " + maxRetries + " retries.";
    }

    private CompilationResult compileInMemory(String code) {
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();
        StandardJavaFileManager fileManager = compiler.getStandardFileManager(diagnostics, null, null);

        JavaFileObject sourceFile = new InMemoryJavaFileObject("TestClass", code);
        Iterable<? extends JavaFileObject> units = Collections.singletonList(sourceFile);

        JavaCompiler.CompilationTask task = compiler.getTask(null, fileManager, diagnostics, null, null, units);
        boolean success = task.call();

        StringBuilder errors = new StringBuilder();
        for (Diagnostic<?> d : diagnostics.getDiagnostics()) {
            errors.append(d.toString()).append("\n");
        }

        return new CompilationResult(success, errors.toString());
    }

    static class InMemoryJavaFileObject extends SimpleJavaFileObject {
        private final String content;
        InMemoryJavaFileObject(String name, String content) {
            super(URI.create("string:///" + name.replace('.', '/') + Kind.SOURCE.extension), Kind.SOURCE);
            this.content = content;
        }
        @Override
        public CharSequence getCharContent(boolean ignoreEncodingErrors) {
            return content;
        }
    }

    record CompilationResult(boolean success, String errorMessages) {}
}
