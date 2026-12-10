package com.IMADWRGH.task_manager.repository;

import com.IMADWRGH.task_manager.entities.BoardMembership;
import com.IMADWRGH.task_manager.entities.BoardRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BoardMembershipRepository extends JpaRepository<BoardMembership, Long> {

    Optional<BoardMembership> findByBoardIdAndUserId(Long boardId, Long userId);

    boolean existsByBoardIdAndUserId(Long boardId, Long userId);

    List<BoardMembership> findAllByBoardIdOrderByIdAsc(Long boardId);

    long countByBoardIdAndRole(Long boardId, BoardRole role);
}
