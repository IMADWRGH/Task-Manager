package com.IMADWRGH.task_manager.controller;

import com.IMADWRGH.task_manager.dto.board.AddBoardMemberRequestDTO;
import com.IMADWRGH.task_manager.dto.board.BoardCreateRequestDTO;
import com.IMADWRGH.task_manager.dto.board.BoardMemberDTO;
import com.IMADWRGH.task_manager.dto.board.BoardResponseDTO;
import com.IMADWRGH.task_manager.dto.board.BoardSummaryDTO;
import com.IMADWRGH.task_manager.dto.board.BoardUpdateRequestDTO;
import com.IMADWRGH.task_manager.dto.board.UpdateBoardMemberRoleRequestDTO;
import com.IMADWRGH.task_manager.entities.User;
import com.IMADWRGH.task_manager.services.BoardService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/boards")
@RequiredArgsConstructor
public class BoardController {

    private final BoardService boardService;

    @GetMapping
    public List<BoardSummaryDTO> getBoards(@AuthenticationPrincipal User user) {
        return boardService.getBoardsForUser(user);
    }

    @PostMapping
    public ResponseEntity<BoardResponseDTO> createBoard(@Valid @RequestBody BoardCreateRequestDTO request,
                                                        @AuthenticationPrincipal User user) {
        return ResponseEntity.status(HttpStatus.CREATED).body(boardService.createBoard(request, user));
    }

    @GetMapping("/{id}")
    public BoardResponseDTO getBoard(@PathVariable Long id, @AuthenticationPrincipal User user) {
        return boardService.getBoard(id, user);
    }

    @PutMapping("/{id}")
    public BoardSummaryDTO updateBoard(@PathVariable Long id,
                                       @Valid @RequestBody BoardUpdateRequestDTO request,
                                       @AuthenticationPrincipal User user) {
        return boardService.updateBoard(id, request, user);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBoard(@PathVariable Long id, @AuthenticationPrincipal User user) {
        boardService.deleteBoard(id, user);
        return ResponseEntity.noContent().build();
    }

    // ---------------------------------------------------------------- members

    @GetMapping("/{id}/members")
    public List<BoardMemberDTO> getMembers(@PathVariable Long id, @AuthenticationPrincipal User user) {
        return boardService.getMembers(id, user);
    }

    @PostMapping("/{id}/members")
    public ResponseEntity<BoardMemberDTO> addMember(@PathVariable Long id,
                                                    @Valid @RequestBody AddBoardMemberRequestDTO request,
                                                    @AuthenticationPrincipal User user) {
        return ResponseEntity.status(HttpStatus.CREATED).body(boardService.addMember(id, request, user));
    }

    @PutMapping("/{id}/members/{userId}")
    public BoardMemberDTO updateMemberRole(@PathVariable Long id,
                                           @PathVariable Long userId,
                                           @Valid @RequestBody UpdateBoardMemberRoleRequestDTO request,
                                           @AuthenticationPrincipal User user) {
        return boardService.updateMemberRole(id, userId, request, user);
    }

    @DeleteMapping("/{id}/members/{userId}")
    public ResponseEntity<Void> removeMember(@PathVariable Long id,
                                             @PathVariable Long userId,
                                             @AuthenticationPrincipal User user) {
        boardService.removeMember(id, userId, user);
        return ResponseEntity.noContent().build();
    }
}
