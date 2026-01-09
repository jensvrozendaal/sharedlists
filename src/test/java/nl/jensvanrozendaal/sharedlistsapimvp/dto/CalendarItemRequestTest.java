package nl.jensvanrozendaal.sharedlistsapimvp.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class CalendarItemRequestTest {

    private Validator validator;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    void valid_request_has_no_violations() {
        CalendarItemRequest request = new CalendarItemRequest(
                "Test Event",
                "Test Description",
                Instant.now(),
                Instant.now().plusSeconds(3600)
        );

        Set<ConstraintViolation<CalendarItemRequest>> violations = validator.validate(request);

        assertThat(violations).isEmpty();
    }

    @Test
    void blank_title_causes_violation() {
        CalendarItemRequest request = new CalendarItemRequest(
                "",
                "Test Description",
                Instant.now(),
                Instant.now().plusSeconds(3600)
        );

        Set<ConstraintViolation<CalendarItemRequest>> violations = validator.validate(request);

        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getPropertyPath().toString()).hasToString("title");
    }

    @Test
    void null_startAt_causes_violation() {
        CalendarItemRequest request = new CalendarItemRequest(
                "Test Event",
                "Test Description",
                null,
                Instant.now().plusSeconds(3600)
        );

        Set<ConstraintViolation<CalendarItemRequest>> violations = validator.validate(request);

        assertThat(violations).hasSize(1);
        //Use assertThat(actual).hasToString(expectedString) instead.
        assertThat(violations.iterator().next().getPropertyPath().toString()).hasToString("startAt");
    }
}
