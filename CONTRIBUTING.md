# Contributing to purchase-service

Thank you for your interest in contributing! We welcome contributions from everyone.

## Code of Conduct

By participating in this project, you agree to abide by our [Code of Conduct](CODE_OF_CONDUCT.md).
Please report unacceptable behavior to [conduct@purchase-service.dev](mailto:conduct@purchase-service.dev).

## How to Contribute

### Reporting Bugs

Before creating bug reports, please check the existing issues to avoid duplicates.
When creating a bug report, include as many details as possible:

- **Use a clear and descriptive title**
- **Describe the exact steps to reproduce the problem**
- **Provide specific examples** to demonstrate the steps
- **Describe the behavior you observed** and what you expected to see
- **Include relevant logs, stack traces, or error messages**
- **Specify your environment:** OS, Java/Kotlin version, database version

### Suggesting Enhancements

Enhancement suggestions are tracked as GitHub issues. When creating an enhancement request:

- **Use a clear and descriptive title**
- **Provide a detailed description** of the suggested enhancement
- **Explain why this enhancement would be useful** to most contributors
- **List some resources or examples** if applicable

### Pull Requests

1. **Fork** the repository and create your branch from `main`
2. **Install dependencies:** `./gradlew build`
3. **Make your changes** following the project's coding conventions
4. **Write or update tests** to cover your changes
5. **Ensure all tests pass:** `./gradlew test`
6. **Update documentation** if needed
7. **Commit your changes** following [Conventional Commits](https://www.conventionalcommits.org/)
8. **Push to your fork** and submit a Pull Request

## Development Guidelines

### Code Style

- Follow existing code formatting and naming conventions
- Use meaningful variable and function names
- Keep functions small and focused on a single responsibility
- Add KDoc comments for public APIs

### Commit Messages

Follow [Conventional Commits](https://www.conventionalcommits.org/):

```
<type>(<scope>): <description>

[optional body]

[optional footer]
```

**Types:**

- `feat` — a new feature
- `fix` — a bug fix
- `docs` — documentation only changes
- `style` — code style changes (formatting, semicolons, etc.)
- `refactor` — code refactoring
- `test` — adding or updating tests
- `chore` — maintenance tasks, build changes

**Examples:**

```
feat(kafka): add retry logic for failed message publishing
fix(outbox): resolve race condition in event publishing
docs: update configuration table with new variables
```

### Testing

- Write unit tests for new domain logic and utilities
- Write integration tests for Kafka consumers/producers
- Aim for meaningful coverage, not just numbers
- Ensure tests are deterministic and fast

### Architecture Notes

- Keep domain logic separate from infrastructure code
- Use DDD patterns: aggregates, value objects, domain events
- Follow the Outbox pattern for reliable event publishing
- Prefer reactive patterns (R2DBC, WebFlux) over blocking

## Getting Help

- Open an issue with the `question` label
- Check existing issues and discussions
- Reach out to maintainers

## License

By contributing to this project, you agree that your contributions will be licensed under the project's [GPL-3.0 License](LICENSE).
