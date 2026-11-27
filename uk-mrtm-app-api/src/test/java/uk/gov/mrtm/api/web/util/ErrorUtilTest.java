package uk.gov.mrtm.api.web.util;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import uk.gov.mrtm.api.web.controller.exception.ErrorResponse;
import uk.gov.mrtm.api.web.controller.exception.ExternalErrorResponse;
import uk.gov.netz.api.common.exception.ErrorCode;
import uk.gov.netz.api.common.validation.Violation;

class ErrorUtilTest {

    @Test
    void getErrorResponse_buildsResponseEntity() {
        ResponseEntity<ErrorResponse> response = ErrorUtil.getErrorResponse(
            new Object[]{"data"}, ErrorCode.INTERNAL_SERVER);

        assertThat(response.getStatusCode()).isEqualTo(ErrorCode.INTERNAL_SERVER.getHttpStatus());
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getCode()).isEqualTo(ErrorCode.INTERNAL_SERVER.getCode());
        assertThat(response.getBody().getData()).containsExactly("data");
    }

    @Test
    void getExternalErrorResponse_buildsResponseEntity() {
        Violation violation = new Violation("field", "message");
        ResponseEntity<ExternalErrorResponse> response = ErrorUtil.getExternalErrorResponse(
            new Violation[]{violation}, ErrorCode.INTERNAL_SERVER);

        assertThat(response.getStatusCode()).isEqualTo(ErrorCode.INTERNAL_SERVER.getHttpStatus());
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getData()).containsExactly(violation);
    }
}
