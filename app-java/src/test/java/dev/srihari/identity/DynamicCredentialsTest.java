package dev.srihari.identity;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import org.junit.jupiter.api.Test;

class DynamicCredentialsTest {
    @Test
    void stringRepresentationNeverContainsCredentialMaterial() {
        DynamicCredentials credentials = new DynamicCredentials("temporary-user", "synthetic-password", "lease-123", Duration.ofMinutes(5));
        assertThat(credentials.toString()).doesNotContain("temporary-user", "synthetic-password", "lease-123");
        assertThat(credentials.toString()).contains("redacted", "PT5M");
    }
}
