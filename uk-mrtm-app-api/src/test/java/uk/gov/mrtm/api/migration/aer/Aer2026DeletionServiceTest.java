package uk.gov.mrtm.api.migration.aer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import uk.gov.netz.api.workflow.request.WorkflowService;

@ExtendWith(MockitoExtension.class)
class Aer2026DeletionServiceTest {

    private Aer2026DeletionService service;

    @Mock
    private EntityManager entityManager;

    @Mock
    private WorkflowService workflowService;

    @Mock
    private Query query;

    @BeforeEach
    void setUp() {
        service = new Aer2026DeletionService(workflowService);
        ReflectionTestUtils.setField(service, "entityManager", entityManager);
    }

    @Test
    void delete2026Aer_withProvidedIds_deletesEach() {
        List<String> ids = List.of("p1", "p2");

        List<String> result = service.delete2026Aer(ids);

        assertThat(result).containsExactly("p1", "p2");
        verify(workflowService).deleteProcessInstance(eq("p1"), anyString());
        verify(workflowService).deleteProcessInstance(eq("p2"), anyString());
        verify(entityManager, never()).createNativeQuery(anyString(), eq(String.class));
    }

    @Test
    void delete2026Aer_whenEmpty_fetchesEligibleThenDeletes() {
        when(entityManager.createNativeQuery(anyString(), eq(String.class))).thenReturn(query);
        when(query.setParameter(anyString(), org.mockito.ArgumentMatchers.any())).thenReturn(query);
        when(query.getResultList()).thenReturn(List.of("fetched-1"));

        List<String> result = service.delete2026Aer(List.of());

        assertThat(result).containsExactly("fetched-1");
        verify(workflowService).deleteProcessInstance(eq("fetched-1"), anyString());
    }

    @Test
    void delete2026Aer_whenDeleteFails_continues() {
        doThrow(new RuntimeException("boom")).when(workflowService)
            .deleteProcessInstance(eq("bad"), anyString());

        List<String> result = service.delete2026Aer(List.of("bad", "good"));

        assertThat(result).containsExactly("bad", "good");
        verify(workflowService).deleteProcessInstance(eq("good"), anyString());
    }
}
