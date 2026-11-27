package uk.gov.mrtm.api.account.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Sort;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MrtmVbSiteContactSearchCriteriaDTO {

    /**
     * Sentinel for {@code userId}: no assignee filter (same as omitting {@code userId}).
     */
    public static final String SITE_CONTACTS_ALL = "SITE_CONTACTS_ALL";

    /**
     * Sentinel for {@code userId}: only accounts with no site contact assignee.
     */
    public static final String SITE_CONTACTS_UNASSIGNED = "SITE_CONTACTS_UNASSIGNED";

    @Size(max = 255)
    private String businessId;

    @Size(max = 255)
    @Schema(description = "Assignee filter. Omit/null or SITE_CONTACTS_ALL = all assignees; "
        + "SITE_CONTACTS_UNASSIGNED = unassigned only; otherwise the assignee user id.")
    private String userId;

    @Builder.Default
    private Sort.Direction direction = Sort.Direction.ASC;
}
