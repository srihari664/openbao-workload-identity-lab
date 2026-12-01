# OpenBao Workload Identity Lab

A local, synthetic lab for exploring Kubernetes workload identity and short-lived PostgreSQL credentials with OpenBao. The target demo is intentionally limited to a local cluster and dummy data: an application service account should obtain only the database role allowed by policy, while a second service account is denied.

## Status: configuration scaffold, not yet deployed

This repository currently contains Helm configuration, OpenBao policy/auth/database setup examples, and validation/runbook material. No OpenBao server or Kubernetes cluster was available when this scaffold was prepared, so no successful login, credential issuance, expiry/revocation, TLS, audit, backup, or restore drill is claimed. Verify every command against the OpenBao and Helm versions you actually install before use.

## Security boundaries

This lab is not production-ready. Never commit unseal keys, root tokens, database passwords, kubeconfigs, private keys, or generated dynamic credentials. Do not put bootstrap secrets in Helm values or shell history. Use a disposable local cluster and synthetic database records only. Scripts do not print secret values. TLS and unseal handling must be configured for the chosen local deployment before enabling authentication; the insecure dev server is not an acceptable substitute for these exercises.

## Layout

- `charts/workload-identity-lab/`: local Helm chart for the synthetic PostgreSQL app and allowed/denied service accounts.
- `openbao/`: least-privilege ACL policy and example bootstrap commands.
- `scripts/`: preflight, setup guidance and acceptance-check helpers.
- `app/`: tiny Python application shell that reads injected credentials without logging them.
- `docs/`: runbook, threat boundaries and recovery drill recording template.

## Prerequisites

Install and verify OpenBao, kubectl, Helm, and a local Kubernetes distribution yourself. Dependency installation and cluster setup are deliberately not automated by this repository. Before starting, use a throwaway cluster, verify the API endpoint and TLS trust, and arrange a secure unseal process appropriate for that environment.

## Intended workflow

1. Start a disposable local Kubernetes cluster and deploy the chart's PostgreSQL fixture.
2. Configure OpenBao TLS and audit logging; initialize/unseal using the documented local procedure. Keep generated recovery material outside this repository.
3. Enable Kubernetes auth, configure the cluster API/CA reviewer path, load `openbao/policies/app-db.hcl`, and bind only the `catalog-app` service account to the intended database role.
4. Configure the PostgreSQL secrets engine with local dummy connection material supplied interactively or by a protected operator mechanism. Never paste passwords into command-line arguments or commit them.
5. Run the allowed-identity check and denied-identity check. Confirm the application receives only the short-lived username/password through its runtime environment and does not print them.
6. Revoke or wait for expiry, then test a new database connection separately from an already-open session. Existing database sessions may remain valid depending on PostgreSQL/server behavior; record observed results rather than assuming revocation kills them.
7. Complete the isolated backup/restore worksheet only after a real restore test. Record measured timings and limitations.

Exact OpenBao CLI syntax and Kubernetes role configuration may vary by OpenBao release. Consult version-matched official documentation and verify in the disposable cluster before treating any example as operational.

## Checks

Run `scripts/preflight.ps1` to check for required local commands without changing the machine or making network requests. Run `scripts/validate-config.ps1` for local static assertions. OpenBao/Kubernetes acceptance checks require a configured disposable cluster and are intentionally not run by the static validator.

## Follow-up milestones

Prove the app identity login and deliberate policy denial; issue/revoke/expire a short-lived PostgreSQL credential and test fresh versus existing sessions; enable and inspect audit records without exposing secret values; perform an isolated backup/restore drill and capture measured results. HA, leader-loss, KMS/HSM, replicated DR, LDAP, PKI, Transit and Terraform/OpenTofu are out of scope until separately tested.

No license has been selected; standard copyright restrictions apply.

## Disposable PostgreSQL bootstrap secret

The chart deliberately requires an existing Kubernetes Secret named `postgres-bootstrap` by default and contains no database password. Before installation, create this secret in the disposable lab namespace using a protected operator workflow; do not type a real credential in chat or commit it. The database fixture uses this static bootstrap credential only. OpenBao dynamic database credentials are a separate later exercise.

Build the app image locally from `app/Dockerfile` as `workload-identity-lab:dev` and load it into the local cluster before deploying the chart. The app shell validates that connection configuration exists but does not yet authenticate to OpenBao or request credentials.
