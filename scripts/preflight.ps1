param(
    [string]$Namespace = 'workload-lab',
    [string]$Release = 'identity-lab'
)
$ErrorActionPreference = 'Stop'
$required = @('kubectl', 'helm')
foreach ($name in $required) {
    if (-not (Get-Command $name -ErrorAction SilentlyContinue)) {
        Write-Error "Required command '$name' is not installed. Install and verify it yourself; this script does not install tools."
    }
}
Write-Output "Preflight only. Namespace=$Namespace Release=$Release"
Write-Output 'This script makes no network requests and changes no cluster resources.'
Write-Output 'Review the disposable-cluster and TLS/unseal prerequisites in README.md before deployment.'
