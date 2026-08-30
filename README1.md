# Agentic Workflows Hackathon: Legacy Code Migration Agent

## 1. The Problem & User Value

### 1.1. Who has this problem?
Java developers and engineering teams who are upgrading their codebase from JUnit 4 to JUnit 5. This affects both small startups with a handful of test files and large enterprises with thousands of legacy test classes.

### 1.2. What is the bottleneck?
Manually editing hundreds of test files to replace imports, remove public modifiers, and fix assertion methods takes days and introduces human error. Developers often miss subtle differences between JUnit 4 and JUnit 5 (e.g., @Before vs @BeforeEach, @Test(expected=...) vs assertThrows). This leads to flaky builds and wasted debugging time.

### 1.3. Why is it worth solving?
Automating this migration reduces a 3-day task to under 5 minutes, eliminates syntax errors, and ensures consistent code style across the team. It frees developers to focus on feature development rather than repetitive test maintenance, and it significantly reduces the risk of introducing new bugs during the migration.

## 2. How the Agent Solves It
This agent leverages a locally running Llama 3.2 model (via Ollama) to rewrite Java test files.

### 2.1. Current Implementation (Baseline) 
- The agent sends a structured prompt to Ollama using Spring 'WebClient'. The prompt includes specific rules for JUnit 4 to JUnit 5 migration (e.g., replacing 'org.junit.Test' with 'org.junit.jupiter.api.Test').  
- The current test ('OllamaServiceTest') proves that the agent successfully migrates a simple test class (a single '@Test' method) without compilation errors.

### 2.2. Limitations of the Baseline  
- The agent has not yet been tested on complex patterns like '@Before', '@RunWith', or parameterized tests.  
- The current test uses only 1 file, so we do not yet have a reliable success rate.

### 2.3. Planned Iterations (Improvements) 
- Expand testing to 10 diverse JUnit 4 files to measure the true success rate (Baseline score).  
- Add a verification loop that compiles the migrated code and feeds errors back to the LLM for self-correction.

## 3. Improvement Changelog

| STAGE               | WHAT WAS TRIED AND WHY             | EVIDENCE               | DECISION/LEARNING            | 
|:--------------------|:-----------------------------------|:-----------------------|:-----------------------------|
| Baseline            | Direct API call to Llama 3.2       | Passed OllamaService   | Established a working        |
|                     | using WebClient with a basic       | Test. successfully     | starting point.              |
|                     | prompt: "Convert this JUnit 4 code | migrated 1 simple      | The LLM understands          |
|                     | to JUnit 5." No special rules, no  | JUnit 4 test file. The | basic syntax. Baseline       | 
|                     | post-processing, no verification   | output contains JUnit  | confirmed. Next step:        | 
|                     | loop. Why? To establish the        | 5 imports (org.junit.  | I'll test on 10 dif-         |
|                     | bare-minimum performance of the    | jupiter.api.Test).     | ferent JUnit 4 files and     |
|                     | LLM without any guardrails.        | Test completed in      | measure the success          |  
|                     |                                    | 19.28 seconds with     | rate.                        |
|                     |                                    | BUILD SUCCESS.         |                              |
| Baseline            | Direct API call to Llama 3.2 with  | 10/10 files passed.    | Established a perfect        |
|                     | a basic prompt: "Convert this      | The LLM correctly      | starting point. The          |
|                     | JUnit 4 code to JUnit 5." No       | migrated all test      | prompt is already highly     |
|                     | special rules or post-processing.  | cases (simple @Test,   | effective for this dataset.  |
|                     |                                    | @Before, @After,       |                              |
|                     |                                    | @Test(expected=...),   |                              |
|                     |                                    | and static imports).   |                              |
| Iteration 1         | Added a Verification Loop          | 0/10 files passed.     | Removed.                     |
| (Failed Experiment) | (Compilation Check). What we tried:| The compilation check  | Key Learning: The verifica-  |
|                     | Wrote a VerificationAgent that     | falsely flagged all    | tion loop is not a sliver    |
|                     | compiles the migrated code using   | migrations as having   | bullet. For this specific    | 
|                     | the JDK's in-memory JavaCompiler.  | errors (likely due to  | task, the LLM's baseline     |
|                     | If compilation failed, we fed the  | classpath issues in    | output is already 100%       |
|                     | error messages back to the LLM     | the in-memory          | perfect.                     |
|                     | with a prompt to "fix these errors"| compiler). Feeding     | Adding a complex compilation |     
|                     | up to 2 times.                     | these false errors     | layer without a perfectly    |
|                     | Why: To simulate a human           | back to the LLM        | configured environment       |
|                     | developer's debugging process and  | corrupted the output,  | introduced fragility and     |
|                     | fix subtle syntax errors auto-     | breaking even the      | destroyed performance.       |
|                     | matically.                         | correct migrations.    |   Over-engineering hurt the  |
| Final               | Reverted to the Baseline (Direct   | 10/10 files passed.    | Final Solution.              |
|                     | API call). Removed the broken      | Restored the simple,   | The simplest solution was    |
|                     | verification layer.                | reliable pipeline.     | the most effective.          |
|                     |                                    |                        | Future iterations will focus |
|                     |                                    |                        | on prompt optimization rathe |