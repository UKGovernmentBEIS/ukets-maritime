package uk.gov.mrtm.api.workflow.request.core.repository;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import uk.gov.mrtm.api.workflow.request.filedocument.preview.domain.DocumentPreviewStatusResponseDTO;
import uk.gov.netz.api.common.exception.BusinessException;
import uk.gov.netz.api.common.exception.ErrorCode;
import uk.gov.netz.api.workflow.request.core.domain.Request;
import uk.gov.netz.api.workflow.request.core.domain.RequestTask;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
@RequiredArgsConstructor
public class RequestCustomRepository {

    @PersistenceContext
    private EntityManager entityManager;

    private final ObjectMapper objectMapper;

    private static final String RESOURCE_TYPE_PARAMETER_NAME = "resourceType";
    private static final String RESOURCE_ID_PARAMETER_NAME = "resourceId";
    private static final String REQUEST_TYPE_PARAMETER_NAME = "requestType";
    private static final String REQUEST_TYPES_PARAMETER_NAME = "requestTypes";
    private static final String REQUEST_STATUSES_PARAMETER_NAME = "requestStatuses";
    private static final String REQUEST_TASK_TYPES_PARAMETER_NAME = "requestTaskTypes";
    private static final String YEAR_PARAMETER_NAME = "year";

    @Transactional(readOnly = true)
    public Optional<Request> findByRequestTypeAndResourceAndStatusAndYear(String requestType, String resourceType, String resourceId,
                                                                          Set<String> requestStatuses, int year) {

        final List<Request> resultList = entityManager.createNativeQuery("SELECT r.* FROM request r "
                        + "JOIN request_resource rr ON r.id = rr.request_id "
                        + "JOIN request_type rt ON r.type_id = rt.id "
                        + "WHERE rr.resource_type = :resourceType "
                        + "AND rr.resource_id = :resourceId "
                        + "AND rt.code = :requestType "
                        + "AND r.status in (:requestStatuses) "
                        + "AND cast(r.metadata->>'year' as INTEGER) = :year", Request.class)
                .setParameter(RESOURCE_TYPE_PARAMETER_NAME, resourceType)
                .setParameter(RESOURCE_ID_PARAMETER_NAME, resourceId)
                .setParameter(REQUEST_TYPE_PARAMETER_NAME, requestType)
                .setParameter(REQUEST_STATUSES_PARAMETER_NAME, requestStatuses)
                .setParameter(YEAR_PARAMETER_NAME, year)
                .getResultList();
        return resultList.stream().findFirst();
    }

    @Transactional(readOnly = true)
    public List<Request> findByRequestTypeAndResourceAndMetadataYear(String requestType, String resourceType,
                                                                     String resourceId, int year) {
        return entityManager.createNativeQuery("SELECT r.* FROM request r "
                        + "JOIN request_resource rr ON r.id = rr.request_id "
                        + "JOIN request_type rt ON r.type_id = rt.id "
                        + "WHERE rr.resource_type = :resourceType "
                        + "AND rr.resource_id = :resourceId "
                        + "AND rt.code = :requestType "
                        + "AND cast(r.metadata->>'year' as INTEGER) = :year", Request.class)
                .setParameter(RESOURCE_TYPE_PARAMETER_NAME, resourceType)
                .setParameter(RESOURCE_ID_PARAMETER_NAME, resourceId)
                .setParameter(REQUEST_TYPE_PARAMETER_NAME, requestType)
                .setParameter(YEAR_PARAMETER_NAME, year)
                .getResultList();
    }

    @Transactional(readOnly = true)
    public Request findLatestByRequestTypesAndResourceAndStatus(Set<String> requestTypes, String resourceType,
                                                                String resourceId, Set<String> requestStatuses) {
        return (Request) entityManager.createNativeQuery("SELECT r.* FROM request r "
                + "JOIN request_resource rr ON r.id = rr.request_id "
                + "JOIN request_type rt ON r.type_id = rt.id "
                + "WHERE rr.resource_type = :resourceType "
                + "AND rr.resource_id = :resourceId "
                + "AND rt.code in (:requestTypes) "
                + "AND r.status in (:requestStatuses) "
                + "ORDER BY r.submission_date desc "
                + "FETCH FIRST 1 ROW ONLY ", Request.class)
            .setParameter(RESOURCE_TYPE_PARAMETER_NAME, resourceType)
            .setParameter(RESOURCE_ID_PARAMETER_NAME, resourceId)
            .setParameter(REQUEST_TYPES_PARAMETER_NAME, requestTypes)
            .setParameter(REQUEST_STATUSES_PARAMETER_NAME, requestStatuses)
            .getSingleResult();
    }

    @Transactional
    public Optional<RequestTask> findByAccountRequestTaskTypeAndYear(
        List<String> requestTaskTypes, String requestType, String resourceType, String resourceId, int year) {

        final List<RequestTask> resultList = entityManager.createNativeQuery("SELECT rtask.* FROM request r "
                + "JOIN request_resource rr ON r.id = rr.request_id "
                + "JOIN request_type rt ON r.type_id = rt.id "
                + "JOIN request_task rtask ON rtask.request_id = r.id "
                + "JOIN request_task_type rttype ON rttype.id = rtask.type_id "
                + "WHERE rr.resource_type = :resourceType "
                + "AND rr.resource_id = :resourceId "
                + "AND rt.code = :requestType "
                + "AND rttype.code in (:requestTaskTypes) "
                + "AND cast(r.metadata->>'year' as INTEGER) = :year", RequestTask.class)
            .setParameter(RESOURCE_TYPE_PARAMETER_NAME, resourceType)
            .setParameter(RESOURCE_ID_PARAMETER_NAME, resourceId)
            .setParameter(REQUEST_TYPE_PARAMETER_NAME, requestType)
            .setParameter(REQUEST_TASK_TYPES_PARAMETER_NAME, requestTaskTypes)
            .setParameter(YEAR_PARAMETER_NAME, year)
            .getResultList();
        return resultList.stream().findFirst();
    }

    @Transactional
    public Optional<RequestTask> findByAccountAndRequestTaskType(
        List<String> requestTaskTypes, String requestType, String resourceType, String resourceId) {

        final List<RequestTask> resultList = entityManager.createNativeQuery("SELECT rtask.* FROM request r "
                + "JOIN request_resource rr ON r.id = rr.request_id "
                + "JOIN request_type rt ON r.type_id = rt.id "
                + "JOIN request_task rtask ON rtask.request_id = r.id "
                + "JOIN request_task_type rttype ON rttype.id = rtask.type_id "
                + "WHERE rr.resource_type = :resourceType "
                + "AND rr.resource_id = :resourceId "
                + "AND rt.code = :requestType "
                + "AND rttype.code in (:requestTaskTypes)", RequestTask.class)
            .setParameter(RESOURCE_TYPE_PARAMETER_NAME, resourceType)
            .setParameter(RESOURCE_ID_PARAMETER_NAME, resourceId)
            .setParameter(REQUEST_TYPE_PARAMETER_NAME, requestType)
            .setParameter(REQUEST_TASK_TYPES_PARAMETER_NAME, requestTaskTypes)
            .getResultList();
        return resultList.stream().findFirst();
    }

    @Transactional(readOnly = true)
    public DocumentPreviewStatusResponseDTO findPreviewFilesByRequestTaskId(Long requestTaskId) {
        String json = (String) entityManager.createNativeQuery(
            "SELECT CAST(jsonb_build_object( " +
            "'previewFiles', rt.payload -> 'previewFiles', " +
            "'finalDocumentsGenerationInProgress', rt.payload -> 'finalDocumentsGenerationInProgress', " +
            "'finalDocumentsGenerationSuccessful', rt.payload -> 'finalDocumentsGenerationSuccessful') AS text) " +
            "FROM request_task rt WHERE rt.id = :id", String.class)
            .setParameter("id", requestTaskId)
            .getResultStream().findFirst().orElse(null);

        try {
            return json == null ? DocumentPreviewStatusResponseDTO.builder().build()
                : objectMapper.readValue(json, DocumentPreviewStatusResponseDTO.class);
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.INTERNAL_SERVER, e);
        }
    }
}
