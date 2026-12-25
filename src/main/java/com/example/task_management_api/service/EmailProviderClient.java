package com.example.task_management_api.service;

import com.example.task_management_api.dto.EmailRequestDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.time.Duration;

@Service
public class EmailProviderClient {

    private final RestClient restClient;
    private final String providerUrl;

    public EmailProviderClient(
            @Value("${email.provider.url:http://127.0.0.1:8081}") String providerUrl,
            @Value("${email.provider.connect-timeout-ms:1000}") long connectTimeoutMs,
            @Value("${email.provider.read-timeout-ms:5000}") long readTimeoutMs) {
        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofMillis(connectTimeoutMs))
                .build();
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(client);
        requestFactory.setReadTimeout(Duration.ofMillis(readTimeoutMs));
        this.restClient = RestClient.builder().requestFactory(requestFactory).build();
        this.providerUrl = providerUrl;
    }

    public void send(long jobId, EmailRequestDTO email) {
        restClient.post()
                .uri(providerUrl + "/mock/email")
                .header("Idempotency-Key", String.valueOf(jobId))
                .body(email)
                .retrieve()
                .toBodilessEntity();
    }
}
