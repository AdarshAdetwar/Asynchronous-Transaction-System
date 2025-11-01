package com.jpmc.midascore.kafka;

import com.jpmc.midascore.component.TransactionProcessor;
import com.jpmc.midascore.foundation.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class TransactionListener {
    static final Logger logger = LoggerFactory.getLogger(TransactionListener.class);

    private final TransactionProcessor transactionProcessor;

    // Inject the processor to handle the message
    public TransactionListener(TransactionProcessor transactionProcessor) {
        this.transactionProcessor = transactionProcessor;
    }

    // Use the configurable property for the topic name
    @KafkaListener(topics = "${general.kafka-topic}", groupId = "midas-core-group")
    public void listen(Transaction transaction) {
        logger.info("Received message from Kafka: {}", transaction.toString());
        
        // Pass the deserialized transaction object to the processor
        transactionProcessor.process(transaction);
    }
}