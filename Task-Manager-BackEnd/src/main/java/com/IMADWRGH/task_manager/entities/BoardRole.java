package com.IMADWRGH.task_manager.entities;

/**
 * Role of a user within a single board.
 * <ul>
 *     <li>{@code OWNER} — full control: rename/delete board, manage members.</li>
 *     <li>{@code EDITOR} — edit content: swimlanes, cards, labels.</li>
 *     <li>{@code VIEWER} — read-only access.</li>
 * </ul>
 */
public enum BoardRole {
    OWNER,
    EDITOR,
    VIEWER
}
