package com.IMADWRGH.task_manager.repository;

import com.IMADWRGH.task_manager.entities.Swimlane;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SwimlaneRepository extends JpaRepository<Swimlane, Long> {

    List<Swimlane> findAllByBoardIdOrderByPositionAsc(Long boardId);

    long countByBoardId(Long boardId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            UPDATE Swimlane s SET s.position = s.position + 1
            WHERE s.board.id = :boardId AND s.position >= :from AND s.id <> :excludeSwimlaneId
            """)
    int shiftRightFrom(@Param("boardId") Long boardId,
                       @Param("from") int from,
                       @Param("excludeSwimlaneId") Long excludeSwimlaneId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            UPDATE Swimlane s SET s.position = s.position - 1
            WHERE s.board.id = :boardId AND s.position > :from
            """)
    int shiftLeftAfter(@Param("boardId") Long boardId, @Param("from") int from);
}
