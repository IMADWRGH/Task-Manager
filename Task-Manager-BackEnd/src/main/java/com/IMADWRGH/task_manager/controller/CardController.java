package com.IMADWRGH.task_manager.controller;

import com.IMADWRGH.task_manager.dto.card.CardCreateRequestDTO;
import com.IMADWRGH.task_manager.dto.card.CardMoveRequestDTO;
import com.IMADWRGH.task_manager.dto.card.CardResponseDTO;
import com.IMADWRGH.task_manager.dto.card.CardSummaryDTO;
import com.IMADWRGH.task_manager.dto.card.CardUpdateRequestDTO;
import com.IMADWRGH.task_manager.entities.User;
import com.IMADWRGH.task_manager.services.CardService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CardController {

    private final CardService cardService;

    @GetMapping("/swimlanes/{swimlaneId}/cards")
    public List<CardSummaryDTO> getCards(@PathVariable Long swimlaneId,
                                         @AuthenticationPrincipal User user) {
        return cardService.getCardsOfSwimlane(swimlaneId, user);
    }

    @PostMapping("/swimlanes/{swimlaneId}/cards")
    public ResponseEntity<CardResponseDTO> createCard(@PathVariable Long swimlaneId,
                                                      @Valid @RequestBody CardCreateRequestDTO request,
                                                      @AuthenticationPrincipal User user) {
        return ResponseEntity.status(HttpStatus.CREATED).body(cardService.createCard(swimlaneId, request, user));
    }

    @PutMapping("/cards/{id}")
    public CardResponseDTO updateCard(@PathVariable Long id,
                                      @Valid @RequestBody CardUpdateRequestDTO request,
                                      @AuthenticationPrincipal User user) {
        return cardService.updateCard(id, request, user);
    }

    @PatchMapping("/cards/{id}/move")
    public CardResponseDTO moveCard(@PathVariable Long id,
                                    @Valid @RequestBody CardMoveRequestDTO request,
                                    @AuthenticationPrincipal User user) {
        return cardService.moveCard(id, request, user);
    }

    @DeleteMapping("/cards/{id}")
    public ResponseEntity<Void> deleteCard(@PathVariable Long id, @AuthenticationPrincipal User user) {
        cardService.deleteCard(id, user);
        return ResponseEntity.noContent().build();
    }
}
