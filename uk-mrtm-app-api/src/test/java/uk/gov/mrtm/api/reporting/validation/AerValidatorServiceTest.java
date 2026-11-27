package uk.gov.mrtm.api.reporting.validation;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Spy;

import uk.gov.mrtm.api.common.exception.MrtmErrorCode;
import uk.gov.mrtm.api.reporting.domain.Aer;
import uk.gov.mrtm.api.reporting.domain.AerContainer;
import uk.gov.mrtm.api.reporting.domain.verification.AerVerificationReport;
import uk.gov.mrtm.api.workflow.request.flow.aer.common.domain.AerValidationResult;
import uk.gov.mrtm.api.workflow.request.flow.aer.common.domain.AerViolation;
import uk.gov.netz.api.common.exception.BusinessException;

@ExtendWith(MockitoExtension.class)
class AerValidatorServiceTest {

    @Mock
    private AerContextValidator contextValidator;

    @Mock
    private AerVerificationReportValidatorService aerVerificationReportValidatorService;

    @InjectMocks
    private AerValidatorService service;

    @Spy
    private List<AerContextValidator> aerContextValidators = new java.util.ArrayList<>();

    @org.junit.jupiter.api.BeforeEach
    void setUp() {
        aerContextValidators.clear();
        aerContextValidators.add(contextValidator);
        // rebuild service with spies/mocks in constructor style
        service = new AerValidatorService(aerContextValidators, aerVerificationReportValidatorService);
    }

    @Test
    void validateAer_whenReportingNotRequired_skipsContextValidators() {
        AerContainer container = AerContainer.builder().reportingRequired(false).build();

        assertDoesNotThrow(() -> service.validateAer(container, 1L));
        verify(contextValidator, never()).validate(any(), any());
    }

    @Test
    void validateAer_whenInvalid_throws() {
        AerContainer container = AerContainer.builder().reportingRequired(true).build();
        when(contextValidator.validate(container, 1L)).thenReturn(
            AerValidationResult.builder().valid(false)
                .aerViolations(List.of(new AerViolation("s", AerViolation.ViolationMessage.INVALID_IMO_NUMBER)))
                .build());

        assertThatThrownBy(() -> service.validateAer(container, 1L))
            .isInstanceOf(BusinessException.class)
            .extracting(ex -> ((BusinessException) ex).getErrorCode())
            .isEqualTo(MrtmErrorCode.INVALID_AER);
    }

    @Test
    void validate_whenVerificationMissingAndReportingRequired_throws() {
        AerContainer container = AerContainer.builder()
            .reportingRequired(true)
            .aer(Aer.builder().build())
            .build();
        when(contextValidator.validate(container, 1L)).thenReturn(AerValidationResult.validAer());

        assertThatThrownBy(() -> service.validate(container, 1L))
            .isInstanceOf(BusinessException.class)
            .extracting(ex -> ((BusinessException) ex).getErrorCode())
            .isEqualTo(MrtmErrorCode.AER_REQUEST_IS_NOT_AER);
    }

    @Test
    void validate_whenVerificationPresent_validatesReport() {
        Aer aer = Aer.builder().build();
        AerVerificationReport report = AerVerificationReport.builder().build();
        AerContainer container = AerContainer.builder()
            .reportingRequired(true)
            .aer(aer)
            .verificationReport(report)
            .build();
        when(contextValidator.validate(container, 1L)).thenReturn(AerValidationResult.validAer());

        assertDoesNotThrow(() -> service.validate(container, 1L));
        verify(aerVerificationReportValidatorService).validate(eq(aer), eq(report));
    }

    @Test
    void validateStagingAer_noop() {
        assertDoesNotThrow(() -> service.validateStagingAer(
            uk.gov.mrtm.api.integration.external.aer.domain.StagingAer.builder().build()));
    }
}
