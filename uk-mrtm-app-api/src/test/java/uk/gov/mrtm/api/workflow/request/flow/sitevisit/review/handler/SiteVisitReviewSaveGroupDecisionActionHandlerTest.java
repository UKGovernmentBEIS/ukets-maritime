package uk.gov.mrtm.api.workflow.request.flow.sitevisit.review.handler;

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
import uk.gov.mrtm.api.workflow.request.flow.sitevisit.review.domain.SiteVisitSaveReviewGroupDecisionRequestTaskActionPayload;
import uk.gov.mrtm.api.workflow.request.flow.sitevisit.review.service.RequestSiteVisitReviewService;
import uk.gov.netz.api.authorization.core.domain.AppUser;
import uk.gov.netz.api.workflow.request.core.domain.RequestTask;
import uk.gov.netz.api.workflow.request.core.domain.RequestTaskPayload;
import uk.gov.netz.api.workflow.request.core.service.RequestTaskService;

@ExtendWith(MockitoExtension.class)
class SiteVisitReviewSaveGroupDecisionActionHandlerTest {

    @InjectMocks
    private SiteVisitReviewSaveGroupDecisionActionHandler handler;

    @Mock
    private RequestTaskService requestTaskService;

    @Mock
    private RequestSiteVisitReviewService siteVisitReviewService;

    @Test
    void process() {
        Long requestTaskId = 1L;
        SiteVisitSaveReviewGroupDecisionRequestTaskActionPayload payload =
            SiteVisitSaveReviewGroupDecisionRequestTaskActionPayload.builder().build();
        RequestTaskPayload expectedPayload = mock(RequestTaskPayload.class);
        RequestTask requestTask = RequestTask.builder().id(requestTaskId).payload(expectedPayload).build();
        AppUser appUser = AppUser.builder().build();

        when(requestTaskService.findTaskById(requestTaskId)).thenReturn(requestTask);

        RequestTaskPayload result = handler.process(requestTaskId,
            MrtmRequestTaskActionType.SITE_VISIT_SAVE_REVIEW_GROUP_DECISION,
            appUser,
            payload);

        assertThat(result).isEqualTo(expectedPayload);
        verify(requestTaskService, times(1)).findTaskById(requestTaskId);
        verify(siteVisitReviewService, times(1)).saveReviewDecision(payload, requestTask);
        verifyNoMoreInteractions(requestTaskService, siteVisitReviewService);
    }

    @Test
    void getTypes() {
        assertThat(handler.getTypes())
            .containsExactly(MrtmRequestTaskActionType.SITE_VISIT_SAVE_REVIEW_GROUP_DECISION);
    }
}
