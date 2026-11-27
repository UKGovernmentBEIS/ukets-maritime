package uk.gov.mrtm.api.integration.external.common.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import uk.gov.mrtm.api.emissionsmonitoringplan.domain.emissions.constants.FuelOrigin;
import uk.gov.mrtm.api.emissionsmonitoringplan.domain.emissions.constants.MonitoringMethod;
import uk.gov.mrtm.api.emissionsmonitoringplan.domain.emissions.fuel.biofuel.FuelOriginBiofuelTypeName;
import uk.gov.mrtm.api.emissionsmonitoringplan.domain.emissions.fuel.efuel.FuelOriginEFuelTypeName;
import uk.gov.mrtm.api.emissionsmonitoringplan.domain.emissions.fuel.fossil.FuelOriginFossilTypeName;
import uk.gov.mrtm.api.emissionsmonitoringplan.domain.emissions.sources.MethaneSlipValueType;
import uk.gov.mrtm.api.emissionsmonitoringplan.domain.emissions.uncertainty.MethodApproach;
import uk.gov.mrtm.api.emissionsmonitoringplan.domain.emissions.uncertainty.UncertaintyLevel;
import uk.gov.mrtm.api.integration.external.emp.domain.shipemissions.ExternalEmpFuelOriginTypeName;
import uk.gov.mrtm.api.integration.external.emp.domain.shipemissions.ExternalEmpUncertaintyLevel;
import uk.gov.mrtm.api.integration.external.emp.enums.ExternalFuelType;

class ExternalCommonMapperTest {

    private ExternalCommonMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new ExternalCommonMapper();
    }

    @Test
    void toFuelOriginTypeName_mapsFossilBioAndEFuelWithSlip() {
        mapper.createFuelTypeUuids(ExternalFuelType.HFO, null);
        mapper.createFuelTypeUuids(ExternalFuelType.BIO_DIESEL, null);
        mapper.createFuelTypeUuids(ExternalFuelType.E_DIESEL, null);
        mapper.createFuelTypeUuids(ExternalFuelType.OTHER, "custom");

        FuelOriginFossilTypeName fossil = (FuelOriginFossilTypeName) mapper.toFuelOriginTypeName(
            ExternalEmpFuelOriginTypeName.builder()
                .fuelOriginCode(FuelOrigin.FOSSIL)
                .fuelTypeCode(ExternalFuelType.HFO)
                .slipPercentage(new BigDecimal("0.031"))
                .build());
        assertThat(fossil.getMethaneSlip()).isEqualByComparingTo("3.1");
        assertThat(fossil.getMethaneSlipValueType()).isEqualTo(MethaneSlipValueType.PRESELECTED);

        FuelOriginBiofuelTypeName bio = (FuelOriginBiofuelTypeName) mapper.toFuelOriginTypeName(
            ExternalEmpFuelOriginTypeName.builder()
                .fuelOriginCode(FuelOrigin.BIOFUEL)
                .fuelTypeCode(ExternalFuelType.BIO_DIESEL)
                .slipPercentage(new BigDecimal("0.015"))
                .build());
        assertThat(bio.getMethaneSlipValueType()).isEqualTo(MethaneSlipValueType.OTHER);

        FuelOriginEFuelTypeName eFuel = (FuelOriginEFuelTypeName) mapper.toFuelOriginTypeName(
            ExternalEmpFuelOriginTypeName.builder()
                .fuelOriginCode(FuelOrigin.RFNBO)
                .fuelTypeCode(ExternalFuelType.E_DIESEL)
                .build());
        assertThat(eFuel.getMethaneSlip()).isNull();
        assertThat(eFuel.getMethaneSlipValueType()).isNull();

        assertThat(mapper.getFuelTypeUuids(ExternalFuelType.OTHER, "custom")).isNotNull();
        assertThat(mapper.getFuelTypeUuids(ExternalFuelType.LNG, null)).isNotNull();
    }

    @Test
    void toUncertaintyLevel_mapsFields() {
        UncertaintyLevel level = mapper.toUncertaintyLevel(ExternalEmpUncertaintyLevel.builder()
            .levelOfUncertaintyTypeCode(MethodApproach.DEFAULT)
            .monitoringMethodCode(MonitoringMethod.DIRECT)
            .shipSpecificUncertainty(new BigDecimal("7.5"))
            .build());

        assertThat(level.getMethodApproach()).isEqualTo(MethodApproach.DEFAULT);
        assertThat(level.getMonitoringMethod()).isEqualTo(MonitoringMethod.DIRECT);
        assertThat(level.getValue()).isEqualByComparingTo("7.5");
    }
}
