package com.estuate.zuoraapp.service;

import com.estuate.zuoraapp.dto.ZuoraTokenResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Instant;

@Slf4j
@Service
public class ZuoraTokenService {

    private final WebClient webClient;

    @Value("${zuora.base-url}")
    private String baseUrl;
    @Value("${zuora.client-id}")
    private String clientId;
    @Value("${zuora.client-secret}")
    private String clientSecret;
    @Value("${zuora.token-path}")
    private String tokenPath;

    private String token;
    private Instant expiryTime;

    public ZuoraTokenService(WebClient webClient) {
        this.webClient = webClient;
    }

    public synchronized String getToken() {
        if (token != null && expiryTime != null && Instant.now().isBefore(expiryTime)) {
            return token;
        }

        log.info("Requesting new Zuora token...");

        String formBody = "client_id=" + clientId +
                "&client_secret=" + clientSecret +
                "&grant_type=client_credentials";

        ZuoraTokenResponse res = webClient.post()
                .uri(baseUrl + tokenPath)
                .header(HttpHeaders.CONTENT_TYPE, "application/x-www-form-urlencoded")
                .bodyValue(formBody)
                .retrieve()
                .bodyToMono(ZuoraTokenResponse.class)
                .block();

        if (res == null || res.getAccess_token() == null) {
            throw new IllegalStateException("Failed to retrieve Zuora access token");
        }

        token = res.getAccess_token();
        expiryTime = Instant.now().plusSeconds(res.getExpires_in() - 60);

        log.info("Zuora access token obtained successfully (expires in {} seconds)", res.getExpires_in());
        return token;
    }
}
