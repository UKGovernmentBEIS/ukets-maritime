package uk.gov.mrtm.api.integration.registry.common;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class PayloadFieldsUtilsTest {

    @Test
    void asStringOrEmpty() {
        assertThat(PayloadFieldsUtils.asStringOrEmpty(null)).isEqualTo(PayloadFieldsUtils.EMPTY);
        assertThat(PayloadFieldsUtils.asStringOrEmpty("  ")).isEqualTo(PayloadFieldsUtils.EMPTY);
        assertThat(PayloadFieldsUtils.asStringOrEmpty("")).isEqualTo(PayloadFieldsUtils.EMPTY);
        assertThat(PayloadFieldsUtils.asStringOrEmpty(12)).isEqualTo("12");
        assertThat(PayloadFieldsUtils.asStringOrEmpty("value")).isEqualTo("value");
    }
}
