package uk.gov.mrtm.api.account.validation;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.Year;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class FirstMaritimeActivityDateValidatorTest {

    private final FirstMaritimeActivityDateValidator validator = new FirstMaritimeActivityDateValidator();

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(validator, "year", 2021);
    }

    @Test
    void isValid_whenNull_returnsTrue() {
        assertThat(validator.isValid(null, null)).isTrue();
    }

    @Test
    void isValid_whenWithinRange_returnsTrue() {
        assertThat(validator.isValid(LocalDate.of(2022, 1, 1), null)).isTrue();
        assertThat(validator.isValid(LocalDate.of(Year.now().getValue(), 6, 1), null)).isTrue();
    }

    @Test
    void isValid_whenOutsideRange_returnsFalse() {
        assertThat(validator.isValid(LocalDate.of(2020, 1, 1), null)).isFalse();
        assertThat(validator.isValid(LocalDate.of(Year.now().getValue() + 1, 1, 1), null)).isFalse();
    }
}
