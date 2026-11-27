package uk.gov.mrtm.api.reporting.validation;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import uk.gov.mrtm.api.common.exception.MrtmErrorCode;
import uk.gov.mrtm.api.integration.external.verification.domain.StagingAerVerification;
import uk.gov.mrtm.api.reporting.domain.Aer;
import uk.gov.mrtm.api.reporting.domain.verification.AerVerificationReport;
import uk.gov.mrtm.api.workflow.request.flow.aer.common.domain.AerValidationResult;
import uk.gov.mrtm.api.workflow.request.flow.aer.common.domain.AerViolation;
import uk.gov.netz.api.common.exception.BusinessException;

@ExtendWith(MockitoExtension.class)
class AerVerificationReportValidatorServiceTest {

    @Mock
    private AerVerificationReportContextValidator contextValidator;

    private AerVerificationReportValidatorService service;

    @BeforeEach
    void setUp() {
        List<AerVerificationReportContextValidator> validators = new ArrayList<>();
        validators.add(contextValidator);
        service = new AerVerificationReportValidatorService(validators);
    }

    @Test
    void validate_whenAllValid_doesNotThrow() {
        when(contextValidator.validate(any(), any())).thenReturn(AerValidationResult.validAer());

        assertDoesNotThrow(() -> service.validate(Aer.builder().build(), AerVerificationReport.builder().build()));
    }

    @Test
    void validate_whenInvalid_throws() {
        when(contextValidator.validate(any(), any())).thenReturn(AerValidationResult.builder()
            .valid(false)
            .aerViolations(List.of(new AerViolation("s",
                AerViolation.ViolationMessage.VERIFICATION_REPORT_INVALID_UNCORRECTED_MISSTATEMENT_REFERENCE)))
            .build());

        assertThatThrownBy(() -> service.validate(Aer.builder().build(), AerVerificationReport.builder().build()))
            .isInstanceOf(BusinessException.class)
            .extracting(ex -> ((BusinessException) ex).getErrorCode())
            .isEqualTo(MrtmErrorCode.INVALID_AER_VERIFICATION_REPORT);
    }

    @Test
    void validateStagingAerVerification_noop() {
        assertDoesNotThrow(() -> service.validateStagingAerVerification(StagingAerVerification.builder().build()));
    }
}
