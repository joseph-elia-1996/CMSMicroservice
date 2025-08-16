package com.cms.CMSMicroservice.controller;

import com.cms.CMSMicroservice.helperModel.Methods;
import com.cms.CMSMicroservice.model.Card;
import com.cms.CMSMicroservice.model.ResponseBuilder;
import com.cms.CMSMicroservice.model.ResponseCode;
import com.cms.CMSMicroservice.repository.CardsRepository;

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

import java.util.Optional;
import java.util.UUID;

@Tag(name = "Cards", description = "Operations related to card management")
@RestController
@RequestMapping("/cards")
public class CardsController {

    @Autowired
    private CardsRepository cardsRepository;

    @Operation(
        summary = "Create a new card",
        description = "Creates a new card. Status defaults to INACTIVE. Card number will be masked in the response.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Card successfully created",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = Card.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input", content = @Content)
        }
    )
    @PostMapping("/create")
    public ResponseEntity<?> createCard(
            @Parameter(description = "Card object to create", required = true)
            @RequestBody Card card) {

        card.setStatus("INACTIVE");
        Card savedCard = cardsRepository.save(card);
        savedCard.setCardNumber(Methods.maskCardNumber(savedCard.getCardNumber()));

        return ResponseBuilder.getInstance()
                .setHttpStatus(HttpStatus.OK)
                .setHttpResponseEntityResultCode(ResponseCode.SUCCESS)
                .addHttpResponseEntityData("card", savedCard)
                .returnClientResponse();
    }

    @Operation(
        summary = "Activate a card",
        description = "Activates a card by ID and returns the masked card details.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Card activated successfully",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = Card.class))),
            @ApiResponse(responseCode = "404", description = "Card not found", content = @Content)
        }
    )
    @PutMapping("/{id}/activate")
    public ResponseEntity<?> activateCard(
            @Parameter(description = "UUID of the card to activate", required = true)
            @PathVariable UUID id) {

        Optional<Card> optionalCard = cardsRepository.findById(id);
        if (optionalCard.isEmpty()) {
            return ResponseBuilder.getInstance()
                    .setHttpStatus(HttpStatus.NOT_FOUND)
                    .setHttpResponseEntityResultCode(ResponseCode.NOT_FOUND)
                    .returnClientResponse();
        }

        Card card = optionalCard.get();
        card.setStatus("ACTIVE");
        cardsRepository.save(card);
        card.setCardNumber(Methods.maskCardNumber(card.getCardNumber()));

        return ResponseBuilder.getInstance()
                .setHttpStatus(HttpStatus.OK)
                .setHttpResponseEntityResultCode(ResponseCode.SUCCESS)
                .addHttpResponseEntityData("card", card)
                .returnClientResponse();
    }

    @Operation(
        summary = "Deactivate a card",
        description = "Deactivates a card by ID and returns the masked card details.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Card deactivated successfully",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = Card.class))),
            @ApiResponse(responseCode = "404", description = "Card not found", content = @Content)
        }
    )
    @PutMapping("/{id}/deactivate")
    public ResponseEntity<?> deactivateCard(
            @Parameter(description = "UUID of the card to deactivate", required = true)
            @PathVariable UUID id) {

        Optional<Card> optionalCard = cardsRepository.findById(id);
        if (optionalCard.isEmpty()) {
            return ResponseBuilder.getInstance()
                    .setHttpStatus(HttpStatus.NOT_FOUND)
                    .setHttpResponseEntityResultCode(ResponseCode.NOT_FOUND)
                    .returnClientResponse();
        }

        Card card = optionalCard.get();
        card.setStatus("INACTIVE");
        cardsRepository.save(card);
        card.setCardNumber(Methods.maskCardNumber(card.getCardNumber()));

        return ResponseBuilder.getInstance()
                .setHttpStatus(HttpStatus.OK)
                .setHttpResponseEntityResultCode(ResponseCode.SUCCESS)
                .addHttpResponseEntityData("card", card)
                .returnClientResponse();
    }

    @Operation(
        summary = "Get card details",
        description = "Fetches card details by ID with masked card number.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Card found",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = Card.class))),
            @ApiResponse(responseCode = "404", description = "Card not found", content = @Content)
        }
    )
    @GetMapping("/{id}")
    public ResponseEntity<?> getCardDetails(
            @Parameter(description = "UUID of the card", required = true)
            @PathVariable UUID id) {

        Optional<Card> optionalCard = cardsRepository.findById(id);
        if (optionalCard.isEmpty()) {
            return ResponseBuilder.getInstance()
                    .setHttpStatus(HttpStatus.NOT_FOUND)
                    .setHttpResponseEntityResultCode(ResponseCode.NOT_FOUND)
                    .returnClientResponse();
        }

        Card card = optionalCard.get();
        card.setCardNumber(Methods.maskCardNumber(card.getCardNumber()));

        return ResponseBuilder.getInstance()
                .setHttpStatus(HttpStatus.OK)
                .setHttpResponseEntityResultCode(ResponseCode.SUCCESS)
                .addHttpResponseEntityData("card", card)
                .returnClientResponse();
    }
}
