package uk.gov.mrtm.api.documenttemplate.service;

import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import uk.gov.netz.api.documenttemplate.service.DocumentTemplateUpdateService;
import uk.gov.netz.api.files.common.domain.dto.FileDTO;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class MrtmDocumentTemplateUpdateServiceTest {

    @InjectMocks
    private MrtmDocumentTemplateUpdateService service;

    @Mock
    private DocumentTemplateUpdateService documentTemplateUpdateService;

    @Test
    void updateDocumentTemplateFile_clearsAuthorBeforeDelegating() throws Exception {
        FileDTO file = fileWithAuthor("Original Author", "Last Editor");
        ArgumentCaptor<FileDTO> fileCaptor = ArgumentCaptor.forClass(FileDTO.class);

        service.updateDocumentTemplateFile(1L, file);

        verify(documentTemplateUpdateService).updateDocumentTemplateFile(
                org.mockito.ArgumentMatchers.eq(1L), fileCaptor.capture());
        FileDTO persisted = fileCaptor.getValue();
        assertThat(persisted).isNotSameAs(file);
        assertThat(readCreator(persisted.getFileContent())).isNullOrEmpty();
        assertThat(readLastModifiedBy(persisted.getFileContent())).isNullOrEmpty();
        assertThat(readCreator(file.getFileContent())).isEqualTo("Original Author");
    }

    private FileDTO fileWithAuthor(String creator, String lastModifiedBy) throws Exception {
        byte[] content;
        try (XWPFDocument document = new XWPFDocument();
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            document.createParagraph().createRun().setText("template");
            document.getProperties().getCoreProperties().setCreator(creator);
            document.getProperties().getCoreProperties().setLastModifiedByUser(lastModifiedBy);
            document.write(outputStream);
            content = outputStream.toByteArray();
        }

        return FileDTO.builder()
                .fileName("template.docx")
                .fileType("application/vnd.openxmlformats-officedocument.wordprocessingml.document")
                .fileContent(content)
                .fileSize(content.length)
                .createdBy("user")
                .build();
    }

    private String readCreator(byte[] content) throws Exception {
        try (XWPFDocument document = new XWPFDocument(new ByteArrayInputStream(content))) {
            return document.getProperties().getCoreProperties().getCreator();
        }
    }

    private String readLastModifiedBy(byte[] content) throws Exception {
        try (XWPFDocument document = new XWPFDocument(new ByteArrayInputStream(content))) {
            return document.getProperties().getCoreProperties().getLastModifiedByUser();
        }
    }
}
