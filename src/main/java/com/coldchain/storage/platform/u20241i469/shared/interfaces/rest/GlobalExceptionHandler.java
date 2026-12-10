package com.coldchain.storage.platform.u20241i469.shared.interfaces.rest;

import com.coldchain.storage.platform.u20241i469.shared.application.result.ApplicationError;
import com.coldchain.storage.platform.u20241i469.shared.interfaces.rest.transform.ProblemDetailFromApplicationErrorAssembler;
import jakarta.validation.ConstraintViolationException;
import org.jspecify.annotations.NullMarked;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.text.MessageFormat;
import java.util.Map;
import java.util.MissingResourceException;
import java.util.ResourceBundle;

/**
 * Global exception handler for REST API.
 *
 * <p>Provides centralized exception handling for the entire application,
 * ensuring unhandled exceptions are translated to consistent RFC 9457
 * {@link ProblemDetail} HTTP responses with i18n support.</p>
 */
@RestControllerAdvice
@NullMarked
public class GlobalExceptionHandler {

    private static final String MESSAGES_BASENAME = "messages";

    /**
     * Handles validation exceptions from Spring's request body validation ({@code @Valid}).
     *
     * @param ex the validation exception
     * @return HTTP 400 ProblemDetail response with {@code invalidParams}
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetail> handleMethodArgumentNotValid(MethodArgumentNotValidException ex) {
        var fieldErrors = ex.getBindingResult().getFieldErrors();
        var validationPrefix = resolveMessageOrDefault("validation.field.prefix", "Field");
        var errorDetails = fieldErrors.isEmpty()
                ? resolveMessageOrDefault("validation.request.failed", "Request validation failed")
                : fieldErrors.stream()
                        .map(error -> "%s %s: %s".formatted(
                                validationPrefix,
                                error.getField(),
                                error.getDefaultMessage()
                        ))
                        .reduce((a, b) -> a + "; " + b)
                        .orElse(resolveMessageOrDefault("validation.request.failed", "Request validation failed"));

        var invalidParams = fieldErrors.stream()
                .map(err -> Map.of(
                        "field", err.getField(),
                        "message", err.getDefaultMessage() != null ? err.getDefaultMessage() : "Invalid value"
                ))
                .toList();

        var applicationError = ApplicationError.validationError("request-body", errorDetails);
        var problemDetail = ProblemDetailFromApplicationErrorAssembler.toProblemDetailFromApplicationError(applicationError);
        if (!invalidParams.isEmpty()) {
            problemDetail.setProperty("invalidParams", invalidParams);
        }

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(problemDetail);
    }

    /**
     * Handles Jakarta Bean Validation constraint violations on query/path parameters or service arguments.
     *
     * @param ex the constraint violation exception
     * @return HTTP 400 ProblemDetail response
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ProblemDetail> handleConstraintViolation(ConstraintViolationException ex) {
        var validationPrefix = resolveMessageOrDefault("validation.field.prefix", "Field");
        var violations = ex.getConstraintViolations();
        var errorDetails = violations.isEmpty()
                ? resolveMessageOrDefault("validation.request.failed", "Request validation failed")
                : violations.stream()
                        .map(v -> "%s %s: %s".formatted(validationPrefix, v.getPropertyPath(), v.getMessage()))
                        .reduce((a, b) -> a + "; " + b)
                        .orElse(resolveMessageOrDefault("validation.request.failed", "Request validation failed"));

        var invalidParams = violations.stream()
                .map(v -> Map.of(
                        "field", v.getPropertyPath().toString(),
                        "message", v.getMessage() != null ? v.getMessage() : "Invalid value"
                ))
                .toList();

        var applicationError = ApplicationError.validationError("constraint-violation", errorDetails);
        var problemDetail = ProblemDetailFromApplicationErrorAssembler.toProblemDetailFromApplicationError(applicationError);
        if (!invalidParams.isEmpty()) {
            problemDetail.setProperty("invalidParams", invalidParams);
        }

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(problemDetail);
    }

    /**
     * Handles malformed JSON payloads or invalid date/number formats in request bodies.
     *
     * @param ex the HTTP message not readable exception
     * @return HTTP 400 ProblemDetail response
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ProblemDetail> handleHttpMessageNotReadable(HttpMessageNotReadableException ex) {
        var reason = resolveMessageOrDefault("validation.invalid-request-body",
                "Malformed request body or invalid field format");
        var applicationError = ApplicationError.validationError("request-body", reason);
        return ProblemDetailFromApplicationErrorAssembler.toResponseFromApplicationError(applicationError);
    }

    /**
     * Handles type mismatch errors for path variables and request parameters.
     *
     * @param ex the type mismatch exception
     * @return HTTP 400 ProblemDetail response
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ProblemDetail> handleMethodArgumentTypeMismatch(MethodArgumentTypeMismatchException ex) {
        var defaultReason = resolveMessageOrDefault("validation.invalid-parameter-type", "Invalid parameter type");
        var reason = "%s: %s".formatted(defaultReason, ex.getName());
        var applicationError = ApplicationError.validationError("request-parameter", reason);
        return ProblemDetailFromApplicationErrorAssembler.toResponseFromApplicationError(applicationError);
    }

    /**
     * Handles invalid request arguments such as domain invariant validation errors on value objects.
     *
     * @param ex the illegal argument exception
     * @return HTTP 400 ProblemDetail response
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ProblemDetail> handleIllegalArgumentException(IllegalArgumentException ex) {
        var applicationError = ApplicationError.validationError(
                resolveMessageOrDefault("validation.request.argument", "request-argument"),
                ex.getMessage() != null ? ex.getMessage()
                        : resolveMessageOrDefault("validation.request.failed", "Request validation failed")
        );
        return ProblemDetailFromApplicationErrorAssembler.toResponseFromApplicationError(applicationError);
    }

    /**
     * Handles optimistic locking / concurrent modification conflicts from JPA persistence.
     *
     * @param ex the optimistic locking failure exception
     * @return HTTP 409 Conflict ProblemDetail response
     */
    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ResponseEntity<ProblemDetail> handleOptimisticLockingFailure(OptimisticLockingFailureException ex) {
        var applicationError = ApplicationError.concurrencyConflict(
                "resource",
                ex.getMessage() != null ? ex.getMessage() : "Optimistic locking conflict"
        );
        return ProblemDetailFromApplicationErrorAssembler.toResponseFromApplicationError(applicationError);
    }

    /**
     * Handles database constraint conflicts such as unique key violations.
     *
     * @param ex the data integrity violation exception
     * @return HTTP 409 Conflict ProblemDetail response
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ProblemDetail> handleDataIntegrityViolation(DataIntegrityViolationException ex) {
        var applicationError = new ApplicationError(
                "DATA_INTEGRITY_CONFLICT",
                "Data integrity conflict",
                ex.getMostSpecificCause().getMessage()
        );
        return ProblemDetailFromApplicationErrorAssembler.toResponseFromApplicationError(applicationError);
    }

    /**
     * Handles unexpected runtime exceptions not caught by specific handlers.
     *
     * @param ex the unhandled runtime exception
     * @return HTTP 500 ProblemDetail response
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ProblemDetail> handleRuntimeException(RuntimeException ex) {
        var applicationError = ApplicationError.unexpected(
                resolveMessageOrDefault("error.unexpected.context", "global-exception-handler"),
                ex.getMessage() != null ? ex.getMessage() : "An unexpected error occurred"
        );
        return ProblemDetailFromApplicationErrorAssembler.toResponseFromApplicationError(applicationError);
    }

    /**
     * Fallback handler for any other checked or unchecked exceptions.
     *
     * @param ex the exception
     * @return HTTP 500 ProblemDetail response
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> handleException(Exception ex) {
        var applicationError = ApplicationError.unexpected(
                resolveMessageOrDefault("error.unexpected.context", "global-exception-handler"),
                ex.getMessage() != null ? ex.getMessage() : "An unexpected error occurred"
        );
        return ProblemDetailFromApplicationErrorAssembler.toResponseFromApplicationError(applicationError);
    }

    private String resolveMessageOrDefault(String key, String defaultValue, Object... args) {
        try {
            var bundle = ResourceBundle.getBundle(MESSAGES_BASENAME, LocaleContextHolder.getLocale());
            if (!bundle.containsKey(key)) {
                return defaultValue;
            }
            return MessageFormat.format(bundle.getString(key), args);
        } catch (MissingResourceException ex) {
            return defaultValue;
        }
    }
}
