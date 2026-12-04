package com.undercontroll.infrastructure.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

@Component
public class RestHttpClient {
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();

    public RestHttpClient(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public HttpResponse<Void> postJson(URI uri, Object payload, Duration timeout) throws IOException, InterruptedException {
        var request = HttpRequest.newBuilder(uri).timeout(timeout)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofByteArray(objectMapper.writeValueAsBytes(payload)))
                .build();
        return httpClient.send(request, HttpResponse.BodyHandlers.discarding());
    }
}
