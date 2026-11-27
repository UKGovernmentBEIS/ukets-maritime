package uk.gov.mrtm.api.workflow.request.flow.empvariation.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import uk.gov.mrtm.api.workflow.request.core.domain.constants.MrtmRequestActionType;
import uk.gov.mrtm.api.workflow.request.flow.empvariation.domain.EmpVariationApplicationDeemedWithdrawnRequestActionPayload;
import uk.gov.mrtm.api.workflow.request.flow.empvariation.domain.EmpVariationDetermination;
import uk.gov.mrtm.api.workflow.request.flow.empvariation.domain.EmpVariationDeterminationType;
import uk.gov.netz.api.common.constants.RoleTypeConstants;
import uk.gov.netz.api.files.common.domain.dto.FileInfoDTO;
import uk.gov.netz.api.workflow.request.core.domain.Request;
import uk.gov.netz.api.workflow.request.core.domain.RequestAction;
import uk.gov.netz.api.workflow.request.core.domain.dto.RequestActionDTO;
import uk.gov.netz.api.workflow.request.flow.common.domain.DecisionNotification;

@ExtendWith(MockitoExtension.class)
class EmpVariationApplicationDeemedWithdrawnCustomMapperTest {

    @InjectMocks
    private EmpVariationApplicationDeemedWithdrawnCustomMapper cut;

    @Test
    void toRequestActionDTO() {
        RequestAction requestAction = RequestAction.builder()
            .type(MrtmRequestActionType.EMP_VARIATION_APPLICATION_DEEMED_WITHDRAWN)
            .request(Request.builder().build())
            .payload(EmpVariationApplicationDeemedWithdrawnRequestActionPayload.builder()
                .determination(EmpVariationDetermination.builder()
                    .reason("reason")
                    .type(EmpVariationDeterminationType.DEEMED_WITHDRAWN)
                    .build())
                .decisionNotification(DecisionNotification.builder().signatory("sign").build())
                .officialNotice(FileInfoDTO.builder().uuid(UUID.randomUUID().toString()).name("offnotice").build())
                .build())
            .build();

        RequestActionDTO result = cut.toRequestActionDTO(requestAction);

        assertThat(result.getPayload()).isInstanceOf(EmpVariationApplicationDeemedWithdrawnRequestActionPayload.class);
        EmpVariationApplicationDeemedWithdrawnRequestActionPayload payload =
            (EmpVariationApplicationDeemedWithdrawnRequestActionPayload) result.getPayload();
        assertThat(payload.getDetermination().getReason()).isNull();
        assertThat(payload.getDetermination().getType()).isEqualTo(EmpVariationDeterminationType.DEEMED_WITHDRAWN);
    }

    @Test
    void getUserRoleTypes() {
        assertThat(cut.getUserRoleTypes()).containsExactlyInAnyOrder(RoleTypeConstants.OPERATOR, RoleTypeConstants.VERIFIER);
    }

    @Test
    void getRequestActionType() {
        assertThat(cut.getRequestActionType()).isEqualTo(MrtmRequestActionType.EMP_VARIATION_APPLICATION_DEEMED_WITHDRAWN);
    }
}
