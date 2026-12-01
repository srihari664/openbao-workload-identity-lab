$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$chart = Join-Path $root 'charts\workload-identity-lab'
$required = @(
    (Join-Path $chart 'Chart.yaml'),
    (Join-Path $chart 'values.yaml'),
    (Join-Path $chart 'templates\serviceaccounts.yaml'),
    (Join-Path $chart 'templates\postgres.yaml'),
    (Join-Path $chart 'templates\postgres-service.yaml'),
    (Join-Path $chart 'templates\app.yaml'),
    (Join-Path $root 'openbao\policies\app-db.hcl')
)
foreach ($file in $required) {
    if (-not (Test-Path -LiteralPath $file)) { throw "Required configuration is missing: $file" }
}
$policy = Get-Content -Raw (Join-Path $root 'openbao\policies\app-db.hcl')
if ($policy -notmatch 'path\s+"database/creds/catalog-readonly"\s*\{\s*capabilities\s*=\s*\["read"\]\s*\}') { throw 'Policy must grant only read on the intended dynamic credential path.' }
if ($policy -match 'path\s+"\*"|capabilities\s*=\s*\[\s*"root"') { throw 'Wildcard/root policy detected.' }
$values = Get-Content -Raw (Join-Path $chart 'values.yaml')
if ($values -match '(?im)(root_token|unseal_key|private_key|client_secret|password)\s*:') { throw 'Credential-like value found in chart values.' }
$postgres = Get-Content -Raw (Join-Path $chart 'templates\postgres.yaml')
if ($postgres -notmatch 'secretKeyRef:') { throw 'PostgreSQL password must come from an existing Kubernetes Secret.' }
$app = Get-Content -Raw (Join-Path $chart 'templates\app.yaml')
if ($app -match '(?im)^\s*command:') { throw 'App container command should use the credential-safe application entrypoint.' }
Write-Output 'Static configuration checks passed. No cluster or network calls were made.'
