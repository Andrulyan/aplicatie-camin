package com.proiect.camin_backend.exception;

import com.proiect.camin_backend.dto.ErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
    
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(
            MethodArgumentNotValidException ex, WebRequest request) {
        
        List<ErrorResponse.ValidationError> validationErrors = new ArrayList<>();
        
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            validationErrors.add(ErrorResponse.ValidationError.builder()
                    .field(error.getField())
                    .message(error.getDefaultMessage())
                    .rejectedValue(error.getRejectedValue())
                    .build());
        }
        
        String correlationId = UUID.randomUUID().toString();
        
        ErrorResponse errorResponse = ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.BAD_REQUEST.value())
                .error("Validation Error")
                .code("VALIDATION_ERROR")
                .message("Input validation failed")
                .path(getPath(request))
                .correlationId(correlationId)
                .validationErrors(validationErrors)
                .build();
        
        log.warn("Validation error [{}]: {}", correlationId, ex.getMessage());
        return ResponseEntity.badRequest().body(errorResponse);
    }
    
    @ExceptionHandler(BindException.class)
    public ResponseEntity<ErrorResponse> handleBindException(
            BindException ex, WebRequest request) {
        
        List<ErrorResponse.ValidationError> validationErrors = new ArrayList<>();
        
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            validationErrors.add(ErrorResponse.ValidationError.builder()
                    .field(error.getField())
                    .message(error.getDefaultMessage())
                    .rejectedValue(error.getRejectedValue())
                    .build());
        }
        
        String correlationId = UUID.randomUUID().toString();
        
        ErrorResponse errorResponse = ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.BAD_REQUEST.value())
                .error("Validation Error")
                .code("VALIDATION_ERROR")
                .message("Input validation failed")
                .path(getPath(request))
                .correlationId(correlationId)
                .validationErrors(validationErrors)
                .build();
        
        log.warn("Bind error [{}]: {}", correlationId, ex.getMessage());
        return ResponseEntity.badRequest().body(errorResponse);
    }
    
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolationException(
            ConstraintViolationException ex, WebRequest request) {
        
        List<ErrorResponse.ValidationError> validationErrors = new ArrayList<>();
        
        for (ConstraintViolation<?> violation : ex.getConstraintViolations()) {
            validationErrors.add(ErrorResponse.ValidationError.builder()
                    .field(violation.getPropertyPath().toString())
                    .message(violation.getMessage())
                    .rejectedValue(violation.getInvalidValue())
                    .build());
        }
        
        String correlationId = UUID.randomUUID().toString();
        
        ErrorResponse errorResponse = ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.BAD_REQUEST.value())
                .error("Constraint Violation")
                .code("VALIDATION_ERROR")
                .message("Constraint validation failed")
                .path(getPath(request))
                .correlationId(correlationId)
                .validationErrors(validationErrors)
                .build();
        
        log.warn("Constraint violation [{}]: {}", correlationId, ex.getMessage());
        return ResponseEntity.badRequest().body(errorResponse);
    }
    
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgumentException(
            IllegalArgumentException ex, WebRequest request) {
        
        String correlationId = UUID.randomUUID().toString();
        
        ErrorResponse errorResponse = ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.BAD_REQUEST.value())
                .error("Bad Request")
                .code("INVALID_ARGUMENT")
                .message(ex.getMessage())
                .path(getPath(request))
                .correlationId(correlationId)
                .build();
        
        log.warn("Invalid argument [{}]: {}", correlationId, ex.getMessage());
        return ResponseEntity.badRequest().body(errorResponse);
    }
    
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErrorResponse> handleRuntimeException(
            RuntimeException ex, WebRequest request) {
        
        String correlationId = UUID.randomUUID().toString();
        HttpStatus status = determineStatusFromMessage(ex.getMessage());
        
        ErrorResponse errorResponse = ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(status.value())
                .error(status.getReasonPhrase())
                .code(determineErrorCode(ex.getMessage(), status))
                .message(ex.getMessage())
                .path(getPath(request))
                .correlationId(correlationId)
                .build();
        
        if (status == HttpStatus.INTERNAL_SERVER_ERROR) {
            log.error("Runtime exception [{}]: {}", correlationId, ex.getMessage(), ex);
        } else {
            log.warn("Runtime exception [{}]: {}", correlationId, ex.getMessage());
        }
        
        return ResponseEntity.status(status).body(errorResponse);
    }
    
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrityViolationException(
            DataIntegrityViolationException ex, WebRequest request) {
        
        String correlationId = UUID.randomUUID().toString();
        String message = determineConstraintMessage(ex);
        
        ErrorResponse errorResponse = ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.CONFLICT.value())
                .error("Conflict")
                .code("RESOURCE_CONFLICT")
                .message(message)
                .path(getPath(request))
                .correlationId(correlationId)
                .build();
        
        log.warn("Data integrity violation [{}]: {}", correlationId, ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(errorResponse);
    }
    
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDeniedException(
            AccessDeniedException ex, WebRequest request) {
        
        String correlationId = UUID.randomUUID().toString();
        
        ErrorResponse errorResponse = ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.FORBIDDEN.value())
                .error("Forbidden")
                .code("AUTH_FORBIDDEN")
                .message("Access denied")
                .path(getPath(request))
                .correlationId(correlationId)
                .build();
        
        log.warn("Access denied [{}]: {}", correlationId, ex.getMessage());
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(errorResponse);
    }
    
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMethodNotSupportedException(
            HttpRequestMethodNotSupportedException ex, WebRequest request) {
        
        String correlationId = UUID.randomUUID().toString();
        
        ErrorResponse errorResponse = ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.METHOD_NOT_ALLOWED.value())
                .error("Method Not Allowed")
                .code("METHOD_NOT_ALLOWED")
                .message(ex.getMessage())
                .path(getPath(request))
                .correlationId(correlationId)
                .build();
        
        log.warn("Method not allowed [{}]: {}", correlationId, ex.getMessage());
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).body(errorResponse);
    }
    
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ErrorResponse> handleMaxUploadSizeExceededException(
            MaxUploadSizeExceededException ex, WebRequest request) {
        
        String correlationId = UUID.randomUUID().toString();
        
        ErrorResponse errorResponse = ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.PAYLOAD_TOO_LARGE.value())
                .error("Payload Too Large")
                .code("FILE_TOO_LARGE")
                .message("File size exceeds maximum allowed size")
                .path(getPath(request))
                .correlationId(correlationId)
                .build();
        
        log.warn("File too large [{}]: {}", correlationId, ex.getMessage());
        return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE).body(errorResponse);
    }
    
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(
            Exception ex, WebRequest request) {
        
        String correlationId = UUID.randomUUID().toString();
        
        ErrorResponse errorResponse = ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .error("Internal Server Error")
                .code("INTERNAL_ERROR")
                .message("An unexpected error occurred")
                .path(getPath(request))
                .correlationId(correlationId)
                .build();
        
        log.error("Unexpected exception [{}]: {}", correlationId, ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
    }
    
    private String getPath(WebRequest request) {
        return request.getDescription(false).replace("uri=", "");
    }
    
    private HttpStatus determineStatusFromMessage(String message) {
        if (message == null) return HttpStatus.INTERNAL_SERVER_ERROR;
        
        String lowerMessage = message.toLowerCase();
        if (lowerMessage.contains("not found")) {
            return HttpStatus.NOT_FOUND;
        }
        if (lowerMessage.contains("already exists") || lowerMessage.contains("cannot delete")) {
            return HttpStatus.CONFLICT;
        }
        if (lowerMessage.contains("access denied") || lowerMessage.contains("forbidden")) {
            return HttpStatus.FORBIDDEN;
        }
        
        return HttpStatus.INTERNAL_SERVER_ERROR;
    }
    
    private String determineErrorCode(String message, HttpStatus status) {
        if (status == HttpStatus.NOT_FOUND) return "RESOURCE_NOT_FOUND";
        if (status == HttpStatus.CONFLICT) return "RESOURCE_CONFLICT";
        if (status == HttpStatus.FORBIDDEN) return "AUTH_FORBIDDEN";
        return "INTERNAL_ERROR";
    }
    
    private String determineConstraintMessage(DataIntegrityViolationException ex) {
        String message = ex.getMessage();
        if (message == null) return "Data constraint violation";
        
        if (message.contains("Duplicate entry")) {
            if (message.contains("name")) {
                return "Name already exists";
            }
            if (message.contains("uk_rooms_dorm_number")) {
                return "Room number already exists in this dorm";
            }
            return "Duplicate value detected";
        }
        
        if (message.contains("foreign key constraint")) {
            return "Referenced resource does not exist";
        }
        
        return "Data constraint violation";
    }
}



