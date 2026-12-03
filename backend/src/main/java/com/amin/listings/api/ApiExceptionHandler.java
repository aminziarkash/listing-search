package com.amin.listings.api;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleInvalidInput(MethodArgumentNotValidException exception) {
        List<String> errors = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(this::toMessage)
                .sorted()
                .toList();

        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        problem.setTitle("Invalid search");
        problem.setDetail(String.join("; ", errors));
        problem.setProperty("errors", errors);
        return problem;
    }

    private String toMessage(FieldError error) {
        // wrong type, such as page=abc: hide the internal Java message
        if (error.isBindingFailure()) {
            return error.getField() + " has an invalid value";
        }
        // the cross-field rule already has a complete sentence
        if (error.getField().equals("priceRangeValid")) {
            return error.getDefaultMessage();
        }
        return error.getField() + " " + error.getDefaultMessage();
    }
}