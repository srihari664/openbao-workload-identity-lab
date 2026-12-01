# Java Migration

The Python workload placeholder has been removed. The workload is now Java 21 / Spring Boot in `app-java/`, and the chart uses that image. The Java app authenticates to OpenBao using the pod's projected service-account JWT over TLS with the configured CA, then requests `database/creds/catalog-readonly` (configurable in Helm values). It does not log the response credential fields. It is not yet a PostgreSQL client and has not been tested against a live OpenBao cluster.
