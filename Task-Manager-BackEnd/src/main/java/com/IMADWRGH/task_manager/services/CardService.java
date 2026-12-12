package com.IMADWRGH.task_manager.services;

import com.IMADWRGH.task_manager.dto.card.CardCreateRequestDTO;
import com.IMADWRGH.task_manager.dto.card.CardMoveRequestDTO;
import com.IMADWRGH.task_manager.dto.card.CardResponseDTO;
import com.IMADWRGH.task_manager.dto.card.CardSummaryDTO;
import com.IMADWRGH.task_manager.dto.card.CardUpdateRequestDTO;
import com.IMADWRGH.task_manager.entities.ProjectRole;
import com.IMADWRGH.task_manager.entities.Card;
import com.IMADWRGH.task_manager.entities.Label;
import com.IMADWRGH.task_manager.entities.Swimlane;
import com.IMADWRGH.task_manager.entities.User;
import com.IMADWRGH.task_manager.exception.NotFoundException;
import com.IMADWRGH.task_manager.mapper.CardMapper;
import com.IMADWRGH.task_manager.repository.CardRepository;
import com.IMADWRGH.task_manager.repository.LabelRepository;
import com.IMADWRGH.task_manager.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CardService {

    private static final ProjectRole[] EDITORS = {ProjectRole.OWNER, ProjectRole.EDITOR};

    private final CardRepository cardRepo;
    private final CardMapper cardMapper;
    private final SwimlaneService swimlaneService;
    private final BoardService boardService;
    private final LabelRepository labelRepo;
    private final UserRepository userRepo;

    @Transactional(readOnly = true)
    public List<CardSummaryDTO> getCardsOfSwimlane(Long swimlaneId, User user) {
        swimlaneService.getAccessibleSwimlane(swimlaneId, user);
        return cardRepo.findAllBySwimlaneIdOrderByPositionAsc(swimlaneId).stream()
                .map(cardMapper::toSummary)
                .toList();
    }

    @Transactional
    public CardResponseDTO createCard(Long swimlaneId, CardCreateRequestDTO request, User currentUser) {
        Swimlane swimlane = swimlaneService.getAccessibleSwimlane(swimlaneId, currentUser, EDITORS);

        Card card = new Card();
        card.setName(request.getName());
        card.setContent(request.getContent());
        card.setDueDate(request.getDueDate());
        card.setPosition((int) cardRepo.countBySwimlaneId(swimlaneId));
        card.setSwimlane(swimlane);
        applyAssignee(card, request.getAssigneeId(), swimlane);
        applyLabels(card, request.getLabelIds(), swimlane.getBoard().getId());

        return cardMapper.toResponse(cardRepo.save(card));
    }

    @Transactional
    public CardResponseDTO updateCard(Long cardId, CardUpdateRequestDTO request, User currentUser) {
        Card card = getAccessibleCard(cardId, currentUser, EDITORS);

        if (request.getName() != null && !request.getName().isBlank()) {
            card.setName(request.getName());
        }
        if (request.getContent() != null) {
            card.setContent(request.getContent());
        }
        if (request.getDueDate() != null) {
            card.setDueDate(request.getDueDate());
        }
        Long boardId = card.getSwimlane().getBoard().getId();
        if (request.getAssigneeId() != null) {
            applyAssignee(card, request.getAssigneeId(), card.getSwimlane());
        }
        if (request.getLabelIds() != null) {
            applyLabels(card, request.getLabelIds(), boardId);
        }
        return cardMapper.toResponse(card);
    }

    @Transactional
    public CardResponseDTO moveCard(Long cardId, CardMoveRequestDTO request, User currentUser) {
        Card card = getAccessibleCard(cardId, currentUser, EDITORS);
        Swimlane source = card.getSwimlane();
        Swimlane target = swimlaneService.getAccessibleSwimlane(request.getSwimlaneId(), currentUser, EDITORS);

        if (!source.getBoard().getId().equals(target.getBoard().getId())) {
            throw new IllegalArgumentException("Cards can only be moved within the same board");
        }

        boolean sameSwimlane = source.getId().equals(target.getId());

        int removedFrom = card.getPosition();
        cardRepo.shiftLeftAfter(source.getId(), removedFrom);

        long targetSize = cardRepo.countBySwimlaneId(target.getId());
        if (sameSwimlane) {
            targetSize = Math.max(targetSize - 1, 0);
        }
        int index = Math.min(Math.max(request.getIndex(), 0), (int) targetSize);
        cardRepo.shiftRightFrom(target.getId(), index);

        card.setSwimlane(target);
        card.setPosition(index);
        cardRepo.save(card);
        return cardMapper.toResponse(card);
    }

    @Transactional
    public void deleteCard(Long cardId, User currentUser) {
        Card card = getAccessibleCard(cardId, currentUser, EDITORS);
        cardRepo.shiftLeftAfter(card.getSwimlane().getId(), card.getPosition());
        cardRepo.delete(card);
    }

    private void applyAssignee(Card card, Long assigneeId, Swimlane swimlane) {
        if (assigneeId == null) {
            card.setAssignee(null);
            return;
        }
        Long boardId = swimlane.getBoard().getId();
        User assignee = userRepo.findById(assigneeId)
                .orElseThrow(() -> new NotFoundException("Assignee not found with id: " + assigneeId));
        if (!boardService.isMemberOfBoardProject(assignee.getId(), boardId)) {
            throw new NotFoundException("Assignee is not a member of this board");
        }
        card.setAssignee(assignee);
    }

    private void applyLabels(Card card, List<Long> labelIds, Long boardId) {
        card.getLabels().clear();
        if (labelIds == null || labelIds.isEmpty()) {
            return;
        }
        for (Long labelId : labelIds) {
            Label label = labelRepo.findById(labelId)
                    .orElseThrow(() -> new NotFoundException("Label not found with id: " + labelId));
            if (!label.getBoard().getId().equals(boardId)) {
                throw new NotFoundException("Label not found with id: " + labelId);
            }
            card.getLabels().add(label);
        }
    }

    private Card getAccessibleCard(Long cardId, User user, ProjectRole... requiredRoles) {
        Card card = cardRepo.findById(cardId)
                .orElseThrow(() -> new NotFoundException("Card not found with id: " + cardId));
        swimlaneService.getAccessibleSwimlane(card.getSwimlane().getId(), user, requiredRoles);
        return card;
    }
}
