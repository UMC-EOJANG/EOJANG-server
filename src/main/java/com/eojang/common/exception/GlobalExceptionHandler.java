package com.eojang.common.exception;

import com.eojang.common.code.BaseErrorCode;
import com.eojang.common.code.GeneralErrorCode;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.MethodParameter;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.ErrorResponse;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ProjectException.class)
    public ProblemDetail handleProjectException(ProjectException ex) {
        return toProblemDetail(ex.getErrorCode());
    }

    @ExceptionHandler({
        HttpMessageNotReadableException.class,
        MissingServletRequestParameterException.class,
        MethodArgumentTypeMismatchException.class
    })
    public ProblemDetail handleBadRequest() {
        return toProblemDetail(GeneralErrorCode.COMMON_BAD_REQUEST);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException ex) {
        ProblemDetail problem = toProblemDetail(
            GeneralErrorCode.COMMON_VALIDATION_FAILED
        );

        var errors = ex.getBindingResult().getAllErrors().stream()
            .map(error -> new ValidationError(
                error instanceof FieldError fieldError
                    ? fieldError.getField()
                    : error.getObjectName(),
                error.getDefaultMessage()
            ))
            .toList();

        problem.setProperty("errors", errors);
        return problem;
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ProblemDetail handleMethodValidation(HandlerMethodValidationException ex) {
        if (ex.isForReturnValue()) {
            return internalError(ex);
        }

        ProblemDetail problem = toProblemDetail(
            GeneralErrorCode.COMMON_VALIDATION_FAILED
        );

        var errors = ex.getParameterValidationResults().stream()
            .flatMap(result -> result.getResolvableErrors().stream()
                .map(error -> new ValidationError(
                    error instanceof FieldError fieldError
                        ? fieldError.getField()
                        : parameterName(result.getMethodParameter()),
                    error.getDefaultMessage()
                )))
            .toList();

        problem.setProperty("errors", errors);
        return problem;
    }

    @ExceptionHandler({NoHandlerFoundException.class, NoResourceFoundException.class})
    public ProblemDetail handleNotFound() {
        return toProblemDetail(GeneralErrorCode.COMMON_NOT_FOUND);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ProblemDetail> handleMethodNotAllowed(
        HttpRequestMethodNotSupportedException ex
    ) {
        return ResponseEntity.status(ex.getStatusCode())
            .headers(ex.getHeaders())
            .body(toProblemDetail(GeneralErrorCode.COMMON_METHOD_NOT_ALLOWED));
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ProblemDetail> handleUnsupportedMediaType(
        HttpMediaTypeNotSupportedException ex
    ) {
        return ResponseEntity.status(ex.getStatusCode())
            .headers(ex.getHeaders())
            .body(toProblemDetail(GeneralErrorCode.COMMON_UNSUPPORTED_MEDIA_TYPE));
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpected(
        Exception ex,
        HttpServletResponse response
    ) throws Exception {
        if (response.isCommitted() || ex instanceof ErrorResponse
            || AnnotatedElementUtils.hasAnnotation(ex.getClass(), ResponseStatus.class)) {
            throw ex;
        }

        return internalError(ex);
    }

    private ProblemDetail internalError(Exception ex) {
        var code = GeneralErrorCode.COMMON_INTERNAL_SERVER_ERROR;

        log.error("code={} exception={} location={}",
            code.getCode(),
            ex.getClass().getName(),
            java.util.Arrays.stream(ex.getStackTrace()).findFirst().orElse(null)
        );

        return toProblemDetail(code);
    }

    private String parameterName(MethodParameter parameter) {
        RequestParam query = parameter.getParameterAnnotation(RequestParam.class);
        if (query != null && !query.name().isBlank()) {
            return query.name();
        }

        PathVariable path = parameter.getParameterAnnotation(PathVariable.class);
        if (path != null && !path.name().isBlank()) {
            return path.name();
        }

        return parameter.getParameterName();
    }

    private ProblemDetail toProblemDetail(BaseErrorCode code) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
            code.getHttpStatus(),
            code.getMessage()
        );

        problem.setProperty("code", code.getCode());
        return problem;
    }

    private record ValidationError(String field, String message) {
    }
}
