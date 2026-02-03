package com.hms.pharmacy.utility;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.hms.pharmacy.exception.HmsException;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;

@RestControllerAdvice
public class ExceptionControllerAdvice {

    @Autowired
    private Environment environment;

    // 🔹 Handle generic exceptions
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorInfo> exceptionHandler(Exception e) {
        ErrorInfo error = new ErrorInfo(
                "Some error occurred.",
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                LocalDateTime.now()
        );
        return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    // 🔹 Handle custom HMS exceptions
    @ExceptionHandler(HmsException.class)
    public ResponseEntity<ErrorInfo> hmsExceptionHandler(HmsException e) {
        // Try fetching message from properties
        String errorMessage = environment.getProperty(e.getMessage(), e.getMessage());

        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;

        // Map error codes to proper HTTP status
        if ("MEDICINE_ALREADY_EXISTS".equals(e.getMessage())) {
            status = HttpStatus.CONFLICT; // 409
        } else if ("MEDICINE_NOT_FOUND".equals(e.getMessage())) {
            status = HttpStatus.NOT_FOUND; // 404
        }

        ErrorInfo error = new ErrorInfo(
                errorMessage,
                status.value(),
                LocalDateTime.now()
        );

        return new ResponseEntity<>(error, status);
    }

    // 🔹 Handle validation errors
    @ExceptionHandler({MethodArgumentNotValidException.class, ConstraintViolationException.class})
    public ResponseEntity<ErrorInfo> handleValidationException(Exception e) {
        String errorMsg;

        if (e instanceof MethodArgumentNotValidException manv) {
            errorMsg = manv.getBindingResult()
                           .getAllErrors()
                           .stream()
                           .map(ObjectError::getDefaultMessage)
                           .collect(Collectors.joining(","));
        } else {
            ConstraintViolationException cve = (ConstraintViolationException) e;
            errorMsg = cve.getConstraintViolations()
                          .stream()
                          .map(ConstraintViolation::getMessage)
                          .collect(Collectors.joining(","));
        }

        ErrorInfo error = new ErrorInfo(
                errorMsg,
                HttpStatus.BAD_REQUEST.value(),
                LocalDateTime.now()
        );

        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }
}
