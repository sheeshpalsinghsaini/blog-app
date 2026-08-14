package com.intelligence.learning.exception;


import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(value = {ResourceNotFoundException.class})
    public ResponseEntity<ApiResponse> handleException(Exception exception){
        return new ResponseEntity<>(
                ApiResponse.create(exception.getMessage(),
                        HttpStatus.NOT_FOUND.value(),HttpStatus.NOT_FOUND.name()),
                HttpStatus.NOT_FOUND);
    }


}
