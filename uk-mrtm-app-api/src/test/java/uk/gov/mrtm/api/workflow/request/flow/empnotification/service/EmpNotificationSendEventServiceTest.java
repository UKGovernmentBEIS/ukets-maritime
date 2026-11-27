package uk.gov.mrtm.api.workflow.request.flow.empnotification.service;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import uk.gov.mrtm.api.workflow.request.flow.common.constants.MrtmBpmnProcessConstants;
import uk.gov.mrtm.api.workflow.request.flow.common.constants.MrtmRequestExpirationType;
import uk.gov.netz.api.common.utils.DateUtils;
import uk.gov.netz.api.workflow.request.WorkflowService;
import uk.gov.netz.api.workflow.request.flow.common.service.RequestExpirationVarsBuilder;

@ExtendWith(MockitoExtension.class)
class EmpNotificationSendEventServiceTest {

    @InjectMocks
    private EmpNotificationSendEventService service;

    @Mock
    private WorkflowService workflowService;

    @Mock
    private RequestExpirationVarsBuilder requestExpirationVarsBuilder;

    @Test
    void extendTimer() {
        LocalDate dueDate = LocalDate.of(2024, 1, 15);
        Map<String, Object> vars = Map.of("k", "v");
        when(requestExpirationVarsBuilder.buildExpirationVars(
            MrtmRequestExpirationType.FOLLOW_UP_RESPONSE, DateUtils.atEndOfDay(dueDate))).thenReturn(vars);

        service.extendTimer("REQ-1", dueDate);

        verify(workflowService).sendEvent("REQ-1", MrtmBpmnProcessConstants.FOLLOW_UP_TIMER_EXTENDED, vars);
    }
}
