package uk.gov.mrtm.api.integration.registry.common;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class NotifyRegistryUtilsTest {

    @Test
    void capitalizeFirstLetter_handlesNullEmptyAndNormal() {
        assertThat(NotifyRegistryUtils.capitalizeFirstLetter(null)).isNull();
        assertThat(NotifyRegistryUtils.capitalizeFirstLetter("")).isEmpty();
        assertThat(NotifyRegistryUtils.capitalizeFirstLetter("a")).isEqualTo("A");
        assertThat(NotifyRegistryUtils.capitalizeFirstLetter("maritime")).isEqualTo("Maritime");
    }
}
