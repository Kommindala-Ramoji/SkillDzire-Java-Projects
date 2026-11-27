package com.skilldezire.ems.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Exception thrown when a requested domain entity cannot be located.
 */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class ResourceNotFoundException extends RuntimeException {

    /**
     * Constructs an exception with a custom descriptive message.
     *
     * @param message detail explanation of the missing resource
     */
    public ResourceNotFoundException(String message) {
        super(message);
    }

    /**
     * Constructs an exception formatted from resource metadata.
     *
     * @param resourceName logical entity name (e.g., "Employee")
     * @param fieldName    lookup attribute name (e.g., "id")
     * @param fieldValue   lookup value that was not found
     */
    public ResourceNotFoundException(String resourceName, String fieldName, Object fieldValue) {
        super(String.format("%s not found with %s: '%s'", resourceName, fieldName, fieldValue));
    }
}
