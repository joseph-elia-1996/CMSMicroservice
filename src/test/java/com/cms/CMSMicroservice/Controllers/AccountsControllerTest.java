package com.cms.CMSMicroservice.Controllers;

import com.cms.CMSMicroservice.controller.AccountsController;
import com.cms.CMSMicroservice.model.Account;
import com.cms.CMSMicroservice.repository.AccountsRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AccountsControllerTest {

    @Mock
    private AccountsRepository accountsRepository;

    @InjectMocks
    private AccountsController accountsController;

    private Account account;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
        account = new Account();
        account.setId(UUID.randomUUID());
        account.setBalance(BigDecimal.valueOf(100));
        account.setStatus("ACTIVE");
    }

    @Test
    void testCreateAccount() {
        when(accountsRepository.save(any(Account.class))).thenReturn(account);

        ResponseEntity<?> response = accountsController.createAccount(new Account());

        assertEquals(200, response.getStatusCode().value());
        verify(accountsRepository, times(1)).save(any(Account.class));
    }

    @Test
    void testGetAccountDetails_Found() {
        when(accountsRepository.findById(account.getId())).thenReturn(Optional.of(account));

        ResponseEntity<?> response = accountsController.getAccountDetails(account.getId());

        assertEquals(200, response.getStatusCode().value());
    }

    @Test
    void testGetAccountDetails_NotFound() {
        UUID randomId = UUID.randomUUID();
        when(accountsRepository.findById(randomId)).thenReturn(Optional.empty());

        ResponseEntity<?> response = accountsController.getAccountDetails(randomId);

        assertEquals(404, response.getStatusCode().value());
    }

    @Test
    void testUpdateStatus() {
        when(accountsRepository.findById(account.getId())).thenReturn(Optional.of(account));
        when(accountsRepository.save(account)).thenReturn(account);

        ResponseEntity<?> response = accountsController.updateStatus(account.getId(), "inactive");

        assertEquals(200, response.getStatusCode().value());
        assertEquals("INACTIVE", account.getStatus());
    }

    @Test
    void testUpdateBalance() {
        when(accountsRepository.findById(account.getId())).thenReturn(Optional.of(account));
        when(accountsRepository.save(account)).thenReturn(account);

        ResponseEntity<?> response = accountsController.updateBalance(account.getId(), BigDecimal.valueOf(500));

        assertEquals(200, response.getStatusCode().value());
        assertEquals(BigDecimal.valueOf(500), account.getBalance());
    }
}

