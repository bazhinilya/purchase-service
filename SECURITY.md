# Security Policy

## Supported Versions

| Version | Supported          |
| ------- | ------------------ |
| 1.x.x   | :white_check_mark: |

## Reporting a Vulnerability

We take security vulnerabilities seriously. If you discover a security vulnerability, please report it responsibly.

**Please do NOT file a public issue on GitHub.**

Instead, please:

1. **Create a private security advisory** via [GitHub Security Advisories](https://github.com/bazhinilya/purchase-service/security/advisories/new)
2. **Describe** the vulnerability in detail, including steps to reproduce
3. **Include** your contact information for follow-up questions

### What to Expect

- **Acknowledgment:** We will acknowledge receipt of your report within **48 hours**
- **Assessment:** We will assess the vulnerability and update you within **7 days**
- **Resolution:** We aim to release a fix within **30 days** for critical vulnerabilities
- **Credit:** We will credit you for the discovery (unless you prefer to remain anonymous)

### Scope

The following are in scope for security reports:

- Authentication and authorization mechanisms
- Data exposure and injection vulnerabilities
- Kafka message handling and deserialization issues
- Database query security (R2DBC)
- Dependency vulnerabilities with known CVEs

### Out of Scope

- Issues in third-party dependencies (report to the respective project)
- Social engineering attacks
- Denial of Service attacks
- Issues requiring physical access to systems

Thank you for helping keep this project and its users safe!
