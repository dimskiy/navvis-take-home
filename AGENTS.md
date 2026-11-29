# AGENTS.md

## AI Usage Guidelines

When using AI for development on this project, document its usage concisely:

- **Component**: The affected class, function, UI component, or module.
- **Intention**: The goal or purpose of using AI for this request.
- **Result**: Quick summary of the output produced or any adjustments made.

Only ADD usage entries, do not change existing ones.

**Mandatory Rule**: After every prompt that generates or modifies code, immediately append or update
an entry in the **"AI usage"** section located at the very bottom of `README.md`.

**Mandatory rule**: AI is not allowed to edit this file. **Mandatory rule**: never
improve/fix/implement anything that was not explicitly asked by the user.

---

## Project Completion & Quality Standards

When the project implementation is completed and the user clearly communicated about it, ensure all
of the following requirements are met:

1. **Architecture & Code Quality**
    - Clean, maintainable, and readable code with strict separation of concerns (e.g., MVVM / MVI
      architecture, repository pattern, clean layer boundaries).

2. **Verification & Testing**
    - Provide concrete evidence that the solution works correctly (e.g., automated unit/UI tests,
      execution logs, verification steps, or screenshots).

3. **Resilience & Error Handling**
    - Ensure the solution is resilient against real-world server errors (e.g., network timeouts,
      HTTP error codes, malformed payloads, retry mechanisms, fallback UI states).

4. **Performance**
    - Demonstrate that the solution is performant (e.g., optimized Jetpack Compose recompositions,
      efficient data structures, proper coroutine/flow usage, non-blocking UI thread).

5. **Handling Ambiguity**
    - Any requirement that is undefined or ambiguous is intentional. Make reasonable assumptions,
      document them explicitly, and justify the chosen approach.

6. **AI Documentation**
    - Ensure AI usage is documented across components as specified in the AI Usage Guidelines.

7. **Tech Stack & Execution Readiness**
    - The project must be fully implemented in Kotlin and Jetpack Compose, fully working, and ready
      to build and run out-of-the-box.
7. **Provide a mechanism to easily switch between mock and real implementation**
