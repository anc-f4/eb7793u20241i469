package com.coldchain.storage.platform.u20241i469.shared.application.result;

import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

/**
 * Represents an error that occurred in the application layer.
 * Designed to be easily mapped to HTTP responses and provide structured error information.
 *
 * @param code    a machine-readable error code (e.g., "RESOURCE_NOT_FOUND", "VALIDATION_ERROR")
 * @param message a human-readable error message
 * @param details optional additional context about the error
 */
@NullMarked
public record ApplicationError(
        String code,
        String message,
        @Nullable String details) {

    /**
     * Creates an {@link ApplicationError} with code and message only.
     *
     * @param code    machine-readable error code
     * @param message human-readable error message
     */
    public ApplicationError(String code, String message) {
        this(code, message, null);
    }

    /**
     * Validation error: input data is invalid or violates constraints (HTTP 400).
     *
     * @param fieldOrConcept the invalid field or concept
     * @param reason         the validation failure reason
     * @return validation error instance
     */
    public static ApplicationError validationError(String fieldOrConcept, String reason) {
        return new ApplicationError(
                "VALIDATION_ERROR",
                "Validation failed: %s".formatted(fieldOrConcept),
                reason);
    }

    /**
     * Not found error: the requested resource does not exist (HTTP 404).
     *
     * @param resourceType the type of resource
     * @param identifier   the missing resource identifier
     * @return not found error instance
     */
    public static ApplicationError notFound(String resourceType, String identifier) {
        return new ApplicationError(
                "%s_NOT_FOUND".formatted(resourceType.toUpperCase()),
                "%s not found: %s".formatted(resourceType, identifier),
                null);
    }

    /**
     * Business rule violation error: operation violates domain constraints (HTTP 422).
     *
     * @param rule   the rule identifier or name
     * @param reason explanation of the violation
     * @return business rule violation error instance
     */
    public static ApplicationError businessRuleViolation(String rule, String reason) {
        return new ApplicationError(
                "BUSINESS_RULE_VIOLATION",
                "Business rule violation: %s".formatted(rule),
                reason);
    }

    /**
     * Conflict error: operation cannot be completed due to conflicting state (HTTP 409).
     *
     * @param resource the conflicting resource name
     * @param reason   explanation of the conflict
     * @return conflict error instance
     */
    public static ApplicationError conflict(String resource, String reason) {
        return new ApplicationError(
                "%s_CONFLICT".formatted(resource.toUpperCase()),
                "Conflict with %s".formatted(resource),
                reason);
    }

    /**
     * Concurrency conflict error: optimistic locking or concurrent update failure (HTTP 409).
     *
     * @param resource the resource experiencing concurrency conflict
     * @param reason   explanation of the concurrency conflict
     * @return concurrency conflict error instance
     */
    public static ApplicationError concurrencyConflict(String resource, String reason) {
        return new ApplicationError(
                "CONCURRENCY_CONFLICT",
                "Concurrency conflict with %s".formatted(resource),
                reason);
    }

    /**
     * Unexpected error: something went wrong that should not have happened (HTTP 500).
     *
     * @param context execution context where the error occurred
     * @param reason  error detail
     * @return unexpected error instance
     */
    public static ApplicationError unexpected(String context, String reason) {
        return new ApplicationError(
                "UNEXPECTED_ERROR",
                "Unexpected error in %s".formatted(context),
                reason);
    }
}
