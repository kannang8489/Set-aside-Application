package com.darts.metadata.exception;

import com.darts.metadata.constants.ErrorCodes;

/**
 * Thrown when a requested entity cannot be found in the data store.
 *
 * <p>Maps to HTTP 404 Not Found.
 *
 * <p>Usage example:
 * <pre>{@code
 *   Application app = repository.findById(id)
 *       .orElseThrow(() -> new ResourceNotFoundException("Application", id));
 * }</pre>
 */
public class ResourceNotFoundException extends ApplicationException {

    private static final long serialVersionUID = 1L;

    /** The type of resource that was not found (e.g. "Application"). */
    private final String resourceType;

    /** The identifier that was looked up. */
    private final Object resourceId;

    /**
     * Creates a {@code ResourceNotFoundException} for a specific resource type
     * and identifier.
     *
     * @param resourceType descriptive name of the entity type (e.g. "Application")
     * @param resourceId   the ID or key that was searched for
     */
    public ResourceNotFoundException(String resourceType, Object resourceId) {
        super(
            String.format("%s with id '%s' was not found.", resourceType, resourceId),
            ErrorCodes.RESOURCE_NOT_FOUND,
            404
        );
        this.resourceType = resourceType;
        this.resourceId = resourceId;
    }

    /**
     * Creates a {@code ResourceNotFoundException} with a fully custom message.
     *
     * @param message human-readable description
     */
    public ResourceNotFoundException(String message) {
        super(message, ErrorCodes.RESOURCE_NOT_FOUND, 404);
        this.resourceType = null;
        this.resourceId = null;
    }

    /**
     * Returns the type of resource that was not found.
     *
     * @return resource type string, or {@code null} if not specified
     */
    public String getResourceType() {
        return resourceType;
    }

    /**
     * Returns the identifier that was searched for.
     *
     * @return resource identifier, or {@code null} if not specified
     */
    public Object getResourceId() {
        return resourceId;
    }
}
