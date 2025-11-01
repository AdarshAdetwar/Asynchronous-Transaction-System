package com.jpmc.midascore.component;

import com.jpmc.midascore.entity.UserRecord;
import com.jpmc.midascore.entity.TransactionRecord;
import com.jpmc.midascore.foundation.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class TransactionProcessor {
    static final Logger logger = LoggerFactory.getLogger(TransactionProcessor.class);

    private final DatabaseConduit databaseConduit;
    private final IncentiveClient incentiveClient; // NEW Field for injection

    // UPDATED Constructor to inject IncentiveClient
    public TransactionProcessor(DatabaseConduit databaseConduit, IncentiveClient incentiveClient) {
        this.databaseConduit = databaseConduit;
        this.incentiveClient = incentiveClient;
    }

    public void process(Transaction transaction) {
        logger.info("Processing transaction: {}", transaction.toString());

        // 1. Retrieve Sender and Recipient
        UserRecord sender = databaseConduit.getUserRecord(transaction.getSenderId());
        UserRecord recipient = databaseConduit.getUserRecord(transaction.getRecipientId());

        // 2. Validation Check: ID validity (same as before)
        if (sender == null || recipient == null) {
            logger.warn("Transaction failed: Sender ({}) or Recipient ({}) ID not found.", transaction.getSenderId(), transaction.getRecipientId());
            return;
        }

        // 3. Validation Check: SENDER has sufficient funds (same as before)
        if (sender.getBalance() < transaction.getAmount()) {
            logger.warn("Transaction failed: Sender (ID: {}) has insufficient funds. Balance: {}, Amount: {}", sender.getId(), sender.getBalance(), transaction.getAmount());
            return;
        }

        // 4. NEW LOGIC: Get Incentive from API
        float incentiveAmount = incentiveClient.getIncentiveAmount(transaction);
        
        // 5. Update Balances
        float newSenderBalance = sender.getBalance() - transaction.getAmount();
        
        // Incentive is ADDED to recipient, NOT deducted from sender.
        float newRecipientBalance = recipient.getBalance() + transaction.getAmount() + incentiveAmount; 

        databaseConduit.updateBalance(sender.getId(), newSenderBalance);
        databaseConduit.updateBalance(recipient.getId(), newRecipientBalance);

        // 6. Record Transaction (UPDATED to include incentiveAmount)
        TransactionRecord record = new TransactionRecord(sender, recipient, transaction.getAmount(), incentiveAmount);
        databaseConduit.save(record); 

        logger.info("Transaction successful. Sender ID: {}, Recipient ID: {}. Incentive: {}", sender.getId(), recipient.getId(), incentiveAmount);
    }
}