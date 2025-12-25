# 001. Integration Test Strategy

**Status**: Accepted

## Context

As the application grows, we have a suite of unit tests that verify individual components (services, controllers) in isolation. However, we lack tests that verify the correct wiring and interaction of these components within a running Spring Boot application context.

We need to introduce integration tests to cover the full request-response cycle and find "glue" bugs related to configuration, dependency injection, and security interceptors.

The primary architectural problem is to decide on the project structure and build configuration for these integration tests, ensuring they are distinct from fast-running unit tests.

## Decision

We will adopt a **Separate Source Set** approach within the existing single Maven module.

1.  **Directory Structure**: Integration tests will be placed in a new source directory: `src/integrationTest/java`. Unit tests will remain in `src/test/java`.
2.  **Build Lifecycle**:
    *   We will use the `maven-surefire-plugin` (the default) to run unit tests during the `test` phase (`mvn test`).
    *   We will add and configure the `maven-failsafe-plugin` to run integration tests (named `*IT.java` or `*IntegrationTest.java`) during the `integration-test` and `verify` phases (`mvn verify`).
    *   We will use the `build-helper-maven-plugin` to add `src/integrationTest/java` as a recognized test source directory.

## Consequences

### Positive:
- **Clean Separation**: Keeps faster unit tests separate from slower, more complex integration tests.
- **CI/CD Efficiency**: Allows the CI pipeline to run quick unit tests first and fail fast, saving time and resources before attempting to run the full integration suite.
- **Project Simplicity**: Avoids the overhead of a multi-module Maven project, keeping the `pom.xml` and overall structure lean for a single-service application.
- **Good IDE Support**: This is a common pattern in the Java ecosystem and is well-supported by modern IDEs.

### Negative:
- **Build Configuration**: Requires adding and configuring two new plugins in the `pom.xml`.
- **Future Refactoring**: If this repository grows to contain multiple independent services (becoming a true monorepo), we may need to refactor this structure into a multi-module project to manage dependencies and build scopes more effectively.

## Options Considered

### 1. Mixed in `src/test/java`

- **Summary**: Place integration tests alongside unit tests in the default `src/test/java` directory.
- **Pros**: No build configuration changes required.
- **Cons**: All tests run during the `mvn test` phase, significantly slowing down local development and CI feedback loops. It becomes difficult to run only unit tests.
- **Decision**: Rejected. The lack of separation between test types is a significant drawback that hinders developer productivity.

### 2. Separate Maven Module

- **Summary**: Create a new Maven module within the project (e.g., `integration-tests`) that depends on the main application module.
- **Pros**: Provides the strongest isolation for tests and their dependencies. It is a highly scalable pattern suitable for large, multi-service monorepos.
- **Cons**: Introduces significant complexity (parent POM, inter-module dependencies, build order management) that is unnecessary for a single-service application.
- **Decision**: Rejected. This is considered premature optimization for the current scale of the project. The benefits do not outweigh the added complexity at this stage.
