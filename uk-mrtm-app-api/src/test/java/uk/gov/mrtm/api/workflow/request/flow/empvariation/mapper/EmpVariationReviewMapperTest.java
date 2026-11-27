package uk.gov.mrtm.api.workflow.request.flow.empvariation.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import uk.gov.mrtm.api.workflow.request.core.domain.constants.MrtmRequestActionPayloadType;
import uk.gov.mrtm.api.workflow.request.flow.empvariation.domain.EmpVariationApplicationAmendsSubmittedRequestActionPayload;
import uk.gov.mrtm.api.workflow.request.flow.empvariation.domain.EmpVariationRequestPayload;

class EmpVariationReviewMapperTest {

    private final EmpVariationReviewMapper mapper = Mappers.getMapper(EmpVariationReviewMapper.class);

    @Test
    void toEmpVariationApplicationAmendsSubmittedRequestActionPayload_copiesEmpAttachments() {
        UUID attachmentId = UUID.randomUUID();
        EmpVariationRequestPayload requestPayload = EmpVariationRequestPayload.builder()
            .empAttachments(Map.of(attachmentId, "file.pdf"))
            .build();

        EmpVariationApplicationAmendsSubmittedRequestActionPayload result =
            mapper.toEmpVariationApplicationAmendsSubmittedRequestActionPayload(
                requestPayload, MrtmRequestActionPayloadType.EMP_VARIATION_APPLICATION_AMENDS_SUBMITTED_PAYLOAD);

        assertThat(result.getEmpAttachments()).containsEntry(attachmentId, "file.pdf");
        assertThat(result.getPayloadType())
            .isEqualTo(MrtmRequestActionPayloadType.EMP_VARIATION_APPLICATION_AMENDS_SUBMITTED_PAYLOAD);
    }
}
