package uk.gov.mrtm.api.workflow.request.flow.vir.validation;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import java.util.Map;

import org.junit.jupiter.api.Test;

import uk.gov.mrtm.api.workflow.request.flow.vir.domain.OperatorImprovementFollowUpResponse;
import uk.gov.mrtm.api.workflow.request.flow.vir.domain.RegulatorImprovementResponse;
import uk.gov.netz.api.common.exception.BusinessException;
import uk.gov.netz.api.common.exception.ErrorCode;

class VirRespondToRegulatorCommentsValidatorTest {

    private final VirRespondToRegulatorCommentsValidator validator = new VirRespondToRegulatorCommentsValidator();

    @Test
    void validate_whenReferencePresent_passes() {
        assertDoesNotThrow(() -> validator.validate(
            "A1",
            Map.of("A1", OperatorImprovementFollowUpResponse.builder().build()),
            Map.of("A1", RegulatorImprovementResponse.builder().build())));
    }

    @Test
    void validate_whenOperatorReferenceMissing_throws() {
        assertThatThrownBy(() -> validator.validate(
            "A1",
            Map.of(),
            Map.of("A1", RegulatorImprovementResponse.builder().build())))
            .isInstanceOf(BusinessException.class)
            .extracting(ex -> ((BusinessException) ex).getErrorCode())
            .isEqualTo(ErrorCode.FORM_VALIDATION);
    }

    @Test
    void validate_whenRegulatorReferenceMissing_throws() {
        assertThatThrownBy(() -> validator.validate(
            "A1",
            Map.of("A1", OperatorImprovementFollowUpResponse.builder().build()),
            Map.of()))
            .isInstanceOf(BusinessException.class)
            .extracting(ex -> ((BusinessException) ex).getErrorCode())
            .isEqualTo(ErrorCode.FORM_VALIDATION);
    }
}
