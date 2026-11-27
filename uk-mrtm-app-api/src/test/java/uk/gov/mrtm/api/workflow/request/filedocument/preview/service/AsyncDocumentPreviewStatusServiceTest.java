package uk.gov.mrtm.api.workflow.request.filedocument.preview.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import uk.gov.mrtm.api.workflow.request.core.repository.RequestCustomRepository;
import uk.gov.mrtm.api.workflow.request.filedocument.preview.domain.DocumentPreviewStatusResponseDTO;
import uk.gov.mrtm.api.workflow.request.flow.common.domain.RequestGeneratedFileType;
import uk.gov.netz.api.workflow.request.core.domain.dto.RequestTaskPreviewFileInfoDTO;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AsyncDocumentPreviewStatusServiceTest {


    @InjectMocks
    private AsyncDocumentPreviewStatusService service;

    @Mock
    private RequestCustomRepository requestCustomRepository;

    @Test
    void getStatus() {
        Long requestTaskId = 1L;
        DocumentPreviewStatusResponseDTO expected = mock(DocumentPreviewStatusResponseDTO.class);

        when(requestCustomRepository.findPreviewFilesByRequestTaskId(requestTaskId)).thenReturn(expected);

        DocumentPreviewStatusResponseDTO actual = service.getStatus(requestTaskId);

        assertThat(actual).isEqualTo(expected);
    }
}