package com.estuate.zuoraapp.client;

import com.estuate.zuoraapp.dto.WorkflowDetailDto;
import com.estuate.zuoraapp.dto.WorkflowDto;
import com.estuate.zuoraapp.service.ZuoraTokenService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
public class ZuoraClient {

    private final WebClient webClient;
    private final ZuoraTokenService tokenService;

    @Value("${zuora.base-url}")
    private String baseUrl;

    @Value("${zuora.workflows-path}")
    private String workflowsPath;

    public ZuoraClient(WebClient webClient, ZuoraTokenService tokenService) {
        this.webClient = webClient;
        this.tokenService = tokenService;
    }

    /**
     * Generic GET request handler to Zuora with token injection and retry logic.
     */
    private <T> T get(String path, Class<T> clazz) {
        String token = tokenService.getToken();
        try {
            return webClient.get()
                    .uri(baseUrl + path)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .retrieve()
                    .bodyToMono(clazz)
                    .timeout(Duration.ofSeconds(10))
                    .retry(1)
                    .block();
        } catch (WebClientResponseException.Unauthorized e) {
            log.warn("Token expired, refreshing...");
            tokenService.getToken(); // refresh
            return get(path, clazz);
        } catch (Exception e) {
            log.error("Error calling Zuora API (GET {}): {}", path, e.getMessage());
            throw new RuntimeException("Zuora API call failed: " + e.getMessage());
        }
    }

    /**
     * Generic POST request handler.
     */
    private <T> T post(String path, Map<String, Object> body, Class<T> clazz) {
        String token = tokenService.getToken();
        try {
            return webClient.post()
                    .uri(baseUrl + path)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(clazz)
                    .timeout(Duration.ofSeconds(10))
                    .retry(1)
                    .block();
        } catch (WebClientResponseException.Unauthorized e) {
            log.warn("Token expired, refreshing...");
            tokenService.getToken();
            return post(path, body, clazz);
        } catch (Exception e) {
            log.error("Error calling Zuora API (POST {}): {}", path, e.getMessage());
            throw new RuntimeException("Zuora API call failed: " + e.getMessage());
        }
    }

    /**
     * Fetch list of pending workflows.
     */
    public List<WorkflowDto> getPendingWorkflows() {
        WorkflowDto[] result = get(workflowsPath + "/pending", WorkflowDto[].class);
        return List.of(result);
    }

    /**
     * Fetch single workflow detail.
     */
    public WorkflowDetailDto getWorkflowById(String id) {
        return get(workflowsPath + "/" + id, WorkflowDetailDto.class);
    }

    /**
     * Approve a workflow.
     */
    public Map<String, Object> approveWorkflow(String id, String comment) {
        post(workflowsPath + "/" + id + "/approve", Map.of("comment", comment), Object.class);
        return Map.of("success", true, "newStatus", "approved");
    }

    /**
     * Reject a workflow.
     */
    public Map<String, Object> rejectWorkflow(String id, String comment) {
        post(workflowsPath + "/" + id + "/reject", Map.of("comment", comment), Object.class);
        return Map.of("success", true, "newStatus", "rejected");
    }
}
