package com.jpmc.midascore.entity;

import jakarta.persistence.*;

@Entity
public class TransactionRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private long id;

    // Many transactions can have the same sender (Many-to-One)
    @ManyToOne
    @JoinColumn(name = "sender_id", nullable = false)
    private UserRecord sender;

    // Many transactions can have the same recipient (Many-to-One)
    @ManyToOne
    @JoinColumn(name = "recipient_id", nullable = false)
    private UserRecord recipient;

    @Column(nullable = false)
    private float amount;

    // NEW FIELD to store the API response
    @Column(nullable = false)
    private float incentiveAmount;

    protected TransactionRecord() {
    }

    // UPDATED CONSTRUCTOR to include incentiveAmount
    public TransactionRecord(UserRecord sender, UserRecord recipient, float amount, float incentiveAmount) {
        this.sender = sender;
        this.recipient = recipient;
        this.amount = amount;
        this.incentiveAmount = incentiveAmount;
    }
}