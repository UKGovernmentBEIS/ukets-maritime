package uk.gov.mrtm.api.workflow.request.filedocument.preview.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uk.gov.mrtm.api.workflow.request.core.repository.RequestCustomRepository;
import uk.gov.mrtm.api.workflow.request.filedocument.preview.domain.DocumentPreviewStatusResponseDTO;

@Service
@RequiredArgsConstructor
public class AsyncDocumentPreviewStatusService {

    private final RequestCustomRepository requestCustomRepository;

    @Transactional
    public DocumentPreviewStatusResponseDTO getStatus(Long requestTaskId) {
        return requestCustomRepository.findPreviewFilesByRequestTaskId(requestTaskId);
    }
}
