package uk.gov.mrtm.api.account.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MrtmAccountContactInfoResponse {

    private List<MrtmAccountContactInfoDTO> contacts;

    private boolean editable;

    private Long totalItems;
}
