package uk.gov.mrtm.api.reporting.domain.emissions.fuel;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import uk.gov.mrtm.api.emissionsmonitoringplan.domain.emissions.constants.BioFuelType;
import uk.gov.mrtm.api.emissionsmonitoringplan.domain.emissions.constants.EFuelType;
import uk.gov.mrtm.api.emissionsmonitoringplan.domain.emissions.constants.FossilFuelType;
import uk.gov.mrtm.api.emissionsmonitoringplan.domain.emissions.constants.FuelOrigin;
import uk.gov.mrtm.api.reporting.domain.emissions.fuel.biofuel.AerBioFuels;
import uk.gov.mrtm.api.reporting.domain.emissions.fuel.efuel.AerEFuels;
import uk.gov.mrtm.api.reporting.domain.emissions.fuel.fossil.AerFossilFuels;

class AerFuelsLongDescriptionTest {

    @Test
    void fossilLongDescription_otherAndKnown() {
        assertThat(AerFossilFuels.builder().origin(FuelOrigin.FOSSIL).type(FossilFuelType.HFO).build().getLongDescription())
            .contains(FuelOrigin.FOSSIL.getDescription())
            .contains(FossilFuelType.HFO.getDescription());
        assertThat(AerFossilFuels.builder().origin(FuelOrigin.FOSSIL).type(FossilFuelType.OTHER).name("X").build().getLongDescription())
            .contains("Other Fossil Fuel")
            .contains("X");
    }

    @Test
    void bioAndEFuelLongDescription_otherAndKnown() {
        assertThat(AerBioFuels.builder().origin(FuelOrigin.BIOFUEL).type(BioFuelType.ETHANOL).build().getLongDescription())
            .contains(BioFuelType.ETHANOL.getDescription());
        assertThat(AerBioFuels.builder().origin(FuelOrigin.BIOFUEL).type(BioFuelType.OTHER).name("bio").build().getLongDescription())
            .contains("Other BioFuel")
            .contains("bio");

        assertThat(AerEFuels.builder().origin(FuelOrigin.RFNBO).type(EFuelType.E_H2).build().getLongDescription())
            .contains(EFuelType.E_H2.getDescription());
        assertThat(AerEFuels.builder().origin(FuelOrigin.RFNBO).type(EFuelType.OTHER).name("e").build().getLongDescription())
            .contains("Other e-fuel")
            .contains("e");
    }
}
