package com.pagecraft.controller;

import com.pagecraft.security.SecurityConfig;
import com.pagecraft.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.validation.BindingResult;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@Import(SecurityConfig.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @Test
    void loginShouldDisplayLoginPage() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("login"));

        verifyNoInteractions(userService);
    }

    @Test
    void registerFormShouldDisplayRegistrationPage()
            throws Exception {
        mockMvc.perform(get("/register"))
                .andExpect(status().isOk())
                .andExpect(view().name("register"))
                .andExpect(model().attributeExists("registrationForm"));
    }

    @Test
    void registerShouldReturnFormWhenValidationFails()
            throws Exception {
        mockMvc.perform(post("/register")
                        .with(csrf())
                        .param("displayName", "")
                        .param("email", "valid@example.com")
                        .param("password", "CorrectHorse12"))
                .andExpect(status().isOk())
                .andExpect(view().name("register"))
                .andExpect(model().attributeHasFieldErrors(
                        "registrationForm", "displayName"
                ));

        verifyNoInteractions(userService);
    }

    @Test
    void registerShouldRedirectToLoginAfterSuccessfulRegistration()
            throws Exception {
        mockMvc.perform(post("/register")
                        .with(csrf())
                        .param("displayName", "Pagecraft User")
                        .param("email", "user@example.com")
                        .param("password", "CorrectHorse12"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?registered"));

        verify(userService).register(
                "Pagecraft User",
                "user@example.com",
                "CorrectHorse12"
        );
    }

    @Test
    void registerShouldReturnFormWhenUserServiceRejectsRegistration()
            throws Exception {
        when(userService.register(
                "Existing User",
                "existing@example.com",
                "CorrectHorse12"
        )).thenThrow(new IllegalArgumentException(
                "An account with that email already exists."
        ));

        mockMvc.perform(post("/register")
                        .with(csrf())
                        .param("displayName", "Existing User")
                        .param("email", "existing@example.com")
                        .param("password", "CorrectHorse12"))
                .andExpect(status().isOk())
                .andExpect(view().name("register"))
                .andExpect(result -> {
                    BindingResult bindingResult = (BindingResult)
                            result.getModelAndView().getModel().get(
                                    BindingResult.MODEL_KEY_PREFIX
                                            + "registrationForm"
                            );

                    assertEquals(1, bindingResult.getGlobalErrorCount());
                    assertEquals(
                            "An account with that email already exists.",
                            bindingResult.getGlobalError().getDefaultMessage()
                    );
                });

        verify(userService).register(
                "Existing User",
                "existing@example.com",
                "CorrectHorse12"
        );
    }
}
