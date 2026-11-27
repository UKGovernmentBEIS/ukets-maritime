package uk.gov.mrtm.api.workflow.request.flow.aer.submit.handler;

import static org.assertj.core.api.Assertions.assertThat;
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

import uk.gov.mrtm.api.workflow.request.core.domain.constants.MrtmRequestTaskActionType;
import uk.gov.mrtm.api.workflow.request.flow.aer.submit.domain.AerImportThirdPartyDataRequestTaskActionPayload;
import uk.gov.mrtm.api.workflow.request.flow.aer.submit.service.RequestAerApplyService;
import uk.gov.netz.api.authorization.core.domain.AppUser;
import uk.gov.netz.api.workflow.request.core.domain.RequestTask;
import uk.gov.netz.api.workflow.request.core.domain.RequestTaskPayload;
import uk.gov.netz.api.workflow.request.core.service.RequestTaskService;

@ExtendWith(MockitoExtension.class)
class AerApplyImportThirdPartyDataActionHandlerTest {

    @InjectMocks
    private AerApplyImportThirdPartyDataActionHandler handler;

    @Mock
    private RequestTaskService requestTaskService;

    @Mock
    private RequestAerApplyService requestAerApplyService;

    @Test
    void process() {
        Long requestTaskId = 1L;
        AerImportThirdPartyDataRequestTaskActionPayload payload =
            AerImportThirdPartyDataRequestTaskActionPayload.builder().build();
        RequestTaskPayload expectedPayload = mock(RequestTaskPayload.class);
        RequestTask requestTask = RequestTask.builder().id(requestTaskId).payload(expectedPayload).build();

        when(requestTaskService.findTaskById(requestTaskId)).thenReturn(requestTask);

        RequestTaskPayload result = handler.process(requestTaskId,
            MrtmRequestTaskActionType.AER_IMPORT_THIRD_PARTY_DATA_APPLICATION,
            AppUser.builder().build(),
            payload);

        assertThat(result).isEqualTo(expectedPayload);
        verify(requestTaskService, times(1)).findTaskById(requestTaskId);
        verify(requestAerApplyService, times(1)).applyStagingData(requestTask, payload);
        verifyNoMoreInteractions(requestTaskService, requestAerApplyService);
    }

    @Test
    void getTypes() {
        assertThat(handler.getTypes())
            .containsExactly(MrtmRequestTaskActionType.AER_IMPORT_THIRD_PARTY_DATA_APPLICATION);
    }
}
