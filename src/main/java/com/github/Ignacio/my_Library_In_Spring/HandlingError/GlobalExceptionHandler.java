package com.github.Ignacio.my_Library_In_Spring.HandlingError;

import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import com.fasterxml.jackson.databind.exc.UnrecognizedPropertyException;
import com.github.Ignacio.my_Library_In_Spring.HandlingError.customException.*;
import com.github.Ignacio.my_Library_In_Spring.HandlingError.model.ApiError;

import com.github.Ignacio.my_Library_In_Spring.HandlingError.model.ValidationDetail;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.security.core.AuthenticationException;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

/**
 * Global exception handler for handling various exceptions across the application.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);


    /**
     * Handles NotFoundException and returns a structured API error response.
     *
     * @param ex      the NotFoundException instance
     * @param request the HttpServletRequest instance
     * @return ResponseEntity containing the ApiError
     */
    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<?> notFoundException(NotFoundException ex, HttpServletRequest request ){
        ApiError result = ApiError.builder()
                .code(HttpStatus.NOT_FOUND.value())
                .type("NOT_FOUND")
                .message(ex.getMessage())
                .path(request.getRequestURI())
                .time(LocalDateTime.now())
                .build();

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(result);
    }

    /**
     * Handles MethodArgumentNotValidException and returns a structured API error response.
     *
     * @param ex      the MethodArgumentNotValidException instance
     * @param request the WebRequest instance
     * @return ResponseEntity containing the ApiError
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> methodArgumentNotValidException(MethodArgumentNotValidException ex
            , WebRequest request){

        List<ValidationDetail> details = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(detail -> new ValidationDetail(detail.getField(), detail.getCode(), detail.getDefaultMessage()))
                .toList();

        String uri = request.getDescription(false)
                .replace("uri=", "");

        ApiError result = ApiError.builder()
                .code(HttpStatus.BAD_REQUEST.value())
                .type("BAD_REQUEST")
                .message(ex.getMessage())
                .path(uri)
                .time(LocalDateTime.now())
                .details(details)
                .build();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(result);
    }

    /**
     * Handles NotAuthorAvailableException and NotBooksAvailableException,
     * returning a structured API error response.
     *
     * @param ex      the RuntimeException instance
     * @param request the WebRequest instance
     * @return ResponseEntity containing the ApiError
     */
    @ExceptionHandler({NotAuthorAvailableException.class, NotBooksAvailableException.class})
    public ResponseEntity<?> notAuthorAndBookAvailableException(RuntimeException ex,WebRequest request){
        String uri = request.getDescription(false).replace("uri=","");
        ApiError result = ApiError.builder()
                .code(HttpStatus.NOT_FOUND.value())
                .type("NOT_FOUND")
                .message(ex.getMessage())
                .path(uri)
                .time(LocalDateTime.now())
                .build();
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(result);
    }

    /**
     * Handles AccessDeniedException and returns a structured API error response.
     *
     * @param ex      the AccessDeniedException instance
     * @param request the WebRequest instance
     * @return ResponseEntity containing the ApiError
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<?> accessDeniedException(AccessDeniedException ex,WebRequest request){
        String uri = request.getDescription(false).replace("uri=","");

        ApiError result = ApiError.builder()
                .code(HttpStatus.FORBIDDEN.value())
                .type("FORBIDDEN")
                .message(ex.getMessage())
                .path(uri)
                .time(LocalDateTime.now())
                .build();
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(result);
    }

    /**
     * Handles ConstraintViolationException and returns a structured API error response.
     *
     * @param ex      the ConstraintViolationException instance
     * @param request the WebRequest instance
     * @return ResponseEntity containing the ApiError
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<?> constraintViolationException(ConstraintViolationException ex,WebRequest request){
        String uri = request.getDescription(false).replace("uri=", "");

        List<ValidationDetail> details = ex.getConstraintViolations()
                .stream()
                .map(violation -> new ValidationDetail(
                        violation.getPropertyPath().toString(),
                        violation.getConstraintDescriptor().getAnnotation().annotationType().getSimpleName(),
                        violation.getMessage()
                ))
                .toList();

        ApiError result = ApiError.builder()
                .code(HttpStatus.BAD_REQUEST.value())
                .type("VALIDATION_ERROR")
                .message(ex.getMessage())
                .path(uri)
                .time(LocalDateTime.now())
                .details(details).build();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(result);
    }

    /**
     * Handles UnauthorizedUserException and returns a structured API error response.
     *
     * @param ex      the UnauthorizedUserException instance
     * @param request the WebRequest instance
     * @return ResponseEntity containing the ApiError
     */
    @ExceptionHandler(UnauthorizedUserException.class)
    public ResponseEntity<?> unauthorizedUserException(UnauthorizedUserException ex , WebRequest request){
        String uri = request.getDescription(false).replace("uri=", "");

        ApiError result = ApiError.builder()
                .code(HttpStatus.FORBIDDEN.value())
                .type("UNAUTHORIZED")
                .message(ex.getMessage())
                .path(uri).time(LocalDateTime.now())
                .build();
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(result);
    }

    /**
     * Handles LoanValidationException and returns a structured API error response.
     *
     * @param ex      the LoanValidationException instance
     * @param request the WebRequest instance
     * @return ResponseEntity containing the ApiError
     */
    @ExceptionHandler(LoanValidationException.class)
    public ResponseEntity<?> loanValidationException(LoanValidationException ex , WebRequest request) {
        String uri = request.getDescription(false).replace("uri=", "");

        ApiError result = ApiError.builder()
                .code(HttpStatus.BAD_REQUEST.value())
                .type("BAD_REQUEST")
                .message(ex.getMessage())
                .path(uri)
                .time(LocalDateTime.now())
                .build();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(result);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> httpMessageNotReadableException(
            HttpMessageNotReadableException ex, HttpServletRequest request) {
        Throwable cause = ex.getMostSpecificCause();
        String message = "Malformed or unreadable request body";

        if (cause instanceof UnrecognizedPropertyException unknownProperty) {
            message = "Unknown field '" + unknownProperty.getPropertyName() + "' in request body";
        } else if (cause instanceof InvalidFormatException invalidFormat &&
                invalidFormat.getTargetType() != null && invalidFormat.getTargetType().isEnum()) {
            String field = "value";
            List<JsonMappingException.Reference> path = invalidFormat.getPath();
            if (!path.isEmpty() && path.get(path.size() - 1).getFieldName() != null) {
                field = path.get(path.size() - 1).getFieldName();
            }
            message = "Invalid value '" + invalidFormat.getValue() + "' for field '" + field
                    + "'. Valid values: " + Arrays.toString(invalidFormat.getTargetType().getEnumConstants());
        }

        ApiError result = ApiError.builder()
                .code(HttpStatus.BAD_REQUEST.value())
                .type("BAD_REQUEST")
                .message(message)
                .path(request.getRequestURI())
                .time(LocalDateTime.now())
                .build();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(result);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<?> methodArgumentTypeMismatchException(MethodArgumentTypeMismatchException ex , WebRequest request) {
        String uri = request.getDescription(false).replace("uri=", "");
        Class<?> requiredType = ex.getRequiredType();

        String message;
        if (requiredType != null && requiredType.isEnum()) {
            message = "Invalid value '" + ex.getValue() + "' for parameter '" + ex.getName()
                    + "'. Valid values: " + Arrays.toString(requiredType.getEnumConstants());
        } else {
            String expected = requiredType != null ? requiredType.getSimpleName() : "unknown";
            message = "Invalid value '" + ex.getValue() + "' for parameter '" + ex.getName()
                    + "'. Expected type: " + expected;
        }

        ApiError result = ApiError.builder()
                .code(HttpStatus.BAD_REQUEST.value())
                .type("BAD_REQUEST")
                .message(message)
                .path(uri)
                .time(LocalDateTime.now())
                .build();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(result);
    }

    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ApiError> conflictException(ConflictException ex, HttpServletRequest request) {
        ApiError result = ApiError.builder()
                .code(HttpStatus.CONFLICT.value())
                .type("CONFLICT")
                .message(ex.getMessage())
                .path(request.getRequestURI())
                .time(LocalDateTime.now())
                .build();

        return ResponseEntity.status(HttpStatus.CONFLICT).body(result);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiError> dataIntegrityViolationException(
            DataIntegrityViolationException ex, HttpServletRequest request) {
        ApiError result = ApiError.builder()
                .code(HttpStatus.CONFLICT.value())
                .type("CONFLICT")
                .message("A database integrity constraint was violated")
                .path(request.getRequestURI())
                .time(LocalDateTime.now())
                .build();

        return ResponseEntity.status(HttpStatus.CONFLICT).body(result);
    }

    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ResponseEntity<ApiError> optimisticLockingFailure(
            ObjectOptimisticLockingFailureException ex, HttpServletRequest request) {
        ApiError result = ApiError.builder()
                .code(HttpStatus.CONFLICT.value())
                .type("CONFLICT")
                .message("The book was modified by another request. Please retry.")
                .path(request.getRequestURI())
                .time(LocalDateTime.now())
                .build();

        return ResponseEntity.status(HttpStatus.CONFLICT).body(result);
    }


    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiError> authenticationException(
            AuthenticationException ex, HttpServletRequest request) {
        logger.warn("Authentication failed on {}: {}", request.getRequestURI(), ex.getMessage());

        ApiError result = ApiError.builder()
                .code(HttpStatus.UNAUTHORIZED.value())
                .type("UNAUTHORIZED")
                .message("Invalid credentials")
                .path(request.getRequestURI())
                .time(LocalDateTime.now())
                .build();

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(result);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> unexpectedException(Exception ex, HttpServletRequest request) {
        logger.error("Unexpected exception while processing request {}", request.getRequestURI(), ex);

        ApiError result = ApiError.builder()
                .code(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .type("INTERNAL_SERVER_ERROR")
                .message("An unexpected error occurred")
                .path(request.getRequestURI())
                .time(LocalDateTime.now())
                .build();

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(result);
    }
}
