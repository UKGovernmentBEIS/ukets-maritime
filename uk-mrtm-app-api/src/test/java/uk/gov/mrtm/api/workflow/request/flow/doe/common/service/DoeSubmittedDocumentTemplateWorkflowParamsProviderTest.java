package uk.gov.mrtm.api.workflow.request.flow.doe.common.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.Year;
import java.util.Map;

import org.junit.jupiter.api.Test;

import uk.gov.mrtm.api.workflow.request.core.domain.constants.MrtmDocumentTemplateGenerationContextActionType;
import uk.gov.mrtm.api.workflow.request.flow.doe.common.domain.Doe;
import uk.gov.mrtm.api.workflow.request.flow.doe.common.domain.DoeDeterminationReason;
import uk.gov.mrtm.api.workflow.request.flow.doe.common.domain.DoeDeterminationReasonDetails;
import uk.gov.mrtm.api.workflow.request.flow.doe.common.domain.DoeDeterminationReasonType;
import uk.gov.mrtm.api.workflow.request.flow.doe.common.domain.DoeMaritimeEmissions;
import uk.gov.mrtm.api.workflow.request.flow.doe.common.domain.DoeRequestPayload;
import uk.gov.mrtm.api.workflow.request.flow.doe.common.domain.DoeTotalMaritimeEmissions;

class DoeSubmittedDocumentTemplateWorkflowParamsProviderTest {

    private final DoeSubmittedDocumentTemplateWorkflowParamsProvider provider =
        new DoeSubmittedDocumentTemplateWorkflowParamsProvider();

    @Test
    void getContextActionType() {
        assertThat(provider.getContextActionType())
            .isEqualTo(MrtmDocumentTemplateGenerationContextActionType.DOE_SUBMIT);
    }

    @Test
    void constructParams_mapsDoeFields() {
        Year year = Year.of(2024);
        DoeRequestPayload payload = DoeRequestPayload.builder()
            .reportingYear(year)
            .doe(Doe.builder()
                .maritimeEmissions(DoeMaritimeEmissions.builder()
                    .determinationReason(DoeDeterminationReason.builder()
                        .details(DoeDeterminationReasonDetails.builder()
                            .type(DoeDeterminationReasonType.CORRECTING_NON_MATERIAL_MISSTATEMENT)
                            .build())
                        .build())
                    .totalMaritimeEmissions(DoeTotalMaritimeEmissions.builder()
                        .totalReportableEmissions(new BigDecimal("12.5"))
                        .calculationApproach("approach")
                        .surrenderEmissions(new BigDecimal("1.1"))
                        .lessVoyagesInNorthernIrelandDeduction(new BigDecimal("0.2"))
                        .build())
                    .build())
                .build())
            .build();

        Map<String, Object> params = provider.constructParams(payload);

        assertThat(params)
            .containsEntry("reportingYear", year)
            .containsEntry("totalEmissions", new BigDecimal("12.5"))
            .containsEntry("noticeText", DoeDeterminationReasonType.CORRECTING_NON_MATERIAL_MISSTATEMENT)
            .containsEntry("emissionsCalculationApproachDescription", "approach")
            .containsEntry("surrenderEmissions", new BigDecimal("1.1"))
            .containsEntry("lessVoyagesInNorthernIrelandDeduction", new BigDecimal("0.2"));
    }
}
