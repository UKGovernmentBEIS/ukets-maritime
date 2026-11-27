package uk.gov.mrtm.api.integration.external.emp.transform;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import uk.gov.mrtm.api.emissionsmonitoringplan.domain.EmissionsMonitoringPlanViolation;
import uk.gov.netz.api.common.validation.Violation;

class EmpViolationMapperTest {

    private final EmpViolationMapper mapper = Mappers.getMapper(EmpViolationMapper.class);

    @Test
    void map_withoutData_returnsMessageOnly() {
        EmissionsMonitoringPlanViolation violation = new EmissionsMonitoringPlanViolation(
            "section", EmissionsMonitoringPlanViolation.ViolationMessage.INVALID_IMO_NUMBER);
        violation.setData(null);
        assertThat(mapper.map(violation)).isEqualTo(
            EmissionsMonitoringPlanViolation.ViolationMessage.INVALID_IMO_NUMBER.getMessage());

        violation.setData(new Object[0]);
        assertThat(mapper.map(violation)).isEqualTo(
            EmissionsMonitoringPlanViolation.ViolationMessage.INVALID_IMO_NUMBER.getMessage());
    }

    @Test
    void map_withData_appendsErrorData() {
        EmissionsMonitoringPlanViolation violation = new EmissionsMonitoringPlanViolation(
            "section", EmissionsMonitoringPlanViolation.ViolationMessage.INVALID_IMO_NUMBER, "123");

        assertThat(mapper.map(violation))
            .contains(EmissionsMonitoringPlanViolation.ViolationMessage.INVALID_IMO_NUMBER.getMessage())
            .contains("ErrorData:")
            .contains("123");
    }

    @Test
    void toViolation_mapsSectionAndMessage() {
        EmissionsMonitoringPlanViolation violation = new EmissionsMonitoringPlanViolation(
            "emissions", EmissionsMonitoringPlanViolation.ViolationMessage.DUPLICATE_EMISSIONS_FUEL_NAME, "a");

        Violation result = mapper.toViolation(violation);

        assertThat(result.getFieldName()).isEqualTo("emissions");
        assertThat(result.getMessage()).contains("ErrorData:");
    }
}
