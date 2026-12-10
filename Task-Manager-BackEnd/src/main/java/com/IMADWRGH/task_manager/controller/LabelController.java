package com.IMADWRGH.task_manager.controller;

import com.IMADWRGH.task_manager.dto.label.LabelCreateRequestDTO;
import com.IMADWRGH.task_manager.dto.label.LabelResponseDTO;
import com.IMADWRGH.task_manager.entities.User;
import com.IMADWRGH.task_manager.services.LabelService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/boards/{boardId}/labels")
@RequiredArgsConstructor
public class LabelController {

    private final LabelService labelService;

    @GetMapping
    public List<LabelResponseDTO> getLabels(@PathVariable Long boardId, @AuthenticationPrincipal User user) {
        return labelService.getLabels(boardId, user);
    }

    @PostMapping
    public ResponseEntity<LabelResponseDTO> createLabel(@PathVariable Long boardId,
                                                        @Valid @RequestBody LabelCreateRequestDTO request,
                                                        @AuthenticationPrincipal User user) {
        return ResponseEntity.status(HttpStatus.CREATED).body(labelService.createLabel(boardId, request, user));
    }

    @PutMapping("/{labelId}")
    public LabelResponseDTO updateLabel(@PathVariable Long boardId,
                                        @PathVariable Long labelId,
                                        @Valid @RequestBody LabelCreateRequestDTO request,
                                        @AuthenticationPrincipal User user) {
        return labelService.updateLabel(labelId, request, user);
    }

    @DeleteMapping("/{labelId}")
    public ResponseEntity<Void> deleteLabel(@PathVariable Long boardId,
                                            @PathVariable Long labelId,
                                            @AuthenticationPrincipal User user) {
        labelService.deleteLabel(labelId, user);
        return ResponseEntity.noContent().build();
    }
}
