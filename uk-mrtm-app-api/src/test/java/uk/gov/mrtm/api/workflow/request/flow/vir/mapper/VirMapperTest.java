package uk.gov.mrtm.api.workflow.request.flow.vir.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import uk.gov.mrtm.api.reporting.domain.common.UncorrectedItem;
import uk.gov.mrtm.api.reporting.domain.common.VerifierComment;
import uk.gov.mrtm.api.reporting.domain.verification.AerRecommendedImprovements;
import uk.gov.mrtm.api.reporting.domain.verification.AerUncorrectedNonConformities;
import uk.gov.mrtm.api.reporting.domain.verification.AerVerificationData;
import uk.gov.mrtm.api.workflow.request.flow.vir.domain.RegulatorImprovementResponse;
import uk.gov.mrtm.api.workflow.request.flow.vir.domain.VirVerificationData;

class VirMapperTest {

    private final VirMapper mapper = Mappers.getMapper(VirMapper.class);

    @Test
    void toVirVerificationData_mapsNonConformitiesPriorYearsAndImprovements() {
        UncorrectedItem nonConformity = UncorrectedItem.builder().reference("B1").explanation("e").materialEffect(true).build();
        VerifierComment prior = VerifierComment.builder().reference("C1").explanation("p").build();
        VerifierComment improvement = VerifierComment.builder().reference("D1").explanation("i").build();

        VirVerificationData result = mapper.toVirVerificationData(AerVerificationData.builder()
            .uncorrectedNonConformities(AerUncorrectedNonConformities.builder()
                .exist(true)
                .existPriorYearIssues(true)
                .uncorrectedNonConformities(Set.of(nonConformity))
                .priorYearIssues(Set.of(prior))
                .build())
            .recommendedImprovements(AerRecommendedImprovements.builder()
                .exist(true)
                .recommendedImprovements(Set.of(improvement))
                .build())
            .build());

        assertThat(result.getUncorrectedNonConformities()).containsEntry("B1", nonConformity);
        assertThat(result.getPriorYearIssues()).containsEntry("C1", prior);
        assertThat(result.getRecommendedImprovements()).containsEntry("D1", improvement);
    }

    @Test
    void toVirVerificationData_whenEmptySections_returnsEmptyMaps() {
        VirVerificationData result = mapper.toVirVerificationData(AerVerificationData.builder().build());
        assertThat(result.getUncorrectedNonConformities()).isEmpty();
        assertThat(result.getPriorYearIssues()).isEmpty();
        assertThat(result.getRecommendedImprovements()).isEmpty();
    }

    @Test
    void regulatorImprovementResponsesIgnoreComments_stripsComments() {
        Map<String, RegulatorImprovementResponse> result = mapper.regulatorImprovementResponsesIgnoreComments(
            Map.of("A1", RegulatorImprovementResponse.builder()
                .improvementRequired(true)
                .improvementComments("secret")
                .operatorActions("do something")
                .build()));

        assertThat(result.get("A1").getImprovementComments()).isNull();
        assertThat(result.get("A1").isImprovementRequired()).isTrue();
        assertThat(result.get("A1").getOperatorActions()).isEqualTo("do something");
    }
}
