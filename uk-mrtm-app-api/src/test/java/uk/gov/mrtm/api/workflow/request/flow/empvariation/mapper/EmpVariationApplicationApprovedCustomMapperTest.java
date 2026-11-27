package uk.gov.mrtm.api.workflow.request.flow.empvariation.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import uk.gov.mrtm.api.workflow.request.core.domain.constants.MrtmRequestActionType;
import uk.gov.mrtm.api.workflow.request.flow.empissuance.common.domain.EmpReviewGroup;
import uk.gov.mrtm.api.workflow.request.flow.empvariation.domain.EmpAcceptedVariationDecisionDetails;
import uk.gov.mrtm.api.workflow.request.flow.empvariation.domain.EmpVariationApplicationApprovedRequestActionPayload;
import uk.gov.mrtm.api.workflow.request.flow.empvariation.domain.EmpVariationDetermination;
import uk.gov.mrtm.api.workflow.request.flow.empvariation.domain.EmpVariationDeterminationType;
import uk.gov.mrtm.api.workflow.request.flow.empvariation.domain.EmpVariationReviewDecision;
import uk.gov.mrtm.api.workflow.request.flow.empvariation.domain.EmpVariationReviewDecisionType;
import uk.gov.netz.api.common.constants.RoleTypeConstants;
import uk.gov.netz.api.files.common.domain.dto.FileInfoDTO;
import uk.gov.netz.api.workflow.request.core.domain.Request;
import uk.gov.netz.api.workflow.request.core.domain.RequestAction;
import uk.gov.netz.api.workflow.request.core.domain.dto.RequestActionDTO;
import uk.gov.netz.api.workflow.request.flow.common.domain.DecisionNotification;

@ExtendWith(MockitoExtension.class)
class EmpVariationApplicationApprovedCustomMapperTest {

    @InjectMocks
    private EmpVariationApplicationApprovedCustomMapper cut;

    @Test
    void toRequestActionDTO() {
        RequestAction requestAction = RequestAction.builder()
            .type(MrtmRequestActionType.EMP_VARIATION_APPLICATION_APPROVED)
            .request(Request.builder().build())
            .payload(EmpVariationApplicationApprovedRequestActionPayload.builder()
                .determination(EmpVariationDetermination.builder()
                    .reason("reason")
                    .summary("summary")
                    .type(EmpVariationDeterminationType.APPROVED)
                    .build())
                .empVariationDetailsReviewDecision(EmpVariationReviewDecision.builder()
                    .type(EmpVariationReviewDecisionType.ACCEPTED)
                    .details(EmpAcceptedVariationDecisionDetails.builder()
                        .notes("notes")
                        .variationScheduleItems(List.of("item"))
                        .build())
                    .build())
                .reviewGroupDecisions(Map.of(EmpReviewGroup.ABBREVIATIONS_AND_DEFINITIONS,
                    EmpVariationReviewDecision.builder()
                        .type(EmpVariationReviewDecisionType.ACCEPTED)
                        .details(EmpAcceptedVariationDecisionDetails.builder()
                            .notes("group notes")
                            .variationScheduleItems(List.of("g1"))
                            .build())
                        .build()))
                .decisionNotification(DecisionNotification.builder().signatory("sign").build())
                .empDocument(FileInfoDTO.builder().uuid(UUID.randomUUID().toString()).name("emp").build())
                .officialNotice(FileInfoDTO.builder().uuid(UUID.randomUUID().toString()).name("offnotice").build())
                .build())
            .build();

        RequestActionDTO result = cut.toRequestActionDTO(requestAction);

        assertThat(result).isNotNull();
        assertThat(result.getType()).isEqualTo(requestAction.getType());
        assertThat(result.getPayload()).isInstanceOf(EmpVariationApplicationApprovedRequestActionPayload.class);
        EmpVariationApplicationApprovedRequestActionPayload payload =
            (EmpVariationApplicationApprovedRequestActionPayload) result.getPayload();
        assertThat(payload.getDetermination().getReason()).isNull();
        assertThat(payload.getDetermination().getType()).isEqualTo(EmpVariationDeterminationType.APPROVED);
    }

    @Test
    void getUserRoleTypes() {
        assertThat(cut.getUserRoleTypes()).containsExactlyInAnyOrder(RoleTypeConstants.OPERATOR, RoleTypeConstants.VERIFIER);
    }

    @Test
    void getRequestActionType() {
        assertThat(cut.getRequestActionType()).isEqualTo(MrtmRequestActionType.EMP_VARIATION_APPLICATION_APPROVED);
    }
}
