package dev.srihari.identity;

import java.time.Duration;

public final class DynamicCredentials {
    private final String username;
    private final String password;
    private final String leaseId;
    private final Duration leaseDuration;

    public DynamicCredentials(String username, String password, String leaseId, Duration leaseDuration) {
        this.username = username;
        this.password = password;
        this.leaseId = leaseId;
        this.leaseDuration = leaseDuration;
    }

    public String username() { return username; }
    public String password() { return password; }
    public String leaseId() { return leaseId; }
    public Duration leaseDuration() { return leaseDuration; }

    @Override
    public String toString() {
        return "DynamicCredentials[username=<redacted>, password=<redacted>, leaseId=<redacted>, leaseDuration=" + leaseDuration + "]";
    }
}
