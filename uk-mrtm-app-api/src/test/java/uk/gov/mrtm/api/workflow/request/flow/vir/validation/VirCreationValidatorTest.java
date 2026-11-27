package uk.gov.mrtm.api.workflow.request.flow.vir.validation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.time.Year;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import uk.gov.mrtm.api.workflow.request.core.domain.constants.MrtmRequestType;
import uk.gov.mrtm.api.workflow.request.flow.vir.domain.VirVerificationData;
import uk.gov.mrtm.api.workflow.request.flow.vir.service.VirRequestIdGenerator;
import uk.gov.netz.api.workflow.request.core.service.RequestQueryService;
import uk.gov.netz.api.workflow.request.flow.common.domain.dto.RequestCreateValidationResult;
import uk.gov.netz.api.workflow.request.flow.common.domain.dto.RequestParams;

@ExtendWith(MockitoExtension.class)
class VirCreationValidatorTest {

    @InjectMocks
    private VirCreationValidator validator;

    @Mock
    private RequestQueryService requestQueryService;

    @Mock
    private VirRequestIdGenerator virRequestIdGenerator;

    @Test
    void validate_whenVirDoesNotExist_returnsValid() {
        when(virRequestIdGenerator.generate(any(RequestParams.class))).thenReturn("VIR-1");
        when(requestQueryService.existsRequestById("VIR-1")).thenReturn(false);

        RequestCreateValidationResult result = validator.validate(
            VirVerificationData.builder().build(), 1L, Year.of(2024));

        assertThat(result.isValid()).isTrue();
        assertThat(result.getReportedRequestTypes()).isEmpty();
    }

    @Test
    void validate_whenVirExists_returnsInvalid() {
        when(virRequestIdGenerator.generate(any(RequestParams.class))).thenReturn("VIR-1");
        when(requestQueryService.existsRequestById("VIR-1")).thenReturn(true);

        RequestCreateValidationResult result = validator.validate(
            VirVerificationData.builder().build(), 1L, Year.of(2024));

        assertThat(result.isValid()).isFalse();
        assertThat(result.getReportedRequestTypes()).contains(MrtmRequestType.VIR);
    }
}
