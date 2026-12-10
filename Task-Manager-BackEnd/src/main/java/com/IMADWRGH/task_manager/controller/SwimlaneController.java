package com.IMADWRGH.task_manager.controller;

import com.IMADWRGH.task_manager.dto.swimlane.SwimlaneCreateRequestDTO;
import com.IMADWRGH.task_manager.dto.swimlane.SwimlaneReorderRequestDTO;
import com.IMADWRGH.task_manager.dto.swimlane.SwimlaneSummaryDTO;
import com.IMADWRGH.task_manager.dto.swimlane.SwimlaneUpdateRequestDTO;
import com.IMADWRGH.task_manager.entities.User;
import com.IMADWRGH.task_manager.services.SwimlaneService;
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
public class SwimlaneController {

    private final SwimlaneService swimlaneService;

    @PostMapping("/boards/{boardId}/swimlanes")
    public ResponseEntity<SwimlaneSummaryDTO> createSwimlane(@PathVariable Long boardId,
                                                             @Valid @RequestBody SwimlaneCreateRequestDTO request,
                                                             @AuthenticationPrincipal User user) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(swimlaneService.createSwimlane(boardId, request, user));
    }

    @PutMapping("/swimlanes/{id}")
    public SwimlaneSummaryDTO updateSwimlane(@PathVariable Long id,
                                             @Valid @RequestBody SwimlaneUpdateRequestDTO request,
                                             @AuthenticationPrincipal User user) {
        return swimlaneService.updateSwimlane(id, request, user);
    }

    @PatchMapping("/boards/{boardId}/swimlanes/reorder")
    public List<SwimlaneSummaryDTO> reorderSwimlanes(@PathVariable Long boardId,
                                                     @Valid @RequestBody SwimlaneReorderRequestDTO request,
                                                     @AuthenticationPrincipal User user) {
        return swimlaneService.reorderSwimlanes(boardId, request.getOrderedIds(), user);
    }

    @DeleteMapping("/swimlanes/{id}")
    public ResponseEntity<Void> deleteSwimlane(@PathVariable Long id, @AuthenticationPrincipal User user) {
        swimlaneService.deleteSwimlane(id, user);
        return ResponseEntity.noContent().build();
    }
}
