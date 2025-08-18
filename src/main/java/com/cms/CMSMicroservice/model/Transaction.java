package com.cms.CMSMicroservice.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.UUID;

@Entity
@Table(name = "tbl_transactions")
@Data
public class Transaction {

    @Id
    @GeneratedValue
    private UUID id;

    @NotNull
    @Column(name = "transaction_amount")
    private BigDecimal transactionAmount;

    @NotNull
    @Column(name = "transaction_date")
    private Timestamp transactionDate;

    @NotNull
    @Column(name = "transaction_type")
    private String transactionType;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id")
    private Account account;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "card_id")
    private Card card;
    
    @NotNull
    @Column(name = "response")
    private String response;
}

