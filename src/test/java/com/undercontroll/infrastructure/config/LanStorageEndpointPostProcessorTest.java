package com.undercontroll.infrastructure.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.logging.DeferredLogs;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Configuration;
import org.springframework.mock.env.MockEnvironment;

import static org.assertj.core.api.Assertions.assertThat;

class LanStorageEndpointPostProcessorTest {

    private final LanStorageEndpointPostProcessor processor = new LanStorageEndpointPostProcessor(new DeferredLogs());

    @Test
    @DisplayName("auto resolves to this machine's LAN IPv4 (or localhost) keeping the MinIO scheme and port")
    void resolvesAuto() {
        MockEnvironment environment = new MockEnvironment()
                .withProperty("undercontroll.storage.endpoint", "http://localhost:9000")
                .withProperty(LanStorageEndpointPostProcessor.PROPERTY, "auto");

        processor.postProcessEnvironment(environment, null);

        String expectedHost = LanStorageEndpointPostProcessor.lanAddress().orElse("localhost");
        assertThat(environment.getProperty(LanStorageEndpointPostProcessor.PROPERTY))
                .isEqualTo("http://" + expectedHost + ":9000")
                .doesNotContain("auto");
    }

    @Test
    @DisplayName("an explicit endpoint is never touched")
    void keepsExplicitValue() {
        MockEnvironment environment = new MockEnvironment()
                .withProperty(LanStorageEndpointPostProcessor.PROPERTY, "https://s3.sa-east-1.amazonaws.com");

        processor.postProcessEnvironment(environment, null);

        assertThat(environment.getProperty(LanStorageEndpointPostProcessor.PROPERTY))
                .isEqualTo("https://s3.sa-east-1.amazonaws.com");
    }

    @Test
    @DisplayName("the detected address is a private IPv4, never loopback or docker")
    void detectsPrivateIpv4() {
        LanStorageEndpointPostProcessor.lanAddress().ifPresent(address -> assertThat(address)
                .matches("^(10|172|192)\\.\\d+\\.\\d+\\.\\d+$")
                .doesNotStartWith("127.")
                .doesNotStartWith("172.17."));
    }

    @Test
    @DisplayName("is registered in spring.factories and applied on a real startup")
    void registeredOnStartup() {
        SpringApplication application = new SpringApplication(Empty.class);
        application.setWebApplicationType(WebApplicationType.NONE);
        try (ConfigurableApplicationContext context = application.run(
                "--spring.config.location=optional:classpath:/none/",
                "--undercontroll.storage.endpoint=http://localhost:9000",
                "--undercontroll.storage.public-endpoint=auto")) {
            assertThat(context.getEnvironment().getProperty(LanStorageEndpointPostProcessor.PROPERTY))
                    .startsWith("http://")
                    .endsWith(":9000")
                    .doesNotContain("auto");
        }
    }

    @Configuration
    static class Empty {
    }
}
