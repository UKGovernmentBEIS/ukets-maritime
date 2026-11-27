package uk.gov.mrtm.api.workflow.request.flow.empvariation.validator;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import uk.gov.mrtm.api.workflow.request.core.domain.constants.MrtmRequestTaskType;
import uk.gov.mrtm.api.workflow.request.flow.empvariation.domain.EmpVariationApplicationSubmitRegulatorLedRequestTaskPayload;
import uk.gov.netz.api.authorization.core.domain.AppUser;
import uk.gov.netz.api.workflow.request.core.domain.Request;
import uk.gov.netz.api.workflow.request.core.domain.RequestTask;
import uk.gov.netz.api.workflow.request.core.domain.RequestTaskType;
import uk.gov.netz.api.workflow.request.core.service.RequestTaskTypeService;
import uk.gov.netz.api.workflow.request.flow.common.domain.PeerReviewRequestTaskActionPayload;
import uk.gov.netz.api.workflow.request.flow.common.validation.PeerReviewerTaskAssignmentValidator;

@ExtendWith(MockitoExtension.class)
class EmpVariationRequestPeerReviewRegulatorLedValidatorTest {

    @InjectMocks
    private EmpVariationRequestPeerReviewRegulatorLedValidator validator;

    @Mock
    private PeerReviewerTaskAssignmentValidator peerReviewerTaskAssignmentValidator;

    @Mock
    private RequestTaskTypeService requestTaskTypeService;

    @Mock
    private EmpVariationRegulatorLedValidator empValidator;

    @Test
    void validate() {
        AppUser appUser = AppUser.builder().userId("u1").build();
        PeerReviewRequestTaskActionPayload payload = PeerReviewRequestTaskActionPayload.builder()
            .peerReviewer("peer")
            .build();
        EmpVariationApplicationSubmitRegulatorLedRequestTaskPayload taskPayload =
            EmpVariationApplicationSubmitRegulatorLedRequestTaskPayload.builder().build();
        RequestTask requestTask = RequestTask.builder()
            .payload(taskPayload)
            .request(Request.builder().build())
            .build();
        RequestTaskType taskType = mock(RequestTaskType.class);

        when(requestTaskTypeService.findByCode(MrtmRequestTaskType.EMP_VARIATION_REGULATOR_LED_APPLICATION_PEER_REVIEW))
            .thenReturn(taskType);

        validator.validate(requestTask, payload, appUser);

        verify(peerReviewerTaskAssignmentValidator, times(1))
            .validate(requestTask, taskType, "peer", appUser);
        verify(empValidator, times(1)).validateEmp(taskPayload, requestTask.getRequest().getAccountId());
        verifyNoMoreInteractions(peerReviewerTaskAssignmentValidator, empValidator);
    }
}
