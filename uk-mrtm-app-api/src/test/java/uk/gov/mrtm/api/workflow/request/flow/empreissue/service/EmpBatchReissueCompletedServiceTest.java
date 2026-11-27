package uk.gov.mrtm.api.workflow.request.flow.empreissue.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import uk.gov.mrtm.api.workflow.request.core.domain.constants.MrtmRequestActionType;
import uk.gov.mrtm.api.workflow.request.flow.empreissue.domain.EmpBatchReissueRequestMetadata;
import uk.gov.mrtm.api.workflow.request.flow.empreissue.domain.EmpBatchReissueRequestPayload;
import uk.gov.mrtm.api.workflow.request.flow.empreissue.domain.EmpEmpBatchReissueCompletedRequestActionPayload;
import uk.gov.netz.api.workflow.request.core.domain.Request;
import uk.gov.netz.api.workflow.request.core.service.RequestService;
import uk.gov.netz.api.workflow.request.flow.common.service.RequestActionUserInfoResolver;

@ExtendWith(MockitoExtension.class)
class EmpBatchReissueCompletedServiceTest {

    @InjectMocks
    private EmpBatchReissueCompletedService service;

    @Mock
    private RequestService requestService;

    @Mock
    private RequestActionUserInfoResolver requestActionUserInfoResolver;

    @Test
    void addAction() {
        EmpBatchReissueRequestPayload payload = EmpBatchReissueRequestPayload.builder()
            .signatory("sig")
            .build();
        EmpBatchReissueRequestMetadata metadata = EmpBatchReissueRequestMetadata.builder()
            .submitterId("submitter")
            .build();
        Request request = Request.builder().payload(payload).metadata(metadata).build();

        when(requestService.findRequestById("REQ-1")).thenReturn(request);
        when(requestActionUserInfoResolver.getUserFullName("sig")).thenReturn("Signatory Name");

        service.addAction("REQ-1");

        verify(requestService).addActionToRequest(
            eq(request),
            any(EmpEmpBatchReissueCompletedRequestActionPayload.class),
            eq(MrtmRequestActionType.EMP_BATCH_REISSUE_COMPLETED),
            eq("submitter"));
    }
}
