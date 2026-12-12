package com.IMADWRGH.task_manager.services;

import com.IMADWRGH.task_manager.dto.label.LabelCreateRequestDTO;
import com.IMADWRGH.task_manager.dto.label.LabelResponseDTO;
import com.IMADWRGH.task_manager.entities.Board;
import com.IMADWRGH.task_manager.entities.ProjectRole;
import com.IMADWRGH.task_manager.entities.Label;
import com.IMADWRGH.task_manager.entities.User;
import com.IMADWRGH.task_manager.exception.NotFoundException;
import com.IMADWRGH.task_manager.mapper.LabelMapper;
import com.IMADWRGH.task_manager.repository.LabelRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LabelService {

    private static final ProjectRole[] EDITORS = {ProjectRole.OWNER, ProjectRole.EDITOR};

    private final LabelRepository labelRepo;
    private final LabelMapper labelMapper;
    private final BoardService boardService;

    @Transactional(readOnly = true)
    public List<LabelResponseDTO> getLabels(Long boardId, User user) {
        boardService.requireBoardAccess(boardId, user);
        return labelRepo.findAllByBoardIdOrderByNameAsc(boardId).stream()
                .map(labelMapper::toResponse)
                .toList();
    }

    @Transactional
    public LabelResponseDTO createLabel(Long boardId, LabelCreateRequestDTO request, User user) {
        Board board = boardService.requireBoardAccess(boardId, user, EDITORS);
        Label label = new Label();
        label.setName(request.getName());
        label.setColor(request.getColor());
        label.setBoard(board);
        return labelMapper.toResponse(labelRepo.save(label));
    }

    @Transactional
    public LabelResponseDTO updateLabel(Long labelId, LabelCreateRequestDTO request, User user) {
        Label label = getAccessibleLabel(labelId, user, EDITORS);
        label.setName(request.getName());
        label.setColor(request.getColor());
        return labelMapper.toResponse(label);
    }

    @Transactional
    public void deleteLabel(Long labelId, User user) {
        Label label = getAccessibleLabel(labelId, user, EDITORS);
        labelRepo.delete(label);
    }

    private Label getAccessibleLabel(Long labelId, User user, ProjectRole... requiredRoles) {
        Label label = labelRepo.findById(labelId)
                .orElseThrow(() -> new NotFoundException("Label not found with id: " + labelId));
        boardService.requireBoardAccess(label.getBoard().getId(), user, requiredRoles);
        return label;
    }
}
