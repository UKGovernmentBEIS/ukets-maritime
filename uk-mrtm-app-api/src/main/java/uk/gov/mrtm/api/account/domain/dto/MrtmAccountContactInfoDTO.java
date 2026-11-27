package uk.gov.mrtm.api.account.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import uk.gov.mrtm.api.account.domain.MrtmAccountStatus;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MrtmAccountContactInfoDTO {

    private Long accountId;

    private String accountName;

    private String imoNumber;

    private MrtmAccountStatus accountStatus;

    private String userId;
}
