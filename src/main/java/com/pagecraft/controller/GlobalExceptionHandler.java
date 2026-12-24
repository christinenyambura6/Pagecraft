package com.pagecraft.controller;

import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;

import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Object handleValidationError(
            MethodArgumentNotValidException exception,
            HttpServletRequest request) {

        String message = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .findFirst()
                .map(FieldError::getDefaultMessage)
                .orElse("Please check your input and try again.");

        if (isAutosaveRequest(request)) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", message));
        }

        ModelAndView modelAndView = new ModelAndView("error/400");
        modelAndView.addObject("message", message);
        modelAndView.setStatus(HttpStatus.BAD_REQUEST);
        return modelAndView;
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public Object handleNotFound(
            EntityNotFoundException exception,
            HttpServletRequest request) {

        if (isAutosaveRequest(request)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of(
                            "message",
                            "The page or workspace could not be found."
                    ));
        }

        ModelAndView modelAndView = new ModelAndView("error/404");
        modelAndView.setStatus(HttpStatus.NOT_FOUND);
        return modelAndView;
    }

    @ExceptionHandler(Exception.class)
    public Object handleUnexpectedError(
            Exception exception,
            HttpServletRequest request) {

        if (isAutosaveRequest(request)) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of(
                            "message",
                            "Pagecraft couldn't save your changes. Please try again."
                    ));
        }

        ModelAndView modelAndView = new ModelAndView("error/500");
        modelAndView.setStatus(HttpStatus.INTERNAL_SERVER_ERROR);
        return modelAndView;
    }

    private boolean isAutosaveRequest(HttpServletRequest request) {
        return request.getRequestURI().contains("/autosave");
    }
}
