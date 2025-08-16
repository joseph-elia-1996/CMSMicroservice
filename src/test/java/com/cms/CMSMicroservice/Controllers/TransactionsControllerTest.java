package com.cms.CMSMicroservice.Controllers;

import com.cms.CMSMicroservice.controller.TransactionsController;
import com.cms.CMSMicroservice.model.Account;
import com.cms.CMSMicroservice.model.Card;
import com.cms.CMSMicroservice.model.Transaction;
import com.cms.CMSMicroservice.repository.AccountsRepository;
import com.cms.CMSMicroservice.repository.CardsRepository;
import com.cms.CMSMicroservice.repository.TransactionsRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.Date;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TransactionsControllerTest {

    @Mock
    private TransactionsRepository transactionsRepository;
    @Mock
    private AccountsRepository accountsRepository;
    @Mock
    private CardsRepository cardsRepository;

    @InjectMocks
    private TransactionsController transactionsController;

    private Account account;
    private Card card;
    private Transaction transaction;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);

        account = new Account();
        account.setId(UUID.randomUUID());
        account.setStatus("ACTIVE");
        account.setBalance(BigDecimal.valueOf(1000));

        card = new Card();
        card.setId(UUID.randomUUID());
        card.setStatus("ACTIVE");
        card.setExpiryDate(new Date(System.currentTimeMillis() + 100000));

        transaction = new Transaction();
        transaction.setTransactionType("D");
        transaction.setTransactionAmount(BigDecimal.valueOf(100));
        transaction.setAccount(account);
        transaction.setCard(card);
    }

    @Test
    void testCreateTransaction_Success() {
        when(cardsRepository.findById(card.getId())).thenReturn(Optional.of(card));
        when(accountsRepository.findById(account.getId())).thenReturn(Optional.of(account));
        when(transactionsRepository.save(any(Transaction.class))).thenReturn(transaction);
        when(accountsRepository.save(account)).thenReturn(account);

        ResponseEntity<?> response = transactionsController.createTransaction(transaction);

        assertEquals(200, response.getStatusCode().value());
        assertEquals(BigDecimal.valueOf(900), account.getBalance());
        verify(transactionsRepository, times(1)).save(transaction);
    }

    @Test
    void testCreateTransaction_CardInactive() {
        card.setStatus("INACTIVE");
        when(cardsRepository.findById(card.getId())).thenReturn(Optional.of(card));

        ResponseEntity<?> response = transactionsController.createTransaction(transaction);

        assertEquals(400, response.getStatusCode().value());
    }

    @Test
    void testCreateTransaction_InsufficientBalance() {
        transaction.setTransactionAmount(BigDecimal.valueOf(2000));
        when(cardsRepository.findById(card.getId())).thenReturn(Optional.of(card));
        when(accountsRepository.findById(account.getId())).thenReturn(Optional.of(account));

        ResponseEntity<?> response = transactionsController.createTransaction(transaction);

        assertEquals(400, response.getStatusCode().value());
    }
}

