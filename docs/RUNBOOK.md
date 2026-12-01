# Local Lab Runbook

## Scope and trust boundary

Use a disposable local Kubernetes cluster and fictitious data. This runbook is a plan for a verification session, not evidence that the operations have been performed. Record exact OpenBao, Kubernetes, Helm, and PostgreSQL versions and every observed result. Do not copy secret values into the worksheet, terminal transcript, screenshots, or repository.

## TLS and bootstrap

Before enabling Kubernetes auth, configure a trusted TLS endpoint for OpenBao and distribute only the CA certificate needed by the workload. Verify certificate identity from inside the cluster. Do not use a dev-mode server, disable certificate verification, put private keys in chart values, or bake tokens into a container image. Initialize and unseal using the release-specific documented procedure; keep recovery shares and operator credentials in an external protected location. Never paste them into shell commands or this repository.

Enable an audit device before the workload exercise. Inspect that request paths, identities, and outcomes are recorded while token and response bodies/credential values are not copied into the lab log. Audit backend availability and redaction behavior are version/configuration dependent and must be verified, not assumed.

## Identity and policy check

Bind the `catalog-app` Kubernetes service account in the lab namespace to the least-privilege OpenBao role. Set namespace, audience, issuer/CA validation, and role name according to the cluster and OpenBao version. Do not bind broad namespace wildcards or the `default` service account.

Expected checks:

| Test | Expected outcome |
|---|---|
| `catalog-app` login to its bound role | Allowed |
| Read `database/creds/catalog-readonly` | Allowed |
| Read an unrelated path such as `secret/data/other` | Denied |
| `catalog-denied` login to the app role | Denied |

Capture status codes and non-sensitive identity metadata only. Treat mismatch as a failed exercise; do not broaden policy to make a test pass.

## Short-lived PostgreSQL credentials

Configure the database secrets engine with a dedicated lab database and synthetic role. Use protected operator input for static connection setup and grant only the database permissions required by the test. Request the dynamic credential with the bound app identity, then connect using a fresh PostgreSQL session. Record lease TTL and a redacted lease identifier, never username/password.

Revoke the lease (or wait for expiry) and test opening a new connection. Separately observe an already-open session: database/session behavior may differ from whether OpenBao can issue further credentials. Record the observed result; do not claim revocation terminates existing sessions without verifying it.

## Recovery drill worksheet

Do not run backup or restore against a non-disposable environment. Export/encrypt the backup according to the selected OpenBao storage mode and keep it outside this repo. Restore into an isolated empty test environment with access controls equivalent to the source lab.

| Field | Record |
|---|---|
| Date and operator | |
| OpenBao/storage version | |
| Backup method and encrypted artifact location (no secrets) | |
| Restore start/end and elapsed time | |
| Policies/auth methods/secrets engines restored | |
| App login and intended dynamic credential test | |
| Negative identity/path denial retest | |
| Audit records available after restore | |
| Errors, limitations, and follow-up | |

Only mark recovery successful if the restored service passes both allow and deny tests and dynamic credentials can be issued/revoked with the expected behavior. Recovery material remains outside source control.
