package uk.gov.mrtm.api.workflow.request.flow.empvariation.validator;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import uk.gov.mrtm.api.emissionsmonitoringplan.domain.EmissionsMonitoringPlanContainer;
import uk.gov.mrtm.api.emissionsmonitoringplan.validation.EmpValidatorService;
import uk.gov.mrtm.api.workflow.request.flow.empvariation.domain.EmpVariationApplicationSubmitRegulatorLedRequestTaskPayload;
import uk.gov.mrtm.api.workflow.request.flow.empvariation.domain.EmpVariationDetails;
import uk.gov.mrtm.api.workflow.request.flow.empvariation.domain.EmpVariationRegulatorLedReason;

@ExtendWith(MockitoExtension.class)
class EmpVariationRegulatorLedValidatorTest {

    @InjectMocks
    private EmpVariationRegulatorLedValidator validator;

    @Mock
    private EmpValidatorService empValidatorService;

    @Mock
    private EmpVariationDetailsValidator empVariationDetailsValidator;

    @Test
    void validateRegulatorLedReason_triggersBeanValidationHook() {
        validator.validateRegulatorLedReason(EmpVariationRegulatorLedReason.builder().build());
    }

    @Test
    void validateEmp_delegatesToEmpAndDetailsValidators() {
        EmpVariationDetails details = mock(EmpVariationDetails.class);
        EmpVariationApplicationSubmitRegulatorLedRequestTaskPayload payload =
            EmpVariationApplicationSubmitRegulatorLedRequestTaskPayload.builder()
                .empVariationDetails(details)
                .build();

        validator.validateEmp(payload, 10L);

        verify(empValidatorService, times(1))
            .validateEmissionsMonitoringPlan(any(EmissionsMonitoringPlanContainer.class), eq(10L));
        verify(empVariationDetailsValidator, times(1)).validate(details);
        verifyNoMoreInteractions(empValidatorService, empVariationDetailsValidator);
    }
}
