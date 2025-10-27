package com.github.Ignacio.my_Library_In_Spring.HandlingError;

import com.github.Ignacio.my_Library_In_Spring.HandlingError.customException.*;
import com.github.Ignacio.my_Library_In_Spring.HandlingError.model.ApiError;

import com.github.Ignacio.my_Library_In_Spring.HandlingError.model.ValidationDetail;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;

import java.time.LocalDateTime;
import java.util.List;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<?> notFoundException(NotFoundException ex, HttpServletRequest request ){
        ApiError result = ApiError.builder()
                .code(HttpStatus.NOT_FOUND.value())
                .type("NOT FOUND")
                .message(ex.getMessage())
                .path(request.getRequestURI())
                .time(LocalDateTime.now())
                .build();

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(result);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> methodArgumentNotValidException(MethodArgumentNotValidException ex
            , WebRequest request){

            List<ValidationDetail> details = ex.getBindingResult()
                    .getFieldErrors()
                    .stream()
                    .map(detail -> new ValidationDetail(detail.getField(), detail.getCode(), detail.getDefaultMessage()))
                    .toList();

            String uri = request.getDescription(true)
                    .replace("uri?","");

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

    @ExceptionHandler({NotAuthorAvailableException.class, NotBooksAvailableException.class})
    public ResponseEntity<?> notAuthorAvailableException(RuntimeException ex,WebRequest request){
        String uri = request.getDescription(false).replace("uri=","");
        ApiError result = ApiError.builder()
                .code(HttpStatus.NO_CONTENT.value())
                .type("NOT CONTENT")
                .message(ex.getMessage())
                .message(ex.getMessage())
                .path(uri)
                .time(LocalDateTime.now())
                .build();
        return ResponseEntity.status(HttpStatus.NO_CONTENT).body(result);
    }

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

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<?> constraintViolationException(ConstraintViolationException ex,WebRequest request){
        String uri = request.getDescription(false).replace("uri=", "");

        List<ValidationDetail> details = ex.getConstraintViolations()
                .stream()
                .map(violation -> new ValidationDetail(
                        violation.getPropertyPath().toString(),
                        violation.getConstraintDescriptor().getAnnotation().annotationType().getSimpleName(), // tipo de validación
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

    @ExceptionHandler(UnauthorizedUserException.class)
    public ResponseEntity<?> unauthorizedUserException(UnauthorizedUserException ex , WebRequest request){
        String uri = request.getDescription(false).replace("uri=", "");

        ApiError result = ApiError.builder()
                .code(HttpStatus.FORBIDDEN.value())
                .type("UNAUTHORIZED")
                .message(ex.getMessage())
                .path(uri).time(LocalDateTime.now())
                .build();
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(result);
    }

    @ExceptionHandler(LoanValidationException.class)
    public ResponseEntity<?> loanValidationException(UnauthorizedUserException ex , WebRequest request) {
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
}
