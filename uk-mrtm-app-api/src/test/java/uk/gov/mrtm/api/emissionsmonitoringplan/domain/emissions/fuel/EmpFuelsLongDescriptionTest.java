package uk.gov.mrtm.api.emissionsmonitoringplan.domain.emissions.fuel;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import uk.gov.mrtm.api.emissionsmonitoringplan.domain.emissions.constants.BioFuelType;
import uk.gov.mrtm.api.emissionsmonitoringplan.domain.emissions.constants.EFuelType;
import uk.gov.mrtm.api.emissionsmonitoringplan.domain.emissions.constants.FossilFuelType;
import uk.gov.mrtm.api.emissionsmonitoringplan.domain.emissions.constants.FuelOrigin;
import uk.gov.mrtm.api.emissionsmonitoringplan.domain.emissions.fuel.biofuel.EmpBioFuels;
import uk.gov.mrtm.api.emissionsmonitoringplan.domain.emissions.fuel.biofuel.FuelOriginBiofuelTypeName;
import uk.gov.mrtm.api.emissionsmonitoringplan.domain.emissions.fuel.efuel.EmpEFuels;
import uk.gov.mrtm.api.emissionsmonitoringplan.domain.emissions.fuel.efuel.FuelOriginEFuelTypeName;
import uk.gov.mrtm.api.emissionsmonitoringplan.domain.emissions.fuel.fossil.EmpFossilFuels;
import uk.gov.mrtm.api.emissionsmonitoringplan.domain.emissions.fuel.fossil.FuelOriginFossilTypeName;

class EmpFuelsLongDescriptionTest {

    @Test
    void empFuels_longDescription_otherAndKnown() {
        assertThat(EmpFossilFuels.builder().origin(FuelOrigin.FOSSIL).type(FossilFuelType.LNG).build().getLongDescription())
            .contains(FossilFuelType.LNG.getDescription());
        assertThat(EmpFossilFuels.builder().origin(FuelOrigin.FOSSIL).type(FossilFuelType.OTHER).name("x").build().getLongDescription())
            .contains("Other Fossil Fuel").contains("x");

        assertThat(EmpBioFuels.builder().origin(FuelOrigin.BIOFUEL).type(BioFuelType.HVO).build().getLongDescription())
            .contains(BioFuelType.HVO.getDescription());
        assertThat(EmpBioFuels.builder().origin(FuelOrigin.BIOFUEL).type(BioFuelType.OTHER).name("b").build().getLongDescription())
            .contains("Other BioFuel");

        assertThat(EmpEFuels.builder().origin(FuelOrigin.RFNBO).type(EFuelType.E_LNG).build().getLongDescription())
            .contains(EFuelType.E_LNG.getDescription());
        assertThat(EmpEFuels.builder().origin(FuelOrigin.RFNBO).type(EFuelType.OTHER).name("e").build().getLongDescription())
            .contains("Other e-fuel");
    }

    @Test
    void fuelOriginTypeNames_longDescription_otherAndKnown() {
        assertThat(FuelOriginFossilTypeName.builder().origin(FuelOrigin.FOSSIL).type(FossilFuelType.HFO).build().getLongDescription())
            .contains(FossilFuelType.HFO.getDescription());
        assertThat(FuelOriginFossilTypeName.builder().origin(FuelOrigin.FOSSIL).type(FossilFuelType.OTHER).name("o").build().getLongDescription())
            .contains("Other Fossil Fuel");

        assertThat(FuelOriginBiofuelTypeName.builder().origin(FuelOrigin.BIOFUEL).type(BioFuelType.ETHANOL).build().getLongDescription())
            .contains(BioFuelType.ETHANOL.getDescription());
        assertThat(FuelOriginBiofuelTypeName.builder().origin(FuelOrigin.BIOFUEL).type(BioFuelType.OTHER).name("o").build().getLongDescription())
            .contains("Other BioFuel");

        assertThat(FuelOriginEFuelTypeName.builder().origin(FuelOrigin.RFNBO).type(EFuelType.E_DIESEL).build().getLongDescription())
            .contains(EFuelType.E_DIESEL.getDescription());
        assertThat(FuelOriginEFuelTypeName.builder().origin(FuelOrigin.RFNBO).type(EFuelType.OTHER).name("o").build().getLongDescription())
            .contains("Other e-fuel");
    }
}
