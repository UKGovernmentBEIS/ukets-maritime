package uk.gov.mrtm.api.documenttemplate.service;

import lombok.RequiredArgsConstructor;
import org.apache.poi.ooxml.POIXMLProperties;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uk.gov.netz.api.common.exception.BusinessException;
import uk.gov.netz.api.common.exception.ErrorCode;
import uk.gov.netz.api.documenttemplate.service.DocumentTemplateUpdateService;
import uk.gov.netz.api.files.common.domain.dto.FileDTO;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;

/**
 * MRTM document template update flow. Clears authorship metadata from the uploaded
 * DOCX before persistence so {@code dc:creator} / last-modified-by are not stored.
 */
@Service
@RequiredArgsConstructor
public class MrtmDocumentTemplateUpdateService {

    private final DocumentTemplateUpdateService documentTemplateUpdateService;

    @Transactional
    public void updateDocumentTemplateFile(Long documentTemplateId, FileDTO file) {
        documentTemplateUpdateService.updateDocumentTemplateFile(documentTemplateId, clearAuthorMetadata(file));
    }

    private FileDTO clearAuthorMetadata(FileDTO file) {
        try (XWPFDocument document = new XWPFDocument(new ByteArrayInputStream(file.getFileContent()));
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            POIXMLProperties.CoreProperties coreProperties = document.getProperties().getCoreProperties();
            coreProperties.setCreator("");
            coreProperties.setLastModifiedByUser("");
            document.write(outputStream);

            byte[] clearedContent = outputStream.toByteArray();
            return FileDTO.builder()
                    .fileName(file.getFileName())
                    .fileType(file.getFileType())
                    .fileContent(clearedContent)
                    .fileSize(clearedContent.length)
                    .createdBy(file.getCreatedBy())
                    .build();
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.INVALID_FILE_TYPE, e);
        }
    }
}
