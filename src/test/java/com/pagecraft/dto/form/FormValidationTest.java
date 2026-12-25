package com.pagecraft.dto.form;

import com.pagecraft.validation.PasswordPolicyValidator;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FormValidationTest {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @BeforeAll
    static void setUp() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        validatorFactory.close();
    }

    @Test
    void workspaceFormShouldRejectBlankName() {
        WorkspaceForm form = new WorkspaceForm();
        form.setName(" ");

        assertTrue(
                validator.validate(form).stream()
                        .anyMatch(error -> error.getPropertyPath()
                                .toString().equals("name"))
        );
    }

    @Test
    void workspaceFormShouldRejectNameLongerThan120Characters() {
        WorkspaceForm form = new WorkspaceForm();
        form.setName("a".repeat(121));

        assertTrue(
                validator.validate(form).stream()
                        .anyMatch(error -> error.getPropertyPath()
                                .toString().equals("name"))
        );
    }

    @Test
    void workspaceFormShouldRejectDescriptionLongerThan2000Characters() {
        WorkspaceForm form = new WorkspaceForm();
        form.setName("Cybersecurity");
        form.setDescription("a".repeat(2001));

        assertTrue(
                validator.validate(form).stream()
                        .anyMatch(error -> error.getPropertyPath()
                                .toString().equals("description"))
        );
    }

    @Test
    void workspaceFormShouldAcceptValidValues() {
        WorkspaceForm form = new WorkspaceForm();
        form.setName("Cybersecurity");
        form.setDescription("Security learning notes");

        assertTrue(validator.validate(form).isEmpty());
    }

    @Test
    void pageFormShouldRejectBlankTitle() {
        PageForm form = new PageForm();
        form.setTitle(" ");

        assertTrue(
                validator.validate(form).stream()
                        .anyMatch(error -> error.getPropertyPath()
                                .toString().equals("title"))
        );
    }

    @Test
    void pageFormShouldRejectTitleLongerThan200Characters() {
        PageForm form = new PageForm();
        form.setTitle("a".repeat(201));

        assertTrue(
                validator.validate(form).stream()
                        .anyMatch(error -> error.getPropertyPath()
                                .toString().equals("title"))
        );
    }

    @Test
    void pageFormShouldAcceptValidTitleAndContent() {
        PageForm form = new PageForm();
        form.setTitle("Cybersecurity Fundamentals");
        form.setContent("Learning notes");

        assertTrue(validator.validate(form).isEmpty());
    }


    @Test
    void passwordPolicyValidatorShouldAcceptNullPassword() {
        PasswordPolicyValidator validator = new PasswordPolicyValidator();

        assertTrue(validator.isValid(null, null));
    }

    @Test
    void registrationFormShouldRejectPasswordShorterThanTwelveCharacters() {
        RegistrationForm form = validRegistrationForm();
        form.setPassword("Short123!");
        assertPropertyInvalid(form, "password");
    }

    @Test
    void registrationFormShouldRejectPasswordExceeding72Utf8Bytes() {
        RegistrationForm form = validRegistrationForm();
        form.setPassword("é".repeat(37));
        assertPropertyInvalid(form, "password");
    }

    @Test
    void registrationFormShouldAcceptPasswordAt72Utf8ByteBoundary() {
        RegistrationForm form = validRegistrationForm();
        form.setPassword("é".repeat(36));
        assertTrue(validator.validate(form).isEmpty());
    }

    @Test
    void registrationFormShouldRejectBlankPassword() {
        RegistrationForm form = validRegistrationForm();
        form.setPassword(" ");
        assertPropertyInvalid(form, "password");
    }

    @Test
    void registrationFormShouldRejectInvalidEmail() {
        RegistrationForm form = validRegistrationForm();
        form.setEmail("not-an-email");
        assertPropertyInvalid(form, "email");
    }

    private static RegistrationForm validRegistrationForm() {
        RegistrationForm form = new RegistrationForm();
        form.setDisplayName("Test Person");
        form.setEmail("person@example.com");
        form.setPassword("StrongPassword123!");
        return form;
    }

    private static void assertPropertyInvalid(
            RegistrationForm form,
            String property
    ) {
        assertTrue(
                validator.validate(form).stream()
                        .anyMatch(error -> error.getPropertyPath()
                                .toString().equals(property)),
                "Expected validation error for " + property
        );
    }

}
