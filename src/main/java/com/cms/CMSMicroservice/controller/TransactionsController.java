package com.cms.CMSMicroservice.controller;

import com.cms.CMSMicroservice.model.Account;
import com.cms.CMSMicroservice.model.Card;
import com.cms.CMSMicroservice.model.ResponseBuilder;
import com.cms.CMSMicroservice.model.ResponseCode;
import com.cms.CMSMicroservice.model.Transaction;
import com.cms.CMSMicroservice.repository.AccountsRepository;
import com.cms.CMSMicroservice.repository.CardsRepository;
import com.cms.CMSMicroservice.repository.TransactionsRepository;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.Optional;

@Tag(name = "Transactions", description = "Operations related to transactions")
@RestController
@RequestMapping("/transactions")
public class TransactionsController {

    @Autowired
    private TransactionsRepository transactionsRepository;

    @Autowired
    private AccountsRepository accountsRepository;

    @Autowired
    private CardsRepository cardsRepository;

    @Operation(
        summary = "Create a transaction",
        description = "Creates a new transaction (debit or credit) after validating card and account status, balance, and expiry.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Transaction created successfully",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = Transaction.class))),
            @ApiResponse(responseCode = "400", description = "Invalid transaction request (inactive/expired card or insufficient balance)",
                content = @Content),
            @ApiResponse(responseCode = "404", description = "Card or Account not found",
                content = @Content)
        }
    )
    @PostMapping("/create")
    public ResponseEntity<?> createTransaction(
            @Parameter(description = "Transaction object with card ID, account ID, transaction type (D/C), and amount", required = true)
            @RequestBody Transaction transaction) {

        // validate card
        Optional<Card> cardOpt = cardsRepository.findById(transaction.getCard().getId());
        if (cardOpt.isEmpty()) {
            return ResponseBuilder.getInstance()
                    .setHttpStatus(HttpStatus.NOT_FOUND)
                    .setHttpResponseEntityResultCode(ResponseCode.CARD_NOT_FOUND)
                    .addHttpResponseEntityData("error", ResponseCode.getDescription(ResponseCode.CARD_NOT_FOUND))
                    .returnClientResponse();
        }
        Card card = cardOpt.get();

        if (!"ACTIVE".equalsIgnoreCase(card.getStatus())) {
            return ResponseBuilder.getInstance()
                    .setHttpStatus(HttpStatus.BAD_REQUEST)
                    .setHttpResponseEntityResultCode(ResponseCode.CARD_INACTIVE)
                    .addHttpResponseEntityData("error", ResponseCode.getDescription(ResponseCode.CARD_INACTIVE))
                    .returnClientResponse();
        }

        if (card.getExpiryDate().before(new java.util.Date())) {
            return ResponseBuilder.getInstance()
                    .setHttpStatus(HttpStatus.BAD_REQUEST)
                    .setHttpResponseEntityResultCode(ResponseCode.CARD_EXPIRED)
                    .addHttpResponseEntityData("error", ResponseCode.getDescription(ResponseCode.CARD_EXPIRED))
                    .returnClientResponse();
        }

        // validate account
        Optional<Account> accountOpt = accountsRepository.findById(transaction.getAccount().getId());
        if (accountOpt.isEmpty()) {
            return ResponseBuilder.getInstance()
                    .setHttpStatus(HttpStatus.NOT_FOUND)
                    .setHttpResponseEntityResultCode(ResponseCode.ACCOUNT_NOT_FOUND)
                    .addHttpResponseEntityData("error", ResponseCode.getDescription(ResponseCode.ACCOUNT_NOT_FOUND))
                    .returnClientResponse();
        }
        Account account = accountOpt.get();

        if (!"ACTIVE".equalsIgnoreCase(account.getStatus())) {
            return ResponseBuilder.getInstance()
                    .setHttpStatus(HttpStatus.BAD_REQUEST)
                    .setHttpResponseEntityResultCode(ResponseCode.ACCOUNT_INACTIVE)
                    .addHttpResponseEntityData("error", ResponseCode.getDescription(ResponseCode.ACCOUNT_INACTIVE))
                    .returnClientResponse();
        }

        // check sufficient balance for debit
        if ("D".equalsIgnoreCase(transaction.getTransactionType()) &&
                account.getBalance().compareTo(transaction.getTransactionAmount()) < 0) {
            return ResponseBuilder.getInstance()
                    .setHttpStatus(HttpStatus.BAD_REQUEST)
                    .setHttpResponseEntityResultCode(ResponseCode.INSUFFICIENT_BALANCE)
                    .addHttpResponseEntityData("error", ResponseCode.getDescription(ResponseCode.INSUFFICIENT_BALANCE))
                    .returnClientResponse();
        }

        // update account balance
        BigDecimal newBalance = "D".equalsIgnoreCase(transaction.getTransactionType())
                ? account.getBalance().subtract(transaction.getTransactionAmount())
                : account.getBalance().add(transaction.getTransactionAmount());
        account.setBalance(newBalance);
        accountsRepository.save(account);

        // save transaction
        transaction.setTransactionDate(Timestamp.from(Instant.now()));
        transaction.setAccount(account);
        transaction.setCard(card);
        Transaction savedTransaction = transactionsRepository.save(transaction);

        return ResponseBuilder.getInstance()
                .setHttpStatus(HttpStatus.OK)
                .setHttpResponseEntityResultCode(ResponseCode.SUCCESS)
                .addHttpResponseEntityData("transaction", savedTransaction)
                .returnClientResponse();
    }
}
