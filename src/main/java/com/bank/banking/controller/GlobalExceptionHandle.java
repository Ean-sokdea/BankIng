package com.bank.banking.controller;

import com.bank.banking.exceptions.BadRequestExceptions;
import com.bank.banking.exceptions.ExistExceptions;
import com.bank.banking.exceptions.NotFountExceptions;
import com.bank.banking.model.response.Error.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandle {

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGlobalExceptions(Exception ex) {
        ErrorResponse errorResponse = new ErrorResponse();
        errorResponse.setMessage(ex.getMessage());
        errorResponse.setStatus((short) 500);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
    }

    @ExceptionHandler(BadRequestExceptions.class)
    public ResponseEntity<ErrorResponse> handleBadRequestExceptions(BadRequestExceptions ex) {
        ErrorResponse errorResponse = new ErrorResponse();
        errorResponse.setMessage(ex.getMessage());
        errorResponse.setStatus((short) 400);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }

    @ExceptionHandler(NotFountExceptions.class)
    public ResponseEntity<ErrorResponse> handleNotFountExceptions(NotFountExceptions ex) {
        ErrorResponse errorResponse = new ErrorResponse();
        errorResponse.setMessage(ex.getMessage());
        errorResponse.setStatus((short) 404);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
    }

    @ExceptionHandler(ExistExceptions.class)
    public ResponseEntity<ErrorResponse> handleExistExceptions(ExistExceptions ex) {
        ErrorResponse errorResponse = new ErrorResponse();
        errorResponse.setMessage(ex.getMessage());
        errorResponse.setStatus((short) 409);
        return ResponseEntity.status(HttpStatus.CONFLICT).body(errorResponse);
    }
}
