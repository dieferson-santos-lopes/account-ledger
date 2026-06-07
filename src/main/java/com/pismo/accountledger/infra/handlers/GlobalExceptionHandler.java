package com.pismo.accountledger.infra.handlers;

import com.pismo.accountledger.domain.account.exceptions.AccountAlreadyExistsException;
import com.pismo.accountledger.domain.account.exceptions.AccountNotFoundException;
import com.pismo.accountledger.domain.transaction.exceptions.InvalidOperationTypeException;
import java.time.OffsetDateTime;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(AccountNotFoundException.class)
  public ResponseEntity<ApiError> handleAccountNotFound(AccountNotFoundException ex) {
    return build(HttpStatus.NOT_FOUND, ex.getMessage(), List.of());
  }

  @ExceptionHandler(AccountAlreadyExistsException.class)
  public ResponseEntity<ApiError> handleAccountAlreadyExists(AccountAlreadyExistsException ex) {
    return build(HttpStatus.CONFLICT, ex.getMessage(), List.of());
  }

  @ExceptionHandler(InvalidOperationTypeException.class)
  public ResponseEntity<ApiError> handleInvalidOperationType(InvalidOperationTypeException ex) {
    return build(HttpStatus.BAD_REQUEST, ex.getMessage(), List.of());
  }

  @ExceptionHandler(DataIntegrityViolationException.class)
  public ResponseEntity<ApiError> handleDataIntegrityViolation(DataIntegrityViolationException ex) {
    if (isUniqueConstraintViolation(ex)) {
      return build(HttpStatus.CONFLICT, "Resource conflicts with existing data", List.of());
    }
    return handleUnexpected(ex);
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ApiError> handleUnexpected(Exception ex) {
    log.error("Unexpected error", ex);
    return build(HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected error", List.of());
  }

  private boolean isUniqueConstraintViolation(DataIntegrityViolationException ex) {
    for (Throwable cause = ex.getCause(); cause != null; cause = cause.getCause()) {
      if (cause instanceof ConstraintViolationException constraintViolation) {
        var constraintName = constraintViolation.getConstraintName();
        return constraintName != null && constraintName.startsWith("uk_");
      }
    }
    return false;
  }

  @ExceptionHandler(HttpMessageNotReadableException.class)
  public ResponseEntity<ApiError> handleNotReadable(HttpMessageNotReadableException ex) {
    for (Throwable cause = ex.getCause(); cause != null; cause = cause.getCause()) {
      if (cause instanceof InvalidOperationTypeException invalidOperationType) {
        return handleInvalidOperationType(invalidOperationType);
      }
    }
    return build(HttpStatus.BAD_REQUEST, "Malformed request body", List.of());
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException ex) {
    final var details =
        ex.getBindingResult().getFieldErrors().stream()
            .map(fe -> fe.getField() + ": " + fe.getDefaultMessage())
            .toList();
    return build(HttpStatus.BAD_REQUEST, "Validation failed", details);
  }

  private ResponseEntity<ApiError> build(HttpStatus status, String message, List<String> details) {
    final var body =
        ApiError.builder()
            .timestamp(OffsetDateTime.now())
            .status(status.value())
            .error(status.getReasonPhrase())
            .message(message)
            .details(details)
            .build();
    return ResponseEntity.status(status).body(body);
  }
}
