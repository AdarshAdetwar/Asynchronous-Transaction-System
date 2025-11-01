package com.jpmc.midascore.component;

import com.jpmc.midascore.foundation.Incentive;
import com.jpmc.midascore.foundation.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class IncentiveClient {
    static final Logger logger = LoggerFactory.getLogger(IncentiveClient.class);
    
    // API endpoint as defined in the task description
    private static final String INCENTIVE_API_URL = "http://localhost:8080/incentive";
    
    private final RestTemplate restTemplate;

    public IncentiveClient(RestTemplateBuilder builder) {
        this.restTemplate = builder.build();
    }

    public float getIncentiveAmount(Transaction transaction) {
        logger.debug("Requesting incentive for: {}", transaction.toString());
        try {
            // POST the Transaction object and expect an Incentive object in return
            Incentive incentive = restTemplate.postForObject(INCENTIVE_API_URL, transaction, Incentive.class);
            
            if (incentive != null) {
                logger.debug("Received incentive amount: {}", incentive.getAmount());
                return incentive.getAmount();
            }
        } catch (Exception e) {
            // Log error but treat failure to get incentive as 0.0 incentive
            logger.warn("Failed to call incentive API: {}. Defaulting to 0.0 incentive.", e.getMessage());
        }
        return 0.0f; 
    }
}