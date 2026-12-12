package com.IMADWRGH.task_manager.services;

import com.IMADWRGH.task_manager.dto.swimlane.SwimlaneCreateRequestDTO;
import com.IMADWRGH.task_manager.dto.swimlane.SwimlaneSummaryDTO;
import com.IMADWRGH.task_manager.dto.swimlane.SwimlaneUpdateRequestDTO;
import com.IMADWRGH.task_manager.entities.Board;
import com.IMADWRGH.task_manager.entities.ProjectRole;
import com.IMADWRGH.task_manager.entities.Swimlane;
import com.IMADWRGH.task_manager.entities.User;
import com.IMADWRGH.task_manager.exception.NotFoundException;
import com.IMADWRGH.task_manager.mapper.SwimlaneMapper;
import com.IMADWRGH.task_manager.repository.SwimlaneRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SwimlaneService {

    private final SwimlaneRepository swimlaneRepo;
    private final SwimlaneMapper swimlaneMapper;
    private final BoardService boardService;

    @Transactional(readOnly = true)
    public List<Swimlane> getSwimlanesOfBoard(Long boardId, User user) {
        boardService.requireBoardAccess(boardId, user);
        return swimlaneRepo.findAllByBoardIdOrderByPositionAsc(boardId);
    }

    @Transactional
    public SwimlaneSummaryDTO createSwimlane(Long boardId, SwimlaneCreateRequestDTO request, User user) {
        Board board = boardService.requireBoardAccess(boardId, user, ProjectRole.OWNER, ProjectRole.EDITOR);

        Swimlane swimlane = new Swimlane();
        swimlane.setName(request.getName());
        swimlane.setBoard(board);
        swimlane.setPosition((int) swimlaneRepo.countByBoardId(boardId));

        return swimlaneMapper.toSummary(swimlaneRepo.save(swimlane));
    }

    @Transactional
    public SwimlaneSummaryDTO updateSwimlane(Long swimlaneId, SwimlaneUpdateRequestDTO request, User user) {
        Swimlane swimlane = getAccessibleSwimlane(swimlaneId, user, ProjectRole.OWNER, ProjectRole.EDITOR);
        if (request.getName() != null && !request.getName().isBlank()) {
            swimlane.setName(request.getName());
        }
        if (request.getOrder() != null) {
            swimlane.setPosition(request.getOrder());
        }
        return swimlaneMapper.toSummary(swimlane);
    }

    @Transactional
    public List<SwimlaneSummaryDTO> reorderSwimlanes(Long boardId, List<Long> orderedIds, User user) {
        List<Swimlane> swimlanes = getSwimlanesOfBoard(boardId, user);
        boardService.requireBoardAccess(boardId, user, ProjectRole.OWNER, ProjectRole.EDITOR);

        if (swimlanes.size() != orderedIds.size()
                || swimlanes.stream().anyMatch(s -> !orderedIds.contains(s.getId()))) {
            throw new IllegalArgumentException("orderedIds must contain exactly the IDs of all swimlanes of the board");
        }

        for (Swimlane swimlane : swimlanes) {
            swimlane.setPosition(orderedIds.indexOf(swimlane.getId()));
        }
        return swimlanes.stream().map(swimlaneMapper::toSummary).toList();
    }

    @Transactional
    public void deleteSwimlane(Long swimlaneId, User user) {
        Swimlane swimlane = getAccessibleSwimlane(swimlaneId, user, ProjectRole.OWNER, ProjectRole.EDITOR);
        swimlaneRepo.delete(swimlane);
    }

    /**
     * Loads a swimlane and verifies the user can access its board with one of the
     * given roles (empty array = any member).
     */
    public Swimlane getAccessibleSwimlane(Long swimlaneId, User user, ProjectRole... requiredRoles) {
        Swimlane swimlane = swimlaneRepo.findById(swimlaneId)
                .orElseThrow(() -> new NotFoundException("Swimlane not found with id: " + swimlaneId));
        boardService.requireBoardAccess(swimlane.getBoard().getId(), user, requiredRoles);
        return swimlane;
    }
}
