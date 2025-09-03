package com.bajaj.rvq.service;

import com.bajaj.rvq.model.SolutionRequest;
import com.bajaj.rvq.model.WebhookRequest;
import com.bajaj.rvq.model.WebhookResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class RvqService implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(RvqService.class);
    
    private final WebClient webClient;
    
    @Value("${rvq.name:John Doe}")
    private String name;
    
    @Value("${rvq.regNo:REG12347}")
    private String regNo;
    
    @Value("${rvq.email:john@example.com}")
    private String email;
    
    @Value("${rvq.finalQuery:SELECT 1 as result}")
    private String finalQuery;
    
    @Value("${rvq.testMode:false}")
    private boolean testMode;

    public RvqService() {
        this.webClient = WebClient.builder()
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .codecs(configurer -> configurer.defaultCodecs().maxInMemorySize(1024 * 1024))
                .build();
    }

    @Override
    public void run(String... args) throws Exception {
        logger.info("Starting RVQ Challenge flow...");
        
        try {
            if (testMode) {
                logger.info("Test Mode: Simulating API calls");
                logger.info("Name: {}, RegNo: {}, Email: {}", name, regNo, email);
                logger.info("SQL Query: {}", finalQuery);
                logger.info("Test Mode Complete");
            } else {
                WebhookResponse response = generateWebhook();
                logger.info("Webhook generated successfully");
                
                submitSolution(response.getAccessToken(), response.getWebhook());
                logger.info("Solution submitted successfully!");
            }
            
        } catch (Exception e) {
            logger.error("Error in RVQ Challenge flow", e);
        }
    }

    private WebhookResponse generateWebhook() {
        WebhookRequest request = new WebhookRequest(name, regNo, email);
        
        return webClient.post()
                .uri("https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(WebhookResponse.class)
                .timeout(java.time.Duration.ofSeconds(30))
                .doOnError(error -> logger.error("Webhook generation failed: {}", error.getMessage()))
                .block();
    }

    private void submitSolution(String accessToken, String webhookUrl) {
        SolutionRequest request = new SolutionRequest(finalQuery);
        
        webClient.post()
                .uri("https://bfhldevapigw.healthrx.co.in/hiring/testWebhook/JAVA")
                .header(HttpHeaders.AUTHORIZATION, accessToken)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(String.class)
                .timeout(java.time.Duration.ofSeconds(30))
                .doOnError(error -> logger.error("Solution submission failed: {}", error.getMessage()))
                .block();
    }
}
