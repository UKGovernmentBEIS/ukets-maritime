package uk.gov.mrtm.api.workflow.request.flow.aer.submit.mapper;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.junit.jupiter.MockitoExtension;
import uk.gov.mrtm.api.emissionsmonitoringplan.domain.emissions.EmpShipEmissions;
import uk.gov.mrtm.api.emissionsmonitoringplan.domain.emissions.ShipDetails;
import uk.gov.mrtm.api.emissionsmonitoringplan.domain.emissions.constants.BioFuelType;
import uk.gov.mrtm.api.emissionsmonitoringplan.domain.emissions.constants.DensityMethodBunker;
import uk.gov.mrtm.api.emissionsmonitoringplan.domain.emissions.constants.DensityMethodTank;
import uk.gov.mrtm.api.emissionsmonitoringplan.domain.emissions.constants.EFuelType;
import uk.gov.mrtm.api.emissionsmonitoringplan.domain.emissions.constants.FossilFuelType;
import uk.gov.mrtm.api.emissionsmonitoringplan.domain.emissions.constants.FuelOrigin;
import uk.gov.mrtm.api.emissionsmonitoringplan.domain.emissions.exemptionconditions.ExemptionConditions;
import uk.gov.mrtm.api.emissionsmonitoringplan.domain.emissions.fuel.EmpFuelsAndEmissionsFactors;
import uk.gov.mrtm.api.emissionsmonitoringplan.domain.emissions.fuel.biofuel.EmpBioFuels;
import uk.gov.mrtm.api.emissionsmonitoringplan.domain.emissions.fuel.efuel.EmpEFuels;
import uk.gov.mrtm.api.emissionsmonitoringplan.domain.emissions.fuel.fossil.EmpFossilFuels;
import uk.gov.mrtm.api.emissionsmonitoringplan.domain.emissions.sources.EmissionsSources;
import uk.gov.mrtm.api.emissionsmonitoringplan.domain.emissions.uncertainty.UncertaintyLevel;
import uk.gov.mrtm.api.reporting.domain.Aer;
import uk.gov.mrtm.api.reporting.domain.AerSave;
import uk.gov.mrtm.api.reporting.domain.aggregateddata.AerAggregatedData;
import uk.gov.mrtm.api.reporting.domain.aggregateddata.AerAggregatedDataFuelConsumption;
import uk.gov.mrtm.api.reporting.domain.aggregateddata.AerAggregatedDataFuelOriginTypeName;
import uk.gov.mrtm.api.reporting.domain.aggregateddata.AerShipAggregatedData;
import uk.gov.mrtm.api.reporting.domain.aggregateddata.AerShipAggregatedDataSave;
import uk.gov.mrtm.api.reporting.domain.common.AerPortEmissionsMeasurement;
import uk.gov.mrtm.api.reporting.domain.emissions.AerDerogations;
import uk.gov.mrtm.api.reporting.domain.emissions.AerEmissions;
import uk.gov.mrtm.api.reporting.domain.emissions.AerShipDetails;
import uk.gov.mrtm.api.reporting.domain.emissions.AerShipEmissions;
import uk.gov.mrtm.api.reporting.domain.emissions.AerShipEmissionsSave;
import uk.gov.mrtm.api.reporting.domain.emissions.fuel.AerFuelsAndEmissionsFactors;
import uk.gov.mrtm.api.reporting.domain.emissions.fuel.DataInputType;
import uk.gov.mrtm.api.reporting.domain.emissions.fuel.DataInputTypeSave;
import uk.gov.mrtm.api.reporting.domain.emissions.fuel.biofuel.AerBioFuels;
import uk.gov.mrtm.api.reporting.domain.emissions.fuel.efuel.AerEFuels;
import uk.gov.mrtm.api.reporting.domain.emissions.fuel.fossil.AerFossilFuels;
import uk.gov.mrtm.api.reporting.domain.smf.AerSmf;
import uk.gov.mrtm.api.reporting.domain.smf.AerSmfDetails;
import uk.gov.mrtm.api.reporting.domain.smf.AerSmfPurchase;
import uk.gov.mrtm.api.reporting.domain.smf.AerSmfPurchaseSave;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
class AerMapperTest {

    private final AerMapper mapper = Mappers.getMapper(AerMapper.class);

    @Test
    void aerShipEmissionsSaveSetToAerShipEmissionsSet() {
        AerShipEmissionsSave shipToSave1 = createAerShipEmissionsSave("1");
        AerShipEmissionsSave shipToSave2 = createAerShipEmissionsSave("2");
        AerShipEmissionsSave shipToSave4 = createAerShipEmissionsSave("4");

        Set<AerShipEmissionsSave> shipsToSave = Set.of(shipToSave1, shipToSave2, shipToSave4);

        AerShipEmissions savedShip1 = createAerShipEmissions("1");
        AerShipEmissions savedShip3 = createAerShipEmissions("3");
        AerShipEmissions savedShip2 = AerShipEmissions.builder()
            .dataInputType(DataInputType.MANUAL)
            .details(shipToSave2.getDetails())
            .uniqueIdentifier(shipToSave2.getUniqueIdentifier())
            .fuelsAndEmissionsFactors(shipToSave2.getFuelsAndEmissionsFactors())
            .emissionsSources(shipToSave2.getEmissionsSources())
            .uncertaintyLevel(shipToSave2.getUncertaintyLevel())
            .derogations(shipToSave2.getDerogations())
            .build();
        AerShipEmissions savedShip4 = AerShipEmissions.builder()
            .dataInputType(DataInputType.FETCH_FROM_EMP)
            .details(shipToSave4.getDetails())
            .uniqueIdentifier(shipToSave4.getUniqueIdentifier())
            .fuelsAndEmissionsFactors(shipToSave4.getFuelsAndEmissionsFactors())
            .emissionsSources(shipToSave4.getEmissionsSources())
            .uncertaintyLevel(shipToSave4.getUncertaintyLevel())
            .derogations(shipToSave4.getDerogations())
            .build();

        Set<AerShipEmissions> savedShips = Set.of(savedShip1, savedShip3, savedShip4);

        Set<AerShipEmissions> expectedShips = Set.of(savedShip1, savedShip2, savedShip4);

        Aer existingAer = Aer.builder().emissions(AerEmissions.builder().ships(savedShips).build()).build();
        Set<AerShipEmissions> actualShips = mapper.aerShipEmissionsSaveSetToAerShipEmissionsSet(shipsToSave, existingAer);

        assertEquals(expectedShips, actualShips);
    }

    @Test
    void aerShipAggregatedDataSaveSetToAerShipAggregatedDataSet() {
        AerShipAggregatedDataSave dataToSave1 = createAerShipAggregatedDataSave("1", false);
        AerShipAggregatedDataSave dataToSave2 = createAerShipAggregatedDataSave("2", true);
        AerShipAggregatedDataSave dataToSave5 = createAerShipAggregatedDataSave("5", true);
        AerShipAggregatedDataSave dataToSave6 = createAerShipAggregatedDataSave("6", false);

        Set<AerShipAggregatedDataSave> dataToSave = Set.of(dataToSave1, dataToSave2, dataToSave5, dataToSave6);

        AerShipAggregatedData savedData1 = createAerShipAggregatedData("1", false);
        AerShipAggregatedData savedData2 = AerShipAggregatedData.builder()
            .dataInputType(DataInputType.MANUAL)
            .uniqueIdentifier(dataToSave2.getUniqueIdentifier())
            .isFromFetch(dataToSave2.isFromFetch())
            .imoNumber(dataToSave2.getImoNumber())
            .fuelConsumptions(dataToSave2.getFuelConsumptions())
            .build();
        AerShipAggregatedData savedData3 = createAerShipAggregatedData("3", true);
        AerShipAggregatedData savedData4 = createAerShipAggregatedData("4", false);
        AerShipAggregatedData savedData5 = AerShipAggregatedData.builder()
            .dataInputType(DataInputType.MANUAL)
            .uniqueIdentifier(dataToSave5.getUniqueIdentifier())
            .isFromFetch(dataToSave5.isFromFetch())
            .imoNumber(dataToSave5.getImoNumber())
            .fuelConsumptions(dataToSave5.getFuelConsumptions())
            .build();
        AerShipAggregatedData savedData6 = AerShipAggregatedData.builder()
            .dataInputType(DataInputType.MANUAL)
            .uniqueIdentifier(dataToSave6.getUniqueIdentifier())
            .isFromFetch(dataToSave6.isFromFetch())
            .imoNumber(dataToSave6.getImoNumber())
            .fuelConsumptions(dataToSave6.getFuelConsumptions())
            .build();

        Set<AerShipAggregatedData> savedData = Set.of(savedData1, savedData3, savedData4, savedData5, savedData6);

        Set<AerShipAggregatedData> expectedData = Set.of(savedData2, savedData1, savedData5, savedData6);

        Aer existingAer = Aer.builder().aggregatedData(AerAggregatedData.builder().emissions(savedData).build()).build();
        Set<AerShipAggregatedData> actualShips = mapper.aerShipAggregatedDataSaveSetToAerShipAggregatedDataSet(dataToSave, existingAer);

        assertEquals(expectedData, actualShips);
    }

    @Test
    void aerSmfPurchaseSaveListToAerSmfPurchaseList() {
        UUID id1 = UUID.randomUUID();
        UUID id2 = UUID.randomUUID();
        UUID id3 = UUID.randomUUID();

        AerSmfPurchaseSave dataToSave1 = createAerSmfPurchaseSave(id1);
        AerSmfPurchaseSave dataToSave2 = createAerSmfPurchaseSave(id2);

        List<AerSmfPurchaseSave> dataToSave = List.of(dataToSave1, dataToSave2);

        AerSmfPurchase savedData1 = createAerSmfPurchase(id1);
        AerSmfPurchase savedData3 = createAerSmfPurchase(id3);
        AerSmfPurchase savedData2 = AerSmfPurchase.builder()
            .dataInputType(DataInputType.MANUAL)
            .fuelOriginTypeName(dataToSave2.getFuelOriginTypeName())
            .batchNumber(dataToSave2.getBatchNumber())
            .smfMass(dataToSave2.getSmfMass())
            .co2EmissionFactor(dataToSave2.getCo2EmissionFactor())
            .evidenceFiles(dataToSave2.getEvidenceFiles())
            .uniqueIdentifier(id2)
            .build();

        List<AerSmfPurchase> savedData = List.of(savedData1, savedData3);

        List<AerSmfPurchase> expectedData = List.of(savedData1, savedData2);

        Aer existingAer = Aer.builder().smf(AerSmf.builder().smfDetails(AerSmfDetails.builder().purchases(savedData).build()).build()).build();
        List<AerSmfPurchase> actualShips = mapper.aerSmfPurchaseSaveListToAerSmfPurchaseList(dataToSave, existingAer);

        assertEquals(expectedData, actualShips);
    }

    @Test
    void createAerFuelsAndEmissionsFactors_mapsAllFuelTypes() {
        EmpFossilFuels fossil = EmpFossilFuels.builder()
            .type(FossilFuelType.HFO)
            .origin(FuelOrigin.FOSSIL)
            .carbonDioxide(new BigDecimal("3.114"))
            .methane(BigDecimal.ONE)
            .nitrousOxide(BigDecimal.ONE)
            .sustainableFraction(BigDecimal.ZERO)
            .uniqueIdentifier(UUID.randomUUID())
            .densityMethodBunker(DensityMethodBunker.FUEL_SUPPLIER)
            .densityMethodTank(DensityMethodTank.MEASUREMENT_SYSTEMS)
            .build();
        EmpEFuels eFuel = EmpEFuels.builder()
            .type(EFuelType.E_DIESEL)
            .origin(FuelOrigin.RFNBO)
            .carbonDioxide(BigDecimal.ONE)
            .methane(BigDecimal.ONE)
            .nitrousOxide(BigDecimal.ONE)
            .sustainableFraction(BigDecimal.ZERO)
            .uniqueIdentifier(UUID.randomUUID())
            .densityMethodBunker(DensityMethodBunker.FUEL_SUPPLIER)
            .densityMethodTank(DensityMethodTank.MEASUREMENT_SYSTEMS)
            .build();
        EmpBioFuels bioFuel = EmpBioFuels.builder()
            .type(BioFuelType.BIO_METHANOL)
            .origin(FuelOrigin.BIOFUEL)
            .carbonDioxide(BigDecimal.ONE)
            .methane(BigDecimal.ONE)
            .nitrousOxide(BigDecimal.ONE)
            .sustainableFraction(BigDecimal.ZERO)
            .uniqueIdentifier(UUID.randomUUID())
            .densityMethodBunker(DensityMethodBunker.FUEL_SUPPLIER)
            .densityMethodTank(DensityMethodTank.MEASUREMENT_SYSTEMS)
            .build();

        assertThat(mapper.createAerFuelsAndEmissionsFactors(fossil)).isInstanceOf(AerFossilFuels.class);
        assertThat(mapper.createAerFuelsAndEmissionsFactors(eFuel)).isInstanceOf(AerEFuels.class);
        assertThat(mapper.createAerFuelsAndEmissionsFactors(bioFuel)).isInstanceOf(AerBioFuels.class);
    }

    @Test
    void empFuelsAndEmissionsFactorsSetToAerFuelsAndEmissionsFactorsSet_nullAndMapped() {
        assertNull(mapper.empFuelsAndEmissionsFactorsSetToAerFuelsAndEmissionsFactorsSet(null));

        EmpFossilFuels fossil = EmpFossilFuels.builder()
            .type(FossilFuelType.MGO)
            .origin(FuelOrigin.FOSSIL)
            .carbonDioxide(new BigDecimal("3.206"))
            .methane(BigDecimal.ONE)
            .nitrousOxide(BigDecimal.ONE)
            .sustainableFraction(BigDecimal.ZERO)
            .uniqueIdentifier(UUID.randomUUID())
            .densityMethodBunker(DensityMethodBunker.FUEL_SUPPLIER)
            .densityMethodTank(DensityMethodTank.MEASUREMENT_SYSTEMS)
            .build();
        Set<EmpFuelsAndEmissionsFactors> empFuels = new LinkedHashSet<>();
        empFuels.add(fossil);

        Set<AerFuelsAndEmissionsFactors> aerFuels =
            mapper.empFuelsAndEmissionsFactorsSetToAerFuelsAndEmissionsFactorsSet(empFuels);

        assertThat(aerFuels).hasSize(1);
        assertThat(aerFuels.iterator().next()).isInstanceOf(AerFossilFuels.class);
    }

    @Test
    void conversionMethods_returnNullForNullInput() {
        assertNull(mapper.aerShipEmissionsSaveSetToAerShipEmissionsSet(null, Aer.builder().build()));
        assertNull(mapper.aerShipAggregatedDataSaveSetToAerShipAggregatedDataSet(null, Aer.builder().build()));
        assertNull(mapper.aerSmfPurchaseSaveListToAerSmfPurchaseList(null, Aer.builder().build()));
    }

    @Test
    void aerShipEmissionsSaveSetToAerShipEmissionsSet_filtersNullDetailsAndSkipsNullImoExisting() {
        AerShipEmissionsSave withDetails = createAerShipEmissionsSave("10");
        AerShipEmissionsSave withoutDetails = AerShipEmissionsSave.builder()
            .details(null)
            .uniqueIdentifier(UUID.randomUUID())
            .dataInputType(DataInputTypeSave.MANUAL)
            .build();

        AerShipEmissions existingWithoutImo = AerShipEmissions.builder()
            .dataInputType(DataInputType.EXTERNAL_PROVIDER)
            .details(AerShipDetails.builder().imoNumber(null).build())
            .uniqueIdentifier(UUID.randomUUID())
            .build();
        AerShipEmissions existingNullDetails = AerShipEmissions.builder()
            .dataInputType(DataInputType.EXTERNAL_PROVIDER)
            .details(null)
            .uniqueIdentifier(UUID.randomUUID())
            .build();

        Aer existingAer = Aer.builder()
            .emissions(AerEmissions.builder()
                .ships(Set.of(existingWithoutImo, existingNullDetails))
                .build())
            .build();

        Set<AerShipEmissions> actual = mapper.aerShipEmissionsSaveSetToAerShipEmissionsSet(
            Set.of(withDetails, withoutDetails), existingAer);

        assertThat(actual).hasSize(1);
        assertThat(actual.iterator().next().getDetails().getImoNumber()).isEqualTo("10");
        assertThat(actual.iterator().next().getDataInputType()).isEqualTo(DataInputType.MANUAL);
    }

    @Test
    void aerShipAggregatedDataSaveSetToAerShipAggregatedDataSet_filtersNullImo() {
        AerShipAggregatedDataSave valid = createAerShipAggregatedDataSave("20", false);
        AerShipAggregatedDataSave invalid = AerShipAggregatedDataSave.builder()
            .uniqueIdentifier(UUID.randomUUID())
            .isFromFetch(false)
            .imoNumber(null)
            .dataInputType(DataInputTypeSave.MANUAL)
            .fuelConsumptions(Set.of(mock(AerAggregatedDataFuelConsumption.class)))
            .build();

        Set<AerShipAggregatedData> actual = mapper.aerShipAggregatedDataSaveSetToAerShipAggregatedDataSet(
            Set.of(valid, invalid), Aer.builder().build());

        assertThat(actual).hasSize(1);
        assertThat(actual.iterator().next().getImoNumber()).isEqualTo("20");
    }

    @Test
    void aerSmfPurchaseSaveListToAerSmfPurchaseList_filtersNullUniqueIdentifier() {
        UUID id = UUID.randomUUID();
        AerSmfPurchaseSave valid = createAerSmfPurchaseSave(id);
        AerSmfPurchaseSave invalid = AerSmfPurchaseSave.builder()
            .uniqueIdentifier(null)
            .dataInputType(DataInputTypeSave.MANUAL)
            .build();

        List<AerSmfPurchase> actual = mapper.aerSmfPurchaseSaveListToAerSmfPurchaseList(
            List.of(valid, invalid), Aer.builder().build());

        assertThat(actual).hasSize(1);
        assertThat(actual.get(0).getUniqueIdentifier()).isEqualTo(id);
    }

    @Test
    void toAer_copiesThirdPartyDataProviderNameWhenExistingPresent() {
        Aer existingAer = Aer.builder().thirdPartyDataProviderName("provider-x").build();

        Aer mapped = mapper.toAer(AerSave.builder().build(), existingAer);
        assertThat(mapped.getThirdPartyDataProviderName()).isEqualTo("provider-x");

        Aer mappedWithoutExisting = mapper.toAer(AerSave.builder().build(), null);
        assertNull(mappedWithoutExisting.getThirdPartyDataProviderName());
    }

    @Test
    void createAerFuelsAndEmissionsFactors_unknownType_throws() {
        EmpFuelsAndEmissionsFactors unknown = new EmpFuelsAndEmissionsFactors() {
            @Override
            public String getTypeAsString() {
                return "X";
            }

            @Override
            public String getLongDescription() {
                return "X";
            }
        };
        org.junit.jupiter.api.Assertions.assertThrows(IllegalStateException.class,
            () -> mapper.createAerFuelsAndEmissionsFactors(unknown));
        assertNull(mapper.empFuelsAndEmissionsFactorsSetToAerFuelsAndEmissionsFactorsSet(null));
    }

    @Test
    void aerShipEmissionsSaveSetToAerShipEmissionsSet_keepsExternalProviderExistingShip() {
        AerShipEmissions existingExternal = createAerShipEmissions("99");
        AerShipEmissionsSave save = createAerShipEmissionsSave("99");
        Aer existingAer = Aer.builder()
            .emissions(AerEmissions.builder().ships(Set.of(existingExternal)).build())
            .build();

        Set<AerShipEmissions> actual = mapper.aerShipEmissionsSaveSetToAerShipEmissionsSet(Set.of(save), existingAer);

        assertThat(actual).containsExactly(existingExternal);
    }

    @Test
    void aerShipAggregatedDataSaveSetToAerShipAggregatedDataSet_keepsExternalWhenNotFromFetch() {
        AerShipAggregatedData existingExternal = createAerShipAggregatedData("55", false);
        AerShipAggregatedDataSave save = createAerShipAggregatedDataSave("55", false);
        Aer existingAer = Aer.builder()
            .aggregatedData(AerAggregatedData.builder().emissions(Set.of(existingExternal)).build())
            .build();

        Set<AerShipAggregatedData> actual =
            mapper.aerShipAggregatedDataSaveSetToAerShipAggregatedDataSet(Set.of(save), existingAer);

        assertThat(actual).containsExactly(existingExternal);
    }

    @Test
    void empShipEmissionsToAerShipEmissions_setsAllYearAndDerogations() {
        EmpShipEmissions empShip = EmpShipEmissions.builder()
            .details(ShipDetails.builder().imoNumber("1234567").name("ship").build())
            .uniqueIdentifier(UUID.randomUUID())
            .fuelsAndEmissionsFactors(Collections.emptySet())
            .emissionsSources(Collections.emptySet())
            .uncertaintyLevel(Collections.emptySet())
            .measurements(Collections.emptySet())
            .exemptionConditions(ExemptionConditions.builder().exist(true).minVoyages(301).build())
            .build();

        AerShipEmissions aerShip = mapper.empShipEmissionsToAerShipEmissions(empShip);

        assertTrue(aerShip.getDetails().isAllYear());
        assertThat(aerShip.getDataInputType()).isEqualTo(DataInputType.FETCH_FROM_EMP);
        assertThat(aerShip.getDerogations().getExceptionFromPerVoyageMonitoring()).isTrue();
    }

    private AerSmfPurchase createAerSmfPurchase(UUID uniqueIdentifier) {
        return AerSmfPurchase.builder()
            .dataInputType(DataInputType.EXTERNAL_PROVIDER)
            .fuelOriginTypeName(mock(AerAggregatedDataFuelOriginTypeName.class))
            .batchNumber("batchNumber" + uniqueIdentifier)
            .smfMass(mock(BigDecimal.class))
            .co2EmissionFactor(mock(BigDecimal.class))
            .evidenceFiles(Set.of(mock(UUID.class)))
            .uniqueIdentifier(uniqueIdentifier)
            .build();
    }

    private AerSmfPurchaseSave createAerSmfPurchaseSave(UUID uniqueIdentifier) {
        return AerSmfPurchaseSave.builder()
            .fuelOriginTypeName(mock(AerAggregatedDataFuelOriginTypeName.class))
            .batchNumber("batchNumber" + uniqueIdentifier)
            .dataInputType(DataInputTypeSave.MANUAL)
            .smfMass(mock(BigDecimal.class))
            .co2EmissionFactor(mock(BigDecimal.class))
            .evidenceFiles(Set.of(mock(UUID.class)))
            .uniqueIdentifier(uniqueIdentifier)
            .build();
    }

    private AerShipAggregatedData createAerShipAggregatedData(String imoNumber, boolean isFromFetch) {
        return AerShipAggregatedData.builder()
            .dataInputType(DataInputType.EXTERNAL_PROVIDER)
            .uniqueIdentifier(mock(UUID.class))
            .isFromFetch(isFromFetch)
            .imoNumber(imoNumber)
            .fuelConsumptions(Set.of(mock(AerAggregatedDataFuelConsumption.class)))
            .emissionsWithinUKPorts(mock(AerPortEmissionsMeasurement.class))
            .emissionsBetweenUKPorts(mock(AerPortEmissionsMeasurement.class))
            .emissionsBetweenUKAndNIVoyages(mock(AerPortEmissionsMeasurement.class))
            .totalEmissionsFromVoyagesAndPorts(mock(AerPortEmissionsMeasurement.class))
            .lessVoyagesInNorthernIrelandDeduction(mock(AerPortEmissionsMeasurement.class))
            .totalShipEmissions(mock(BigDecimal.class))
            .surrenderEmissions(mock(BigDecimal.class))
            .build();
    }

    private AerShipAggregatedDataSave createAerShipAggregatedDataSave(String imoNumber, boolean isFromFetch) {
        return AerShipAggregatedDataSave.builder()
            .uniqueIdentifier(mock(UUID.class))
            .isFromFetch(isFromFetch)
            .imoNumber(imoNumber)
            .dataInputType(DataInputTypeSave.MANUAL)
            .fuelConsumptions(Set.of(mock(AerAggregatedDataFuelConsumption.class)))
            .build();
    }

    private AerShipEmissionsSave createAerShipEmissionsSave(String imoNumber) {
        return AerShipEmissionsSave.builder()
            .details(AerShipDetails.builder().imoNumber(imoNumber).build())
            .uniqueIdentifier(mock(UUID.class))
            .dataInputType(DataInputTypeSave.MANUAL)
            .fuelsAndEmissionsFactors(Set.of(mock(AerFuelsAndEmissionsFactors.class)))
            .emissionsSources(Set.of(mock(EmissionsSources.class)))
            .uncertaintyLevel(Set.of(mock(UncertaintyLevel.class)))
            .derogations(mock(AerDerogations.class))
            .build();
    }

    private AerShipEmissions createAerShipEmissions(String imoNumber) {
        return AerShipEmissions.builder()
            .dataInputType(DataInputType.EXTERNAL_PROVIDER)
            .details(AerShipDetails.builder().imoNumber(imoNumber).build())
            .uniqueIdentifier(mock(UUID.class))
            .fuelsAndEmissionsFactors(Set.of(mock(AerFuelsAndEmissionsFactors.class)))
            .emissionsSources(Set.of(mock(EmissionsSources.class)))
            .uncertaintyLevel(Set.of(mock(UncertaintyLevel.class)))
            .derogations(mock(AerDerogations.class))
            .build();
    }
}