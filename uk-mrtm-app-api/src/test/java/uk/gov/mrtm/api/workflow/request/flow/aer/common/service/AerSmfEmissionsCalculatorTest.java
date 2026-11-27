package uk.gov.mrtm.api.workflow.request.flow.aer.common.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import uk.gov.mrtm.api.reporting.domain.Aer;
import uk.gov.mrtm.api.reporting.domain.smf.AerSmf;
import uk.gov.mrtm.api.reporting.domain.smf.AerSmfDetails;
import uk.gov.mrtm.api.reporting.domain.smf.AerSmfPurchase;

@ExtendWith(MockitoExtension.class)
class AerSmfEmissionsCalculatorTest {

    @InjectMocks
    private AerSmfEmissionsCalculator calculator;

    @Test
    void calculateEmissions_whenAerNull_doesNothing() {
        assertDoesNotThrow(() -> calculator.calculateEmissions((Aer) null));
    }

    @Test
    void calculateEmissions_whenSmfNull_doesNothing() {
        Aer aer = Aer.builder().build();

        calculator.calculateEmissions(aer);

        assertThat(aer.getSmf()).isNull();
    }

    @Test
    void calculateEmissions_whenSmfDetailsNull_doesNothing() {
        AerSmf smf = AerSmf.builder().exist(false).build();

        calculator.calculateEmissions(smf);

        assertThat(smf.getSmfDetails()).isNull();
    }

    @Test
    void calculateEmissions_calculatesPurchaseAndTotalEmissions() {
        AerSmfPurchase purchase1 = AerSmfPurchase.builder()
            .smfMass(new BigDecimal("2"))
            .co2EmissionFactor(new BigDecimal("3"))
            .build();
        AerSmfPurchase purchase2 = AerSmfPurchase.builder()
            .smfMass(new BigDecimal("4"))
            .co2EmissionFactor(new BigDecimal("1.5"))
            .build();

        AerSmf smf = AerSmf.builder()
            .exist(true)
            .smfDetails(AerSmfDetails.builder()
                .purchases(List.of(purchase1, purchase2))
                .build())
            .build();

        calculator.calculateEmissions(Aer.builder().smf(smf).build());

        assertThat(purchase1.getCo2Emissions())
            .isEqualByComparingTo(new BigDecimal("6").setScale(7, RoundingMode.HALF_UP));
        assertThat(purchase2.getCo2Emissions())
            .isEqualByComparingTo(new BigDecimal("6").setScale(7, RoundingMode.HALF_UP));
        assertThat(smf.getSmfDetails().getTotalSustainableEmissions())
            .isEqualByComparingTo(new BigDecimal("12").setScale(7, RoundingMode.HALF_UP));
    }

    @Test
    void calculateEmissions_withEmptyPurchases_setsZeroTotal() {
        AerSmf smf = AerSmf.builder()
            .exist(true)
            .smfDetails(AerSmfDetails.builder().purchases(List.of()).build())
            .build();

        calculator.calculateEmissions(smf);

        assertThat(smf.getSmfDetails().getTotalSustainableEmissions())
            .isEqualByComparingTo(BigDecimal.ZERO.setScale(7, RoundingMode.HALF_UP));
    }
}
