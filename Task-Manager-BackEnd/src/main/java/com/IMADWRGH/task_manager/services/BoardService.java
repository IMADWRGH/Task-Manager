package com.IMADWRGH.task_manager.services;

import com.IMADWRGH.task_manager.dto.board.BoardCreateRequestDTO;
import com.IMADWRGH.task_manager.dto.board.BoardResponseDTO;
import com.IMADWRGH.task_manager.dto.board.BoardSummaryDTO;
import com.IMADWRGH.task_manager.dto.board.BoardUpdateRequestDTO;
import com.IMADWRGH.task_manager.entities.Board;
import com.IMADWRGH.task_manager.entities.Label;
import com.IMADWRGH.task_manager.entities.Project;
import com.IMADWRGH.task_manager.entities.ProjectRole;
import com.IMADWRGH.task_manager.entities.Role;
import com.IMADWRGH.task_manager.entities.Swimlane;
import com.IMADWRGH.task_manager.entities.User;
import com.IMADWRGH.task_manager.exception.NotFoundException;
import com.IMADWRGH.task_manager.mapper.BoardMapper;
import com.IMADWRGH.task_manager.repository.BoardRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BoardService {

    private static final String[][] DEFAULT_LABELS = {
            {"To Do", "#9E9E9E"},
            {"Bug", "#F44336"},
            {"Feature", "#2196F3"},
            {"Enhancement", "#4CAF50"},
            {"Urgent", "#FF9800"}
    };

    private final BoardRepository boardRepo;
    private final BoardMapper boardMapper;
    private final ProjectService projectService;

    @Transactional(readOnly = true)
    public List<BoardSummaryDTO> getBoardsForUser(User user) {
        List<Board> boards = user.getRole() == Role.ADMIN
                ? boardRepo.findAllByOrderByIdDesc()
                : boardRepo.findAllByProject_Memberships_UserIdOrderByIdDesc(user.getId());
        return boards.stream().map(boardMapper::toSummary).toList();
    }

    @Transactional(readOnly = true)
    public List<BoardSummaryDTO> getBoardsForProject(Long projectId, User user) {
        projectService.requireProjectAccess(projectId, user);
        return boardRepo.findAllByProjectIdOrderByIdDesc(projectId).stream()
                .map(boardMapper::toSummary)
                .toList();
    }

    @Transactional
    public BoardResponseDTO createBoard(Long projectId, BoardCreateRequestDTO request, User user) {
        Project project = projectService.requireProjectAccess(projectId, user,
                ProjectRole.OWNER, ProjectRole.EDITOR);

        Board board = new Board();
        board.setName(request.getName());
        board.setProject(project);

        createDefaultSwimlanes(board);
        createDefaultLabels(board);

        return boardMapper.toResponse(boardRepo.save(board));
    }

    @Transactional(readOnly = true)
    public BoardResponseDTO getBoard(Long boardId, User user) {
        Board board = requireBoardAccess(boardId, user);
        return boardMapper.toResponse(board);
    }

    @Transactional
    public BoardSummaryDTO updateBoard(Long boardId, BoardUpdateRequestDTO request, User user) {
        Board board = requireBoardAccess(boardId, user, ProjectRole.OWNER);
        if (request.getName() != null && !request.getName().isBlank()) {
            board.setName(request.getName());
        }
        return boardMapper.toSummary(board);
    }

    @Transactional
    public void deleteBoard(Long boardId, User user) {
        Board board = requireBoardAccess(boardId, user, ProjectRole.OWNER);
        boardRepo.delete(board);
    }

    // ---------------------------------------------------------- authorization

    /**
     * Resolves a board the user may access and optionally enforces project roles.
     * Access is inherited from the board's project. Global ADMINs bypass the
     * project check. Non-members receive 404 (to avoid leaking board existence);
     * members lacking a required role get 403.
     */
    public Board requireBoardAccess(Long boardId, User user, ProjectRole... requiredRoles) {
        Board board = boardRepo.findById(boardId)
                .orElseThrow(() -> new NotFoundException("Board not found with id: " + boardId));
        projectService.requireProjectAccess(board.getProject().getId(), user, requiredRoles);
        return board;
    }

    public boolean isMemberOfBoardProject(Long userId, Long boardId) {
        Board board = boardRepo.findById(boardId)
                .orElseThrow(() -> new NotFoundException("Board not found with id: " + boardId));
        return projectService.isMember(userId, board.getProject().getId());
    }

    private void createDefaultSwimlanes(Board board) {
        String[] names = {"To Do", "In Progress", "Done"};
        for (int i = 0; i < names.length; i++) {
            Swimlane swimlane = new Swimlane();
            swimlane.setName(names[i]);
            swimlane.setPosition(i);
            board.addSwimlane(swimlane);
        }
    }

    private void createDefaultLabels(Board board) {
        for (String[] def : DEFAULT_LABELS) {
            Label label = new Label();
            label.setName(def[0]);
            label.setColor(def[1]);
            label.setBoard(board);
            board.getLabels().add(label);
        }
    }
}
