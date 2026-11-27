package uk.gov.mrtm.api.workflow.request.flow.aer.common.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import uk.gov.mrtm.api.emissionsmonitoringplan.domain.emissions.constants.FossilFuelType;
import uk.gov.mrtm.api.emissionsmonitoringplan.domain.emissions.constants.FuelOrigin;
import uk.gov.mrtm.api.emissionsmonitoringplan.domain.emissions.fuel.fossil.FuelOriginFossilTypeName;
import uk.gov.mrtm.api.reporting.domain.common.AerFuelConsumption;
import uk.gov.mrtm.api.reporting.domain.emissions.fuel.fossil.AerFossilFuels;
import uk.gov.mrtm.api.reporting.enumeration.MeasuringUnit;

class AerEmissionsCalculatorUtilsTest {

    @Test
    void getOrDefaultBigDecimal() {
        assertThat(AerEmissionsCalculatorUtils.getOrDefaultBigDecimal(null)).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(AerEmissionsCalculatorUtils.getOrDefaultBigDecimal(new BigDecimal("2")))
            .isEqualByComparingTo("2");
    }

    @Test
    void applyEmissionReduction() {
        assertThat(AerEmissionsCalculatorUtils.applyEmissionReduction(new BigDecimal("100"), new BigDecimal("0.1")))
            .isEqualByComparingTo("90");
    }

    @Test
    void getTotalFuelConsumption_forTonsAndCubicMetres() {
        AerFuelConsumption tons = AerFuelConsumption.builder()
            .measuringUnit(MeasuringUnit.TONNES)
            .amount(new BigDecimal("10"))
            .build();
        assertThat(AerEmissionsCalculatorUtils.getTotalFuelConsumption(tons))
            .isEqualByComparingTo("10.00000");

        AerFuelConsumption cubic = AerFuelConsumption.builder()
            .measuringUnit(MeasuringUnit.M3)
            .amount(new BigDecimal("2"))
            .fuelDensity(new BigDecimal("1.5"))
            .build();
        assertThat(AerEmissionsCalculatorUtils.getTotalFuelConsumption(cubic))
            .isEqualByComparingTo("3.00000");
    }

    @Test
    void filterFuelAndEmissionsFactors_matchesByUniqueName() {
        AerFossilFuels fuels = AerFossilFuels.builder()
            .origin(FuelOrigin.FOSSIL)
            .type(FossilFuelType.HFO)
            .name(null)
            .build();
        FuelOriginFossilTypeName fuelOrigin = FuelOriginFossilTypeName.builder()
            .origin(FuelOrigin.FOSSIL)
            .type(FossilFuelType.HFO)
            .name(null)
            .build();

        assertThat(AerEmissionsCalculatorUtils.filterFuelAndEmissionsFactors(fuels, fuelOrigin)).isTrue();
    }

    @Test
    void sumAndScale() {
        assertThat(AerEmissionsCalculatorUtils.sumAndScale(
            new BigDecimal("1.1"), new BigDecimal("2.2"), new BigDecimal("3.3")))
            .isEqualByComparingTo("6.6000000");
    }

    @Test
    void calculateCo2N2oCh4() {
        AerFossilFuels fuels = AerFossilFuels.builder()
            .carbonDioxide(new BigDecimal("3"))
            .nitrousOxide(new BigDecimal("0.1"))
            .methane(new BigDecimal("0.2"))
            .build();

        assertThat(AerEmissionsCalculatorUtils.calculateCo2(new BigDecimal("2"), new BigDecimal("0.5"), fuels))
            .isEqualByComparingTo("3.0");
        assertThat(AerEmissionsCalculatorUtils.calculateN2o(new BigDecimal("2"), new BigDecimal("0.5"), fuels))
            .isEqualByComparingTo(new BigDecimal("2").multiply(new BigDecimal("0.5"))
                .multiply(new BigDecimal("0.1")).multiply(new BigDecimal("265")));
        assertThat(AerEmissionsCalculatorUtils.calculateCh4(
            new BigDecimal("2"), new BigDecimal("0.5"), fuels, new BigDecimal("0.1")))
            .isEqualByComparingTo(
                new BigDecimal("2").multiply(new BigDecimal("0.5")).multiply(new BigDecimal("0.2"))
                    .add(new BigDecimal("2").multiply(new BigDecimal("0.1")))
                    .multiply(new BigDecimal("28")));
    }
}
