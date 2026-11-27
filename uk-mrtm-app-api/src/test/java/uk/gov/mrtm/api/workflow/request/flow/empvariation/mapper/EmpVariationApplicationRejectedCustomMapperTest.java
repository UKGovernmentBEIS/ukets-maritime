package uk.gov.mrtm.api.workflow.request.flow.empvariation.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import uk.gov.mrtm.api.workflow.request.core.domain.constants.MrtmRequestActionType;
import uk.gov.mrtm.api.workflow.request.flow.empvariation.domain.EmpVariationApplicationRejectedRequestActionPayload;
import uk.gov.mrtm.api.workflow.request.flow.empvariation.domain.EmpVariationDetermination;
import uk.gov.mrtm.api.workflow.request.flow.empvariation.domain.EmpVariationDeterminationType;
import uk.gov.netz.api.common.constants.RoleTypeConstants;
import uk.gov.netz.api.files.common.domain.dto.FileInfoDTO;
import uk.gov.netz.api.workflow.request.core.domain.Request;
import uk.gov.netz.api.workflow.request.core.domain.RequestAction;
import uk.gov.netz.api.workflow.request.core.domain.dto.RequestActionDTO;
import uk.gov.netz.api.workflow.request.flow.common.domain.DecisionNotification;

@ExtendWith(MockitoExtension.class)
class EmpVariationApplicationRejectedCustomMapperTest {

    @InjectMocks
    private EmpVariationApplicationRejectedCustomMapper cut;

    @Test
    void toRequestActionDTO() {
        RequestAction requestAction = RequestAction.builder()
            .type(MrtmRequestActionType.EMP_VARIATION_APPLICATION_REJECTED)
            .request(Request.builder().build())
            .payload(EmpVariationApplicationRejectedRequestActionPayload.builder()
                .determination(EmpVariationDetermination.builder()
                    .reason("reason")
                    .summary("summary")
                    .type(EmpVariationDeterminationType.REJECTED)
                    .build())
                .decisionNotification(DecisionNotification.builder().signatory("sign").build())
                .officialNotice(FileInfoDTO.builder().uuid(UUID.randomUUID().toString()).name("offnotice").build())
                .build())
            .build();

        RequestActionDTO result = cut.toRequestActionDTO(requestAction);

        assertThat(result.getPayload()).isInstanceOf(EmpVariationApplicationRejectedRequestActionPayload.class);
        EmpVariationApplicationRejectedRequestActionPayload payload =
            (EmpVariationApplicationRejectedRequestActionPayload) result.getPayload();
        assertThat(payload.getDetermination().getReason()).isNull();
        assertThat(payload.getDetermination().getType()).isEqualTo(EmpVariationDeterminationType.REJECTED);
    }

    @Test
    void getUserRoleTypes() {
        assertThat(cut.getUserRoleTypes()).containsExactlyInAnyOrder(RoleTypeConstants.OPERATOR, RoleTypeConstants.VERIFIER);
    }

    @Test
    void getRequestActionType() {
        assertThat(cut.getRequestActionType()).isEqualTo(MrtmRequestActionType.EMP_VARIATION_APPLICATION_REJECTED);
    }
}
