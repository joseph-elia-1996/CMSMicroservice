package com.cms.CMSMicroservice.controller;

import com.cms.CMSMicroservice.model.Account;
import com.cms.CMSMicroservice.model.ResponseBuilder;
import com.cms.CMSMicroservice.model.ResponseCode;
import com.cms.CMSMicroservice.repository.AccountsRepository;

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
import java.util.Optional;
import java.util.UUID;

@Tag(name = "Accounts", description = "Operations related to accounts management")
@RestController
@RequestMapping("/accounts")
public class AccountsController {

    @Autowired
    private AccountsRepository accountsRepository;

    @Operation(
        summary = "Create a new account",
        description = "Creates a new account with an initial balance (optional). Status is set to ACTIVE automatically.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Account successfully created",
                content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = Account.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input",
                content = @Content)
        }
    )
    @PostMapping("/create")
    public ResponseEntity<?> createAccount(
            @Parameter(description = "Account object to create", required = true)
            @RequestBody Account account) {

        account.setId(UUID.randomUUID());
        account.setStatus("ACTIVE");
        if (account.getBalance() == null) {
            account.setBalance(BigDecimal.ZERO);
        }

        Account savedAccount = accountsRepository.save(account);

        return ResponseBuilder.getInstance()
                .setHttpStatus(HttpStatus.OK)
                .setHttpResponseEntityResultCode(ResponseCode.SUCCESS)
                .addHttpResponseEntityData("account", savedAccount)
                .returnClientResponse();
    }

    @Operation(
        summary = "Get account details",
        description = "Fetches account information by account ID",
        responses = {
            @ApiResponse(responseCode = "200", description = "Account found",
                content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = Account.class))),
            @ApiResponse(responseCode = "404", description = "Account not found", content = @Content)
        }
    )
    @GetMapping("/{id}")
    public ResponseEntity<?> getAccountDetails(
            @Parameter(description = "UUID of the account", required = true)
            @PathVariable UUID id) {

        Optional<Account> optionalAccount = accountsRepository.findById(id);
        if (optionalAccount.isEmpty()) {
            return ResponseBuilder.getInstance()
                    .setHttpStatus(HttpStatus.NOT_FOUND)
                    .setHttpResponseEntityResultCode(ResponseCode.NOT_FOUND)
                    .returnClientResponse();
        }

        return ResponseBuilder.getInstance()
                .setHttpStatus(HttpStatus.OK)
                .setHttpResponseEntityResultCode(ResponseCode.SUCCESS)
                .addHttpResponseEntityData("account", optionalAccount.get())
                .returnClientResponse();
    }

    @Operation(
        summary = "Update account status",
        description = "Updates the status of an existing account (e.g., ACTIVE, INACTIVE)",
        responses = {
            @ApiResponse(responseCode = "200", description = "Account status updated successfully",
                content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = Account.class))),
            @ApiResponse(responseCode = "404", description = "Account not found", content = @Content)
        }
    )
    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(
            @Parameter(description = "UUID of the account", required = true)
            @PathVariable UUID id,
            @Parameter(description = "New status for the account", example = "ACTIVE", required = true)
            @RequestParam String status) {

        Optional<Account> optionalAccount = accountsRepository.findById(id);
        if (optionalAccount.isEmpty()) {
            return ResponseBuilder.getInstance()
                    .setHttpStatus(HttpStatus.NOT_FOUND)
                    .setHttpResponseEntityResultCode(ResponseCode.NOT_FOUND)
                    .returnClientResponse();
        }

        Account account = optionalAccount.get();
        account.setStatus(status.toUpperCase());
        accountsRepository.save(account);

        return ResponseBuilder.getInstance()
                .setHttpStatus(HttpStatus.OK)
                .setHttpResponseEntityResultCode(ResponseCode.SUCCESS)
                .addHttpResponseEntityData("account", account)
                .returnClientResponse();
    }

    @Operation(
        summary = "Update account balance",
        description = "Updates the balance of an existing account",
        responses = {
            @ApiResponse(responseCode = "200", description = "Account balance updated successfully",
                content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = Account.class))),
            @ApiResponse(responseCode = "404", description = "Account not found", content = @Content)
        }
    )
    @PutMapping("/{id}/balance")
    public ResponseEntity<?> updateBalance(
            @Parameter(description = "UUID of the account", required = true)
            @PathVariable UUID id,
            @Parameter(description = "New balance value", example = "5000.00", required = true)
            @RequestParam BigDecimal balance) {

        Optional<Account> optionalAccount = accountsRepository.findById(id);
        if (optionalAccount.isEmpty()) {
            return ResponseBuilder.getInstance()
                    .setHttpStatus(HttpStatus.NOT_FOUND)
                    .setHttpResponseEntityResultCode(ResponseCode.NOT_FOUND)
                    .returnClientResponse();
        }

        Account account = optionalAccount.get();
        account.setBalance(balance);
        accountsRepository.save(account);

        return ResponseBuilder.getInstance()
                .setHttpStatus(HttpStatus.OK)
                .setHttpResponseEntityResultCode(ResponseCode.SUCCESS)
                .addHttpResponseEntityData("account", account)
                .returnClientResponse();
    }
}
