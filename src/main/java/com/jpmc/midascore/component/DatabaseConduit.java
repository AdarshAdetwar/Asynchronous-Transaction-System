package com.jpmc.midascore.component;
import com.jpmc.midascore.repository.UserRepository;
import com.jpmc.midascore.entity.UserRecord;
import com.jpmc.midascore.entity.TransactionRecord; // NEW Import
//import com.jpmc.midascore.repository.UserRepository;
import com.jpmc.midascore.repository.TransactionRepository; // NEW Import
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class DatabaseConduit {
    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository; // NEW Field

    // Updated Constructor
    public DatabaseConduit(UserRepository userRepository, TransactionRepository transactionRepository) {
        this.userRepository = userRepository;
        this.transactionRepository = transactionRepository; // NEW Injection
    }

    public void save(UserRecord userRecord) {
        userRepository.save(userRecord);
    }
    
    // NEW: Method to save the TransactionRecord
    public void save(TransactionRecord transactionRecord) {
        transactionRepository.save(transactionRecord);
    }

    public UserRecord getUserRecord(long id) {
        Optional<UserRecord> optionalUser = userRepository.findById(id);
        return optionalUser.orElse(null); 
    }

    public UserRecord updateBalance(long id, float newBalance) {
        UserRecord userRecord = getUserRecord(id);
        
        if (userRecord != null) {
            userRecord.setBalance(newBalance);
            save(userRecord);
            return userRecord;
        }
        return null;
    }
}