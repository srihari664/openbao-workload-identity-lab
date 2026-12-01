# OpenBao Workload Identity Lab

A local, synthetic lab for exploring Kubernetes workload identity and short-lived PostgreSQL credentials with OpenBao. The target demo is limited to a local cluster and dummy data: an application service account obtains only the database role allowed by policy, while a second service account is denied.

## Status: Java implementation, cluster flow not yet verified

`app-java/` is the Java 21 / Spring Boot workload. It reads the projected Kubernetes service-account JWT from its mounted token file, authenticates to OpenBao's Kubernetes auth endpoint over TLS using an explicitly trusted CA certificate, and requests the configured dynamic PostgreSQL credential path. It keeps credential fields in memory and its credential value type redacts `toString()` output. It does not yet open a PostgreSQL connection or prove lease renewal, revocation, or expiry.

OpenBao, Kubernetes, and Helm CLIs are not available in the authoring environment, so successful identity login, credential issuance, TLS, audit, backup, or restore are not claimed. Treat this as a locally tested Java configuration scaffold until the live lab is run.

## Security boundaries

Never commit unseal keys, root tokens, database passwords, kubeconfigs, private keys, or dynamic credentials. Do not put bootstrap secrets in Helm values or shell history. Use a disposable cluster and synthetic database records only. TLS and unseal handling must be configured before authentication; do not use OpenBao dev mode for these exercises. Java Strings cannot be reliably zeroed, so retain credentials only as long as needed and never log them.

## Layout

- `app-java/`: Java 21 Spring Boot workload and Maven tests.
- `charts/workload-identity-lab/`: local Helm chart for the synthetic PostgreSQL app and allowed/denied service accounts.
- `openbao/`: least-privilege ACL policy and operator setup notes.
- `scripts/`: local preflight and static configuration validation.
- `docs/`: runbook, current state, and Java workload notes.

## Prerequisites and build

Install and verify OpenBao, kubectl, Helm, Docker, and a disposable local Kubernetes distribution yourself. Build and test the Java workload with Java 21 and Maven 3.9+:

```shell
mvn -f app-java/pom.xml test
mvn -f app-java/pom.xml package
```

Build its image from the repository root with `docker build -f app-java/Dockerfile -t workload-identity-lab:dev app-java`, then load that image into your local cluster. The chart expects an externally created `postgres-bootstrap` Kubernetes Secret and an `openbao-ca` Secret. Do not commit either secret. Static config checks run with `scripts/validate-config.ps1`; they make no cluster or network calls.

## Intended workflow

1. Start a disposable local Kubernetes cluster and deploy the chart's PostgreSQL fixture.
2. Configure trusted TLS and audit logging; initialize/unseal OpenBao using a release-matched secure procedure. Keep recovery material outside this repository.
3. Enable Kubernetes auth, configure the cluster reviewer path, load `openbao/policies/app-db.hcl`, and bind only the `catalog-app` service account to the intended database role.
4. Configure the PostgreSQL secrets engine using protected operator input and dummy data.
5. Verify the Java app identity can read only the intended dynamic credential path; verify the second identity and unrelated path are denied. Never print credential response fields.
6. Add and verify a PostgreSQL connection using the dynamic credential. Revoke or wait for expiry, then test new connections separately from pre-existing sessions.
7. Complete the isolated backup/restore worksheet only after a real restore test.

Exact OpenBao API details can vary by version; validate the configuration against version-matched documentation and a disposable cluster before treating it as operational.

## Follow-up

Implement/test PostgreSQL connection handling and credential refresh/re-authentication; prove allowed/denied identities and secret-path policy; observe revocation/expiry behavior; verify audit redaction; then perform an isolated recovery drill and record actual results. HA, leader-loss, KMS/HSM, replicated DR, LDAP, PKI, Transit, and Terraform/OpenTofu remain out of scope until tested. No license has been selected; standard copyright restrictions apply.
