package com.coldchain.storage.platform.u20241i469.shared.interfaces.rest.transform;

import com.coldchain.storage.platform.u20241i469.shared.application.result.ApplicationError;
import com.coldchain.storage.platform.u20241i469.shared.application.result.Result;
import com.coldchain.storage.platform.u20241i469.shared.interfaces.rest.transform.ProblemDetailFromApplicationErrorAssembler;
import org.jspecify.annotations.NullMarked;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;

import java.util.function.Function;

/**
 * Assembler that translates application {@link Result} values into HTTP responses.
 */
@NullMarked
public final class ResponseEntityAssembler {

    private ResponseEntityAssembler() {
    }

    /**
     * Converts a {@link Result} into an HTTP response using the provided success resource assembler.
     * Failure responses are delegated to {@link ProblemDetailFromApplicationErrorAssembler}.
     *
     * @param result                   the application result
     * @param successResourceAssembler function that maps success value to response resource
     * @param successStatus            HTTP status to use for successful responses
     * @param <T>                      success value type
     * @param <R>                      success response resource type
     * @return response entity for success or failure
     */
    public static <T, R> ResponseEntity<?> toResponseEntityFromResult(
            Result<T, ApplicationError> result,
            Function<T, R> successResourceAssembler,
            HttpStatusCode successStatus
    ) {
        return switch (result) {
            case Result.Success<T, ApplicationError> success ->
                    new ResponseEntity<>(successResourceAssembler.apply(success.value()), successStatus);
            case Result.Failure<T, ApplicationError> failure ->
                    ProblemDetailFromApplicationErrorAssembler.toResponseFromApplicationError(failure.error());
        };
    }

    /**
     * Converts a {@link Result} into an HTTP response directly when no resource transformation is needed.
     *
     * @param result        the application result
     * @param successStatus HTTP status to use for successful responses
     * @param <T>           success value type
     * @return response entity for success or failure
     */
    public static <T> ResponseEntity<?> toResponseEntityFromResult(
            Result<T, ApplicationError> result,
            HttpStatusCode successStatus
    ) {
        return toResponseEntityFromResult(result, Function.identity(), successStatus);
    }
}
