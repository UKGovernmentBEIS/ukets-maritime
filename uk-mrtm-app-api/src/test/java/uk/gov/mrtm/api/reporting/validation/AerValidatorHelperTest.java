package uk.gov.mrtm.api.reporting.validation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import uk.gov.mrtm.api.emissionsmonitoringplan.domain.emissions.constants.BioFuelType;
import uk.gov.mrtm.api.emissionsmonitoringplan.domain.emissions.constants.EFuelType;
import uk.gov.mrtm.api.emissionsmonitoringplan.domain.emissions.constants.FossilFuelType;
import uk.gov.mrtm.api.emissionsmonitoringplan.domain.emissions.constants.FuelOrigin;
import uk.gov.mrtm.api.emissionsmonitoringplan.domain.emissions.fuel.biofuel.FuelOriginBiofuelTypeName;
import uk.gov.mrtm.api.emissionsmonitoringplan.domain.emissions.fuel.efuel.FuelOriginEFuelTypeName;
import uk.gov.mrtm.api.emissionsmonitoringplan.domain.emissions.fuel.fossil.FuelOriginFossilTypeName;
import uk.gov.mrtm.api.emissionsmonitoringplan.domain.emissions.sources.EmissionsSources;
import uk.gov.mrtm.api.emissionsmonitoringplan.domain.emissions.sources.FuelOriginTypeName;
import uk.gov.mrtm.api.reporting.domain.common.AerFuelConsumption;
import uk.gov.mrtm.api.reporting.domain.common.AerPortEmissionsMeasurement;
import uk.gov.mrtm.api.reporting.domain.emissions.AerShipEmissions;
import uk.gov.mrtm.api.reporting.domain.emissions.fuel.AerFuelsAndEmissionsFactors;
import uk.gov.mrtm.api.reporting.domain.emissions.fuel.biofuel.AerBioFuels;
import uk.gov.mrtm.api.reporting.domain.emissions.fuel.efuel.AerEFuels;
import uk.gov.mrtm.api.reporting.domain.emissions.fuel.fossil.AerFossilFuels;
import uk.gov.mrtm.api.reporting.domain.ports.AerPortVisit;
import uk.gov.mrtm.api.reporting.enumeration.PortCodes1;
import uk.gov.mrtm.api.reporting.enumeration.PortCodes2;
import uk.gov.mrtm.api.reporting.enumeration.PortCodesNorthernIreland;
import uk.gov.mrtm.api.reporting.enumeration.PortCountries;
import uk.gov.mrtm.api.workflow.request.flow.aer.common.domain.AerValidationResult;
import uk.gov.mrtm.api.workflow.request.flow.aer.common.domain.AerViolation;

class AerValidatorHelperTest {

    @Test
    void buildFuelOriginTypeNameWithUuid_mapsAllFuelTypes() {
        UUID id = UUID.randomUUID();
        assertThat(AerValidatorHelper.buildFuelOriginTypeNameWithUuid(
            AerFossilFuels.builder().origin(FuelOrigin.FOSSIL).type(FossilFuelType.HFO).uniqueIdentifier(id).build()))
            .isInstanceOf(FuelOriginFossilTypeName.class);
        assertThat(AerValidatorHelper.buildFuelOriginTypeNameWithUuid(
            AerBioFuels.builder().origin(FuelOrigin.BIOFUEL).type(BioFuelType.BIO_METHANOL).uniqueIdentifier(id).build()))
            .isInstanceOf(FuelOriginBiofuelTypeName.class);
        assertThat(AerValidatorHelper.buildFuelOriginTypeNameWithUuid(
            AerEFuels.builder().origin(FuelOrigin.RFNBO).type(EFuelType.E_DIESEL).uniqueIdentifier(id).build()))
            .isInstanceOf(FuelOriginEFuelTypeName.class);
    }

    @Test
    void buildAerFuelOriginTypeNameWithUuid_mapsAllFuelTypes() {
        UUID id = UUID.randomUUID();
        assertThat(AerValidatorHelper.buildAerFuelOriginTypeNameWithUuid(
            FuelOriginFossilTypeName.builder().origin(FuelOrigin.FOSSIL).type(FossilFuelType.MGO).uniqueIdentifier(id).build()))
            .isInstanceOf(uk.gov.mrtm.api.emissionsmonitoringplan.domain.emissions.fuel.fossil.AerFuelOriginFossilTypeName.class);
        assertThat(AerValidatorHelper.buildAerFuelOriginTypeNameWithUuid(
            FuelOriginBiofuelTypeName.builder().origin(FuelOrigin.BIOFUEL).type(BioFuelType.BIO_DIESEL).uniqueIdentifier(id).build()))
            .isInstanceOf(uk.gov.mrtm.api.emissionsmonitoringplan.domain.emissions.fuel.biofuel.AerFuelOriginBiofuelTypeName.class);
        assertThat(AerValidatorHelper.buildAerFuelOriginTypeNameWithUuid(
            FuelOriginEFuelTypeName.builder().origin(FuelOrigin.RFNBO).type(EFuelType.E_H2).uniqueIdentifier(id).build()))
            .isInstanceOf(uk.gov.mrtm.api.emissionsmonitoringplan.domain.emissions.fuel.efuel.AerFuelOriginEFuelTypeName.class);
    }

    @Test
    void getUniqueFuelName_prefersLowercasedNameOtherwiseType() {
        assertThat(AerValidatorHelper.getUniqueFuelName("Other", "HFO")).isEqualTo("other");
        assertThat(AerValidatorHelper.getUniqueFuelName(null, "HFO")).isEqualTo("HFO");
    }

    @Test
    void extractAerViolations_returnsOnlyInvalidResults() {
        AerViolation violation = new AerViolation("X", AerViolation.ViolationMessage.SHIP_NOT_FOUND_IN_LIST_OF_SHIPS, "1");
        Object[] extracted = AerValidatorHelper.extractAerViolations(List.of(
            AerValidationResult.builder().valid(true).build(),
            AerValidationResult.builder().valid(false).aerViolations(List.of(violation)).build()
        ));
        assertThat(extracted).containsExactly(violation);
    }

    @Test
    void validateVisit_addsViolationsForInvalidPortAndCountry() {
        List<AerViolation> violations = new ArrayList<>();
        AerValidatorHelper.validateVisit(
            AerPortVisit.builder().port("INVALID").country(PortCountries.GB).build(),
            violations, AerPortVisit.class);
        assertThat(violations).isNotEmpty();

        List<AerViolation> countryViolations = new ArrayList<>();
        AerValidatorHelper.validateVisit(
            AerPortVisit.builder().port(PortCodes1.GBABD.name()).country(PortCountries.US).build(),
            countryViolations, AerPortVisit.class);
        assertThat(countryViolations).extracting(AerViolation::getMessage)
            .contains(AerViolation.ViolationMessage.PORT_VISIT_INVALID_PORT_COUNTRY.getMessage());
    }

    @Test
    void validateArrivalAndDepartureYear_addsMismatchViolations() {
        List<AerViolation> violations = new ArrayList<>();
        AerValidatorHelper.validateArrivalAndDepartureYear(2024, 2023, 2025, violations, AerPortVisit.class);
        assertThat(violations).hasSize(2);
    }

    @Test
    void validateDirectEmissionsOrFuelConsumptionsExist_whenBothMissing_addsViolation() {
        List<AerViolation> violations = new ArrayList<>();
        AerValidatorHelper.validateDirectEmissionsOrFuelConsumptionsExist(Set.of(), null, violations, AerPortVisit.class);
        assertThat(violations).hasSize(1);

        List<AerViolation> noViolations = new ArrayList<>();
        AerValidatorHelper.validateDirectEmissionsOrFuelConsumptionsExist(
            Set.of(AerFuelConsumption.builder().build()), null, noViolations, AerPortVisit.class);
        assertThat(noViolations).isEmpty();
    }

    @Test
    void validateEmissionsInputIsPositiveOrZero_detectsNegatives() {
        List<AerViolation> violations = new ArrayList<>();
        AerValidatorHelper.validateEmissionsInputIsPositiveOrZero(
            AerPortEmissionsMeasurement.builder()
                .co2(new BigDecimal("-1"))
                .ch4(BigDecimal.ZERO)
                .n2o(BigDecimal.ZERO)
                .build(),
            violations, AerPortVisit.class);
        assertThat(violations).hasSize(1);

        List<AerViolation> ok = new ArrayList<>();
        AerValidatorHelper.validateEmissionsInputIsPositiveOrZero(null, ok, AerPortVisit.class);
        assertThat(ok).isEmpty();
    }

    @Test
    void validateShipExistsInListOfShips_whenNull_addsViolation() {
        List<AerViolation> violations = new ArrayList<>();
        AerValidatorHelper.validateShipExistsInListOfShips(null, "1234567", violations, "AerPort");
        assertThat(violations).hasSize(1);

        List<AerViolation> ok = new ArrayList<>();
        AerValidatorHelper.validateShipExistsInListOfShips(AerShipEmissions.builder().build(), "1234567", ok, "AerPort");
        assertThat(ok).isEmpty();
    }

    @Test
    void buildFuelOriginTypeNameWithUuid_unknownType_throws() {
        AerFuelsAndEmissionsFactors unknownFuel = new AerFuelsAndEmissionsFactors() {
                @Override
                public String getTypeAsString() {
                    return "X";
                }

                @Override
                public String getLongDescription() {
                    return "X";
                }
            };

        assertThatThrownBy(() -> AerValidatorHelper.buildFuelOriginTypeNameWithUuid(unknownFuel))
            .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void validateVisit_whenPortAndCountryMatch_noViolation() {
        List<AerViolation> violations = new ArrayList<>();
        AerValidatorHelper.validateVisit(
            AerPortVisit.builder().port(PortCodes1.GBABD.name()).country(PortCodes1.GBABD.getCountry()).build(),
            violations, AerPortVisit.class);
        assertThat(violations).isEmpty();
    }

    @Test
    void validateVisit_whenNorthernIrelandPortCountryMismatch_addsViolation() {
        List<AerViolation> violations = new ArrayList<>();
        AerValidatorHelper.validateVisit(
            AerPortVisit.builder()
                .port(PortCodesNorthernIreland.GBBEL.name())
                .country(PortCountries.US)
                .build(),
            violations, AerPortVisit.class);
        assertThat(violations).extracting(AerViolation::getMessage)
            .contains(AerViolation.ViolationMessage.PORT_VISIT_INVALID_PORT_COUNTRY.getMessage());
    }

    @Test
    void validateArrivalAndDepartureYear_whenMatch_noViolation() {
        List<AerViolation> violations = new ArrayList<>();
        AerValidatorHelper.validateArrivalAndDepartureYear(2025, 2025, 2025, violations, AerPortVisit.class);
        assertThat(violations).isEmpty();
    }

    @Test
    void validateEmissionsInputIsPositiveOrZero_whenCh4OrN2oNegative_addsViolation() {
        List<AerViolation> ch4 = new ArrayList<>();
        AerValidatorHelper.validateEmissionsInputIsPositiveOrZero(
            AerPortEmissionsMeasurement.builder().co2(BigDecimal.ZERO).ch4(new BigDecimal("-0.1")).n2o(BigDecimal.ZERO).build(),
            ch4, AerPortVisit.class);
        assertThat(ch4).hasSize(1);

        List<AerViolation> n2o = new ArrayList<>();
        AerValidatorHelper.validateEmissionsInputIsPositiveOrZero(
            AerPortEmissionsMeasurement.builder().co2(BigDecimal.ZERO).ch4(BigDecimal.ZERO).n2o(new BigDecimal("-1")).build(),
            n2o, AerPortVisit.class);
        assertThat(n2o).hasSize(1);
    }

    @Test
    void buildAerFuelOriginTypeNameWithUuid_unknownType_throws() {
        FuelOriginTypeName unknownFuelOrigin = new FuelOriginTypeName() {
            @Override
            public String getTypeAsString() {
                return "X";
            }

            @Override
            public String getLongDescription() {
                return "X";
            }
        };

        assertThatThrownBy(() -> AerValidatorHelper.buildAerFuelOriginTypeNameWithUuid(unknownFuelOrigin))
            .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void validateVisit_whenPortCodes2CountryMismatch_addsViolation() {
        List<AerViolation> violations = new ArrayList<>();
        AerValidatorHelper.validateVisit(
            AerPortVisit.builder().port(PortCodes2.GRAMR.name()).country(PortCountries.US).build(),
            violations, AerPortVisit.class);
        assertThat(violations).extracting(AerViolation::getMessage)
            .contains(AerViolation.ViolationMessage.PORT_VISIT_INVALID_PORT_COUNTRY.getMessage());
    }

    @Test
    void validateVisit_whenNotApplicablePort_skipsCountryCheck() {
        List<AerViolation> violations = new ArrayList<>();
        AerValidatorHelper.validateVisit(
            AerPortVisit.builder().port(PortCodes1.NOT_APPLICABLE.name()).country(PortCountries.US).build(),
            violations, AerPortVisit.class);
        assertThat(violations).isEmpty();
    }

    @Test
    void validateDirectEmissionsOrFuelConsumptionsExist_whenDirectEmissionsPresent_noViolation() {
        List<AerViolation> violations = new ArrayList<>();
        AerValidatorHelper.validateDirectEmissionsOrFuelConsumptionsExist(
            Set.of(),
            AerPortEmissionsMeasurement.builder().co2(BigDecimal.ONE).ch4(BigDecimal.ZERO).n2o(BigDecimal.ZERO).build(),
            violations, AerPortVisit.class);
        assertThat(violations).isEmpty();
    }

    @Test
    void validateFuelConsumptions_matchesAndMismatches() {
        UUID fuelId = UUID.randomUUID();
        FuelOriginFossilTypeName fuel = FuelOriginFossilTypeName.builder()
            .origin(FuelOrigin.FOSSIL)
            .type(FossilFuelType.HFO)
            .methaneSlip(new BigDecimal("1.7"))
            .uniqueIdentifier(fuelId)
            .build();
        AerShipEmissions ship = AerShipEmissions.builder()
            .emissionsSources(Set.of(
                EmissionsSources.builder()
                    .name("Main")
                    .fuelDetails(Set.of(fuel))
                    .build()))
            .build();

        List<AerViolation> ok = new ArrayList<>();
        AerValidatorHelper.validateFuelConsumptions(ship, Set.of(
            AerFuelConsumption.builder().name("Main").fuelOriginTypeName(fuel).build()), ok, AerPortVisit.class);
        assertThat(ok).isEmpty();

        List<AerViolation> mismatch = new ArrayList<>();
        AerValidatorHelper.validateFuelConsumptions(ship, Set.of(
            AerFuelConsumption.builder()
                .name("Main")
                .fuelOriginTypeName(FuelOriginFossilTypeName.builder()
                    .origin(FuelOrigin.FOSSIL)
                    .type(FossilFuelType.MGO)
                    .methaneSlip(new BigDecimal("0.2"))
                    .uniqueIdentifier(UUID.randomUUID())
                    .build())
                .build()), mismatch, AerPortVisit.class);
        assertThat(mismatch).hasSize(1);
    }
}
