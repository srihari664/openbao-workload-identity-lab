package dev.srihari.identity;

import java.net.URI;
import java.nio.file.Path;
import java.time.Duration;
import java.util.concurrent.TimeUnit;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.Environment;

@SpringBootApplication
public class WorkloadApplication {
    public static void main(String[] args) {
        SpringApplication.run(WorkloadApplication.class, args);
    }

    @Bean
    CommandLineRunner workload(Environment environment) {
        return args -> {
            String address = environment.getProperty("BAO_ADDR");
            String role = environment.getProperty("BAO_ROLE");
            String tokenPath = environment.getProperty("KUBERNETES_TOKEN_PATH", "/var/run/secrets/kubernetes.io/serviceaccount/token");
            String caPath = environment.getProperty("BAO_CACERT");
            String secretPath = environment.getProperty("BAO_DATABASE_SECRET_PATH", "database/creds/catalog-readonly");
            if (address == null || role == null || caPath == null) {
                throw new IllegalStateException("BAO_ADDR, BAO_ROLE, and BAO_CACERT are required");
            }
            OpenBaoClient client = new OpenBaoClient(URI.create(address), role, tokenPath, Path.of(caPath));
            while (true) {
                DynamicCredentials credentials = client.requestCredentials(secretPath);
                try {
                    System.out.printf("Received short-lived database credential lease (TTL %d seconds); values are not logged.%n", credentials.leaseDuration().toSeconds());
                    // Database connection and renewal are deliberately separate follow-up work.
                    long pause = Math.max(1, credentials.leaseDuration().toSeconds() / 2);
                    TimeUnit.SECONDS.sleep(pause);
                } finally {
                    // Java Strings cannot be reliably zeroed; credentials stay local and are never logged.
                    credentials = null;
                }
            }
        };
    }
}
