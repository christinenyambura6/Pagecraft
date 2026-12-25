package com.pagecraft.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.servlet.ModelAndView;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GlobalExceptionHandlerTest {

    @Test
    void validationErrorOutsideAutosaveShouldReturnHtmlErrorPage()
            throws Exception {
        GlobalExceptionHandler handler = new GlobalExceptionHandler();
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getRequestURI()).thenReturn("/workspaces/1/pages");

        BeanPropertyBindingResult bindingResult =
                new BeanPropertyBindingResult(new Object(), "request");
        Method method = GlobalExceptionHandlerTest.class
                .getDeclaredMethod("sampleMethod", String.class);
        MethodParameter parameter = new MethodParameter(method, 0);
        MethodArgumentNotValidException exception =
                new MethodArgumentNotValidException(parameter, bindingResult);

        Object result = handler.handleValidationError(exception, request);

        ModelAndView modelAndView = assertInstanceOf(
                ModelAndView.class, result
        );
        assertEquals("error/400", modelAndView.getViewName());
        assertEquals(HttpStatus.BAD_REQUEST, modelAndView.getStatus());
        assertEquals(
                "Please check your input and try again.",
                modelAndView.getModel().get("message")
        );
    }

    private void sampleMethod(String value) {
        // Supplies a MethodParameter for the validation exception.
    }
}
