package uk.gov.mrtm.api.workflow.request.flow.aer.common.utils;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import uk.gov.mrtm.api.reporting.domain.AerTotalReportableEmissions;
import uk.gov.mrtm.api.reporting.domain.common.AerPortEmissionsMeasurement;
import uk.gov.mrtm.api.reporting.domain.totalemissions.AerTotalEmissions;

class AerEmissionsUtilsTest {

    @Test
    void getAerTotalReportableEmissions_mapsAndRoundsNorthernIrelandDeduction() {
        AerTotalEmissions totalEmissions = AerTotalEmissions.builder()
            .totalShipEmissionsSummary(new BigDecimal("10.5"))
            .surrenderEmissionsSummary(new BigDecimal("9.2"))
            .lessVoyagesInNorthernIrelandDeduction(AerPortEmissionsMeasurement.builder()
                .total(new BigDecimal("3.6"))
                .build())
            .build();

        AerTotalReportableEmissions result = AerEmissionsUtils.getAerTotalReportableEmissions(totalEmissions);

        assertThat(result.getTotalEmissions()).isEqualByComparingTo("10.5");
        assertThat(result.getSurrenderEmissions()).isEqualByComparingTo("9.2");
        assertThat(result.getLessVoyagesInNorthernIrelandDeduction()).isEqualByComparingTo("4");
    }
}
