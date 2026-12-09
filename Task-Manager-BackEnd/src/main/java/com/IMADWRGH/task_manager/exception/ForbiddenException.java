package com.IMADWRGH.task_manager.exception;

/**
 * Thrown when the current user is a member of a resource but lacks the role
 * required to perform the operation (HTTP 403).
 */
public class ForbiddenException extends RuntimeException {

    public ForbiddenException(String message) {
        super(message);
    }
}
