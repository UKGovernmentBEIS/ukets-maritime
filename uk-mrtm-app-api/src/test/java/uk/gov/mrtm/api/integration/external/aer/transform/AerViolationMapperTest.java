package uk.gov.mrtm.api.integration.external.aer.transform;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import uk.gov.mrtm.api.workflow.request.flow.aer.common.domain.AerViolation;
import uk.gov.netz.api.common.validation.Violation;

class AerViolationMapperTest {

    private final AerViolationMapper mapper = Mappers.getMapper(AerViolationMapper.class);

    @Test
    void map_withoutData_returnsMessageOnly() {
        AerViolation violation = new AerViolation("section", AerViolation.ViolationMessage.INVALID_IMO_NUMBER);
        violation.setData(null);
        assertThat(mapper.map(violation)).isEqualTo(AerViolation.ViolationMessage.INVALID_IMO_NUMBER.getMessage());

        violation.setData(new Object[0]);
        assertThat(mapper.map(violation)).isEqualTo(AerViolation.ViolationMessage.INVALID_IMO_NUMBER.getMessage());
    }

    @Test
    void map_withData_appendsErrorData() {
        AerViolation violation = new AerViolation("section", AerViolation.ViolationMessage.SHIP_NOT_FOUND_IN_LIST_OF_SHIPS, "imo");
        assertThat(mapper.map(violation)).contains("ErrorData:").contains("imo");
    }

    @Test
    void toViolation_mapsSectionAndMessage() {
        AerViolation violation = new AerViolation("ports", AerViolation.ViolationMessage.NEGATIVE_EMISSIONS_INPUT);
        violation.setData(null);
        Violation result = mapper.toViolation(violation);
        assertThat(result.getFieldName()).isEqualTo("ports");
        assertThat(result.getMessage()).isEqualTo(AerViolation.ViolationMessage.NEGATIVE_EMISSIONS_INPUT.getMessage());
    }
}
