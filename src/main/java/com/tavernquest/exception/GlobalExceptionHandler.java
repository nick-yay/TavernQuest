package com.tavernquest.exception;

import java.time.ZonedDateTime;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice 
public class GlobalExceptionHandler {

    @ExceptionHandler(AdventurerNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleAdventurerNotFoundException(AdventurerNotFoundException exception){
        ErrorResponse errorResponse = new ErrorResponse(ZonedDateTime.now(),
                HttpStatus.NOT_FOUND.value(), "Not Found", exception.getMessage());
        
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(errorResponse);
    }

    @ExceptionHandler(MissionNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleMissionNotFoundException(MissionNotFoundException exception){
        ErrorResponse errorResponse = new ErrorResponse(ZonedDateTime.now(), 
                HttpStatus.NOT_FOUND.value(), "Not Found", exception.getMessage());

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(errorResponse);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleMethodArgumentNotValidException(MethodArgumentNotValidException exception){
        String message = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getDefaultMessage())
                .collect(Collectors.joining("; "));
        ErrorResponse errorResponse = new ErrorResponse(ZonedDateTime.now(),
                HttpStatus.BAD_REQUEST.value(), "Bad Request", message);

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(errorResponse);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleHttpMessageNotReadableException(HttpMessageNotReadableException exception){
        String message = "Invalid request body. Check the JSON format and field values.";
        ErrorResponse errorResponse = new ErrorResponse(ZonedDateTime.now(),
                HttpStatus.BAD_REQUEST.value(), "Bad Request", message);

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(errorResponse);
    }
}
