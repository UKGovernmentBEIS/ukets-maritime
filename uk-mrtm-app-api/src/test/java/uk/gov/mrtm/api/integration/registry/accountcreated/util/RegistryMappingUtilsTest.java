package uk.gov.mrtm.api.integration.registry.accountcreated.util;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import uk.gov.mrtm.api.emissionsmonitoringplan.domain.operatordetails.LimitedCompanyOrganisation;
import uk.gov.mrtm.api.emissionsmonitoringplan.domain.operatordetails.OrganisationLegalStatusType;
import uk.gov.mrtm.api.emissionsmonitoringplan.domain.operatordetails.OrganisationStructure;

class RegistryMappingUtilsTest {

    @ParameterizedTest
    @CsvSource({
        "GB,UK",
        "GB-ENG,UK",
        "GB-NIR,UK",
        "GB-SCT,UK",
        "GB-WLS,UK",
        "GR,GR"
    })
    void mapWithRegistryCountryCodes(String input, String expected) {
        assertThat(RegistryMappingUtils.mapWithRegistryCountryCodes(input)).isEqualTo(expected);
    }

    @Test
    void mapCrnJustification() {
        OrganisationStructure partnership = mock(OrganisationStructure.class);
        when(partnership.getLegalStatusType()).thenReturn(OrganisationLegalStatusType.PARTNERSHIP);
        assertThat(RegistryMappingUtils.mapCrnJustification(partnership))
            .isEqualTo(OrganisationLegalStatusType.PARTNERSHIP.getDescription());

        OrganisationStructure other = mock(OrganisationStructure.class);
        when(other.getLegalStatusType()).thenReturn(OrganisationLegalStatusType.LIMITED_COMPANY);
        assertThat(RegistryMappingUtils.mapCrnJustification(other)).isNull();
    }

    @Test
    void mapCompanyRegistrationNumber() {
        LimitedCompanyOrganisation limited = LimitedCompanyOrganisation.builder()
            .legalStatusType(OrganisationLegalStatusType.LIMITED_COMPANY)
            .registrationNumber("123")
            .build();
        assertThat(RegistryMappingUtils.mapCompanyRegistrationNumber(limited)).isEqualTo("123");

        OrganisationStructure partnership = mock(OrganisationStructure.class);
        when(partnership.getLegalStatusType()).thenReturn(OrganisationLegalStatusType.PARTNERSHIP);
        assertThat(RegistryMappingUtils.mapCompanyRegistrationNumber(partnership)).isNull();
    }

    @Test
    void mapAccountHolderType() {
        assertThat(RegistryMappingUtils.mapAccountHolderType(OrganisationLegalStatusType.INDIVIDUAL))
            .isEqualTo("INDIVIDUAL");
        assertThat(RegistryMappingUtils.mapAccountHolderType(OrganisationLegalStatusType.LIMITED_COMPANY))
            .isEqualTo("ORGANISATION");
    }
}
