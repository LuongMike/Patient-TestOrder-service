package com.team4.patientservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;

@Service
@RequiredArgsConstructor
@Slf4j
public class TestOrderServiceClient {

    private final RestTemplateBuilder restTemplateBuilder;

    @org.springframework.beans.factory.annotation.Value("${testorder.service.base-url:}")
    private String testOrderServiceBaseUrl;

    private RestTemplate restTemplate(){
        return restTemplateBuilder.build();
    }

    /**
     * Check whether the given medical record has any pending or ongoing test orders.
     * Returns true if there are linked pending/ongoing orders.
     */
    public boolean hasPendingOrOngoingOrders(Long recordId){
        if (testOrderServiceBaseUrl == null || testOrderServiceBaseUrl.isBlank()){
            log.warn("Test Order service base URL not configured; skipping pending order check for recordId={}", recordId);
            return false;
        }

        try {
            URI uri = UriComponentsBuilder.fromUriString(testOrderServiceBaseUrl)
                    .path("/api/test-orders")
                    .queryParam("recordId", recordId)
                    .queryParam("status", "PENDING,ONGOING")
                    .build().toUri();

            Object[] results = restTemplate().getForObject(uri, Object[].class);
            return results != null && results.length > 0;

        } catch (RestClientException e){
            log.error("Failed to call Test Order service at {}", testOrderServiceBaseUrl, e);
            throw new IllegalStateException("Could not verify linked test orders: " + e.getMessage(), e);
        }
    }
}
