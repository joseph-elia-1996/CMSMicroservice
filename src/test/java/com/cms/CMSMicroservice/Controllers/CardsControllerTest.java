package com.cms.CMSMicroservice.Controllers;

import com.cms.CMSMicroservice.controller.CardsController;
import com.cms.CMSMicroservice.helperModel.Methods;
import com.cms.CMSMicroservice.model.Card;
import com.cms.CMSMicroservice.repository.CardsRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CardsControllerTest {

    @Mock
    private CardsRepository cardsRepository;

    @InjectMocks
    private CardsController cardsController;

    private Card card;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
        card = new Card();
        card.setId(UUID.randomUUID());
        card.setCardNumber("1234567890123456");
        card.setStatus("INACTIVE");
    }

    @Test
    void testCreateCard() {
        when(cardsRepository.save(any(Card.class))).thenReturn(card);

        ResponseEntity<?> response = cardsController.createCard(card);

        assertEquals(200, response.getStatusCode().value());
        verify(cardsRepository, times(1)).save(card);
        assertEquals(Methods.maskCardNumber(card.getCardNumber()), card.getCardNumber());
    }

    @Test
    void testActivateCard() {
        card.setStatus("INACTIVE");
        when(cardsRepository.findById(card.getId())).thenReturn(Optional.of(card));
        when(cardsRepository.save(card)).thenReturn(card);

        ResponseEntity<?> response = cardsController.activateCard(card.getId());

        assertEquals(200, response.getStatusCode().value());
        assertEquals("ACTIVE", card.getStatus());
    }

    @Test
    void testDeactivateCard() {
        card.setStatus("ACTIVE");
        when(cardsRepository.findById(card.getId())).thenReturn(Optional.of(card));
        when(cardsRepository.save(card)).thenReturn(card);

        ResponseEntity<?> response = cardsController.deactivateCard(card.getId());

        assertEquals(200, response.getStatusCode().value());
        assertEquals("INACTIVE", card.getStatus());
    }

    @Test
    void testGetCardDetails_NotFound() {
        UUID randomId = UUID.randomUUID();
        when(cardsRepository.findById(randomId)).thenReturn(Optional.empty());

        ResponseEntity<?> response = cardsController.getCardDetails(randomId);

        assertEquals(404, response.getStatusCode().value());
    }
}

