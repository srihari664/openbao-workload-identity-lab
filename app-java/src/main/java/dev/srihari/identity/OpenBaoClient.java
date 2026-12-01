package dev.srihari.identity;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyStore;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.time.Duration;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManagerFactory;

public final class OpenBaoClient {
    private static final ObjectMapper JSON = new ObjectMapper();
    private final HttpClient http;
    private final URI address;
    private final String role;
    private final String tokenPath;

    public OpenBaoClient(URI address, String role, String tokenPath, Path caCertificate) throws Exception {
        this.address = address;
        this.role = role;
        this.tokenPath = tokenPath;
        SSLContext sslContext = sslContext(caCertificate);
        this.http = HttpClient.newBuilder().sslContext(sslContext).connectTimeout(Duration.ofSeconds(5)).build();
    }

    public DynamicCredentials requestCredentials(String secretPath) throws IOException, InterruptedException {
        String jwt = Files.readString(Path.of(tokenPath)).trim();
        if (jwt.isEmpty()) throw new IllegalStateException("Kubernetes service-account token is empty");
        JsonNode loginBody = JSON.createObjectNode().put("role", role).put("jwt", jwt);
        JsonNode login = post("/v1/auth/kubernetes/login", loginBody, null);
        String clientToken = requiredText(login.path("auth"), "client_token");
        JsonNode secret = get("/v1/" + trimSlashes(secretPath), clientToken);
        JsonNode data = secret.path("data");
        return new DynamicCredentials(
                requiredText(data, "username"),
                requiredText(data, "password"),
                requiredText(secret, "lease_id"),
                Duration.ofSeconds(secret.path("lease_duration").asLong(0)));
    }

    private JsonNode post(String path, JsonNode body, String token) throws IOException, InterruptedException {
        HttpRequest.Builder request = HttpRequest.newBuilder(address.resolve(path)).timeout(Duration.ofSeconds(10))
                .header("Content-Type", "application/json").POST(HttpRequest.BodyPublishers.ofString(JSON.writeValueAsString(body)));
        if (token != null) request.header("X-Vault-Token", token);
        return send(request.build());
    }

    private JsonNode get(String path, String token) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(address.resolve(path)).timeout(Duration.ofSeconds(10))
                .header("X-Vault-Token", token).GET().build();
        return send(request);
    }

    private JsonNode send(HttpRequest request) throws IOException, InterruptedException {
        HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new IllegalStateException("OpenBao request failed with HTTP " + response.statusCode());
        }
        return JSON.readTree(response.body());
    }

    private static String requiredText(JsonNode node, String field) {
        JsonNode value = node.path(field);
        if (!value.isTextual() || value.asText().isBlank()) throw new IllegalStateException("OpenBao response is missing " + field);
        return value.asText();
    }

    private static String trimSlashes(String path) {
        String trimmed = path.replaceAll("^/+|/+$", "");
        if (trimmed.isBlank() || trimmed.contains("..")) throw new IllegalArgumentException("Invalid OpenBao secret path");
        return trimmed;
    }

    private static SSLContext sslContext(Path caCertificate) throws Exception {
        if (caCertificate == null || !Files.isRegularFile(caCertificate)) {
            throw new IllegalArgumentException("A trusted OpenBao CA certificate file is required");
        }
        CertificateFactory factory = CertificateFactory.getInstance("X.509");
        X509Certificate certificate;
        try (var input = Files.newInputStream(caCertificate)) {
            certificate = (X509Certificate) factory.generateCertificate(input);
        }
        KeyStore trustStore = KeyStore.getInstance(KeyStore.getDefaultType());
        trustStore.load(null, null);
        trustStore.setCertificateEntry("openbao-ca", certificate);
        TrustManagerFactory managers = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
        managers.init(trustStore);
        SSLContext context = SSLContext.getInstance("TLS");
        context.init(null, managers.getTrustManagers(), null);
        return context;
    }
}
