# Security Policy

## Supported versions

ModularHub is a learning and portfolio project rather than a distributed production service. Security fixes are applied to the latest state of the `main` branch.

| Version | Supported |
|---|---|
| Latest `main` | Yes |
| Older commits or forks | No |

## Reporting a vulnerability

Please do not open a public issue for a suspected vulnerability.

Use GitHub's private vulnerability reporting / Security Advisory feature for this repository. Include:

- the affected module and file;
- reproduction steps or a proof of concept;
- expected impact;
- affected Android/API versions when relevant;
- any suggested mitigation.

Maintainers will acknowledge a complete report as soon as practical, investigate it, and coordinate disclosure after a fix is available. Reports made in good faith will be handled respectfully.

## Security scope

Relevant reports may include:

- unsafe storage or backup of sensitive data;
- exported Android component exposure;
- dependency or build-pipeline compromise;
- injection through navigation, database, or serialization boundaries;
- accidental credential or signing-key disclosure.

The fake API uses hardcoded local content and no authentication, remote server, analytics, or personal information. Product feature requests and general hardening suggestions should use a normal issue rather than private reporting.

## Secrets

Never commit signing keys, service-account files, API credentials, tokens, or a developer's `local.properties`. CI secrets must use GitHub encrypted secrets and protected environments.
