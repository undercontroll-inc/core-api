package com.undercontroll.infrastructure.config;

import org.apache.commons.logging.Log;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.boot.logging.DeferredLogFactory;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.net.URI;
import java.util.Comparator;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

public class LanStorageEndpointPostProcessor implements EnvironmentPostProcessor, Ordered {

    static final String PROPERTY = "undercontroll.storage.public-endpoint";
    static final String AUTO = "auto";

    private static final Pattern IGNORED_INTERFACES =
            Pattern.compile("^(docker|br-|veth|utun|bridge|vmnet|vboxnet|llw|awdl|anpi|ap\\d|gif|stf|tun|tap).*");

    private final Log log;

    public LanStorageEndpointPostProcessor(DeferredLogFactory logFactory) {
        this.log = logFactory.getLog(LanStorageEndpointPostProcessor.class);
    }

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        if (!AUTO.equalsIgnoreCase(environment.getProperty(PROPERTY, "").trim())) {
            return;
        }
        URI internal = URI.create(environment.getProperty("undercontroll.storage.endpoint", "http://localhost:9000"));
        String host = lanAddress().orElse("localhost");
        String resolved = internal.getScheme() + "://" + host + ":" + (internal.getPort() == -1 ? 9000 : internal.getPort());
        environment.getPropertySources().addFirst(new MapPropertySource("lanStorageEndpoint", Map.of(PROPERTY, resolved)));
        log.info("Storage public endpoint resolved to " + resolved + " (set STORAGE_PUBLIC_ENDPOINT to override)");
    }

    static Optional<String> lanAddress() {
        try {
            return NetworkInterface.networkInterfaces()
                    .filter(LanStorageEndpointPostProcessor::isUsable)
                    .sorted(Comparator.comparing((NetworkInterface nic) -> !nic.getName().startsWith("en"))
                            .thenComparing(NetworkInterface::getName))
                    .flatMap(NetworkInterface::inetAddresses)
                    .filter(address -> address instanceof Inet4Address && address.isSiteLocalAddress())
                    .map(InetAddress::getHostAddress)
                    .findFirst();
        } catch (SocketException e) {
            return Optional.empty();
        }
    }

    private static boolean isUsable(NetworkInterface nic) {
        try {
            return nic.isUp() && !nic.isLoopback() && !nic.isVirtual() && !nic.isPointToPoint()
                    && !IGNORED_INTERFACES.matcher(nic.getName()).matches();
        } catch (SocketException e) {
            return false;
        }
    }

    @Override
    public int getOrder() {
        return Ordered.LOWEST_PRECEDENCE;
    }
}
