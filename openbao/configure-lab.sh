# Example setup commands for a disposable cluster. These commands do not configure TLS,
# initialize/unseal OpenBao, or supply database passwords. Complete those operator steps
# using version-matched OpenBao documentation before enabling Kubernetes auth.
# Keep bootstrap tokens outside source control and avoid CLI arguments for secret values.

# Apply the narrow policy using a securely authenticated operator session:
bao policy write catalog-app openbao/policies/app-db.hcl

# Enable/configure Kubernetes auth and create the role using the service account and
# namespace from your release. Audience and token reviewer setup must match your cluster.
# Consult the OpenBao Kubernetes auth documentation for the exact version-specific flags.

# Configure the PostgreSQL secrets engine with a protected operator workflow. Do not put
# the database connection URL/password in this file or shell history. Grant only the
# permissions needed to create/drop short-lived lab users and restrict allowed roles.

# For testing, use an operator-controlled client to authenticate as catalog-app, read
# database/creds/catalog-readonly, and store the response in an ephemeral process-only
# environment. Never print the returned secret or commit it to Kubernetes manifests.
