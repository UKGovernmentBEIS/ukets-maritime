package uk.gov.mrtm.api.workflow.request.flow.aer.common.utils;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;

import org.junit.jupiter.api.Test;

import uk.gov.mrtm.api.reporting.domain.Aer;
import uk.gov.mrtm.api.reporting.domain.ports.AerPort;
import uk.gov.mrtm.api.reporting.domain.ports.AerPortEmissions;
import uk.gov.mrtm.api.reporting.domain.voyages.AerVoyage;
import uk.gov.mrtm.api.reporting.domain.voyages.AerVoyageEmissions;
import uk.gov.mrtm.api.workflow.request.flow.aer.common.domain.AerRequestPayload;
import uk.gov.mrtm.api.workflow.request.flow.aer.common.domain.AerReviewGroup;
import uk.gov.mrtm.api.workflow.request.flow.aer.review.domain.AerApplicationAmendsSubmitRequestTaskPayload;

class AerReviewUtilsTest {

    @Test
    void getDeprecatedAerDataReviewGroups_whenReportingBecomesNotRequired_returnsPreviousGroups() {
        AerRequestPayload requestPayload = AerRequestPayload.builder()
            .reportingRequired(true)
            .aer(aerWithPortsAndVoyages())
            .build();
        AerApplicationAmendsSubmitRequestTaskPayload taskPayload = AerApplicationAmendsSubmitRequestTaskPayload.builder()
            .reportingRequired(false)
            .aer(Aer.builder().build())
            .build();

        Set<AerReviewGroup> deprecated = AerReviewUtils.getDeprecatedAerDataReviewGroups(requestPayload, taskPayload);

        assertThat(deprecated).containsExactlyInAnyOrderElementsOf(
            AerReviewGroup.getAerDataReviewGroups(true, true, true));
        assertThat(deprecated).doesNotContain(AerReviewGroup.REPORTING_OBLIGATION_DETAILS);
    }

    @Test
    void getDeprecatedAerDataReviewGroups_whenPortsRemoved_returnsPortsGroup() {
        AerRequestPayload requestPayload = AerRequestPayload.builder()
            .reportingRequired(true)
            .aer(aerWithPortsAndVoyages())
            .build();
        AerApplicationAmendsSubmitRequestTaskPayload taskPayload = AerApplicationAmendsSubmitRequestTaskPayload.builder()
            .reportingRequired(true)
            .aer(Aer.builder()
                .voyageEmissions(AerVoyageEmissions.builder().voyages(Set.of(AerVoyage.builder().build())).build())
                .build())
            .build();

        Set<AerReviewGroup> deprecated = AerReviewUtils.getDeprecatedAerDataReviewGroups(requestPayload, taskPayload);

        assertThat(deprecated).containsExactly(AerReviewGroup.PORTS);
    }

    @Test
    void getDeprecatedAerDataReviewGroups_whenVoyagesRemoved_returnsVoyagesGroup() {
        AerRequestPayload requestPayload = AerRequestPayload.builder()
            .reportingRequired(true)
            .aer(aerWithPortsAndVoyages())
            .build();
        AerApplicationAmendsSubmitRequestTaskPayload taskPayload = AerApplicationAmendsSubmitRequestTaskPayload.builder()
            .reportingRequired(true)
            .aer(Aer.builder()
                .portEmissions(AerPortEmissions.builder().ports(Set.of(AerPort.builder().build())).build())
                .build())
            .build();

        Set<AerReviewGroup> deprecated = AerReviewUtils.getDeprecatedAerDataReviewGroups(requestPayload, taskPayload);

        assertThat(deprecated).containsExactly(AerReviewGroup.VOYAGES);
    }

    @Test
    void getDeprecatedAerDataReviewGroups_whenAerNullAndEmptyCollections_returnsEmpty() {
        AerRequestPayload requestPayload = AerRequestPayload.builder()
            .reportingRequired(true)
            .aer(null)
            .build();
        AerApplicationAmendsSubmitRequestTaskPayload taskPayload = AerApplicationAmendsSubmitRequestTaskPayload.builder()
            .reportingRequired(true)
            .aer(Aer.builder()
                .portEmissions(AerPortEmissions.builder().ports(Set.of()).build())
                .voyageEmissions(AerVoyageEmissions.builder().voyages(Set.of()).build())
                .build())
            .build();

        Set<AerReviewGroup> deprecated = AerReviewUtils.getDeprecatedAerDataReviewGroups(requestPayload, taskPayload);

        assertThat(deprecated).isEmpty();
    }

    @Test
    void getDeprecatedAerDataReviewGroups_whenNoChange_returnsEmpty() {
        Aer aer = aerWithPortsAndVoyages();
        AerRequestPayload requestPayload = AerRequestPayload.builder()
            .reportingRequired(true)
            .aer(aer)
            .build();
        AerApplicationAmendsSubmitRequestTaskPayload taskPayload = AerApplicationAmendsSubmitRequestTaskPayload.builder()
            .reportingRequired(true)
            .aer(aer)
            .build();

        assertThat(AerReviewUtils.getDeprecatedAerDataReviewGroups(requestPayload, taskPayload)).isEmpty();
    }

    private static Aer aerWithPortsAndVoyages() {
        return Aer.builder()
            .portEmissions(AerPortEmissions.builder().ports(Set.of(AerPort.builder().build())).build())
            .voyageEmissions(AerVoyageEmissions.builder().voyages(Set.of(AerVoyage.builder().build())).build())
            .build();
    }
}
