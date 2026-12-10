package com.IMADWRGH.task_manager.services;

import com.IMADWRGH.task_manager.dto.board.AddBoardMemberRequestDTO;
import com.IMADWRGH.task_manager.dto.board.BoardCreateRequestDTO;
import com.IMADWRGH.task_manager.dto.board.BoardMemberDTO;
import com.IMADWRGH.task_manager.dto.board.BoardResponseDTO;
import com.IMADWRGH.task_manager.dto.board.BoardSummaryDTO;
import com.IMADWRGH.task_manager.dto.board.BoardUpdateRequestDTO;
import com.IMADWRGH.task_manager.dto.board.UpdateBoardMemberRoleRequestDTO;
import com.IMADWRGH.task_manager.entities.Board;
import com.IMADWRGH.task_manager.entities.BoardMembership;
import com.IMADWRGH.task_manager.entities.BoardRole;
import com.IMADWRGH.task_manager.entities.Label;
import com.IMADWRGH.task_manager.entities.Role;
import com.IMADWRGH.task_manager.entities.Swimlane;
import com.IMADWRGH.task_manager.entities.User;
import com.IMADWRGH.task_manager.exception.ConflictException;
import com.IMADWRGH.task_manager.exception.ForbiddenException;
import com.IMADWRGH.task_manager.exception.NotFoundException;
import com.IMADWRGH.task_manager.mapper.BoardMapper;
import com.IMADWRGH.task_manager.repository.BoardMembershipRepository;
import com.IMADWRGH.task_manager.repository.BoardRepository;
import com.IMADWRGH.task_manager.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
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
    private final BoardMembershipRepository membershipRepo;
    private final UserRepository userRepo;
    private final BoardMapper boardMapper;

    @Transactional(readOnly = true)
    public List<BoardSummaryDTO> getBoardsForUser(User user) {
        return boardRepo.findAllByMemberships_UserIdOrderByIdDesc(user.getId())
                .stream()
                .map(boardMapper::toSummary)
                .toList();
    }

    @Transactional
    public BoardResponseDTO createBoard(BoardCreateRequestDTO request, User owner) {
        User managedOwner = userRepo.findById(owner.getId())
                .orElseThrow(() -> new NotFoundException("User not found with id: " + owner.getId()));

        Board board = new Board();
        board.setName(request.getName());
        board.addMembership(newMembership(managedOwner, BoardRole.OWNER));

        if (request.getUserIds() != null) {
            for (Long userId : request.getUserIds()) {
                if (userId == null || userId.equals(managedOwner.getId())) {
                    continue;
                }
                User member = userRepo.findById(userId)
                        .orElseThrow(() -> new NotFoundException("User not found with id: " + userId));
                board.addMembership(newMembership(member, BoardRole.EDITOR));
            }
        }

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
        Board board = requireBoardAccess(boardId, user, BoardRole.OWNER);
        if (request.getName() != null && !request.getName().isBlank()) {
            board.setName(request.getName());
        }
        return boardMapper.toSummary(board);
    }

    @Transactional
    public void deleteBoard(Long boardId, User user) {
        Board board = requireBoardAccess(boardId, user, BoardRole.OWNER);
        boardRepo.delete(board);
    }

    // ---------------------------------------------------------------- members

    @Transactional(readOnly = true)
    public List<BoardMemberDTO> getMembers(Long boardId, User user) {
        requireBoardAccess(boardId, user);
        return membershipRepo.findAllByBoardIdOrderByIdAsc(boardId).stream()
                .map(boardMapper::toMember)
                .toList();
    }

    @Transactional
    public BoardMemberDTO addMember(Long boardId, AddBoardMemberRequestDTO request, User user) {
        Board board = requireBoardAccess(boardId, user, BoardRole.OWNER);
        User member = userRepo.findById(request.getUserId())
                .orElseThrow(() -> new NotFoundException("User not found with id: " + request.getUserId()));

        if (membershipRepo.existsByBoardIdAndUserId(boardId, member.getId())) {
            throw new ConflictException("User is already a member of this board");
        }

        BoardMembership membership = newMembership(member, request.getRole());
        board.addMembership(membership);
        boardRepo.save(board);
        return boardMapper.toMember(membership);
    }

    @Transactional
    public BoardMemberDTO updateMemberRole(Long boardId, Long userId,
                                           UpdateBoardMemberRoleRequestDTO request, User user) {
        requireBoardAccess(boardId, user, BoardRole.OWNER);
        BoardMembership membership = membershipRepo.findByBoardIdAndUserId(boardId, userId)
                .orElseThrow(() -> new NotFoundException("Member not found with id: " + userId));

        if (membership.getRole() == BoardRole.OWNER && request.getRole() != BoardRole.OWNER) {
            ensureNotLastOwner(boardId);
        }
        membership.setRole(request.getRole());
        return boardMapper.toMember(membership);
    }

    @Transactional
    public void removeMember(Long boardId, Long userId, User user) {
        requireBoardAccess(boardId, user, BoardRole.OWNER);
        BoardMembership membership = membershipRepo.findByBoardIdAndUserId(boardId, userId)
                .orElseThrow(() -> new NotFoundException("Member not found with id: " + userId));

        if (membership.getRole() == BoardRole.OWNER) {
            ensureNotLastOwner(boardId);
        }
        membershipRepo.delete(membership);
    }

    // ---------------------------------------------------------- authorization

    /**
     * Resolves a board the user may access and optionally enforces board roles.
     * Global ADMINs bypass membership and role checks. Non-members receive 404
     * (to avoid leaking board existence); members lacking a required role get 403.
     */
    public Board requireBoardAccess(Long boardId, User user, BoardRole... requiredRoles) {
        Board board = boardRepo.findById(boardId)
                .orElseThrow(() -> new NotFoundException("Board not found with id: " + boardId));

        if (user.getRole() == Role.ADMIN) {
            return board;
        }

        BoardMembership membership = membershipRepo.findByBoardIdAndUserId(boardId, user.getId())
                .orElseThrow(() -> new NotFoundException("Board not found with id: " + boardId));

        if (requiredRoles.length > 0 && !Arrays.asList(requiredRoles).contains(membership.getRole())) {
            throw new ForbiddenException("Insufficient board permissions");
        }
        return board;
    }

    public boolean isMemberOfBoard(Long userId, Long boardId) {
        return membershipRepo.existsByBoardIdAndUserId(boardId, userId);
    }

    private void ensureNotLastOwner(Long boardId) {
        if (membershipRepo.countByBoardIdAndRole(boardId, BoardRole.OWNER) <= 1) {
            throw new ConflictException("A board must have at least one owner");
        }
    }

    private BoardMembership newMembership(User user, BoardRole role) {
        BoardMembership membership = new BoardMembership();
        membership.setUser(user);
        membership.setRole(role);
        return membership;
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
