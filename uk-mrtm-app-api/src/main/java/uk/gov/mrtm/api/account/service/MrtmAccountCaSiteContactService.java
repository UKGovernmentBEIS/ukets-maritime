package uk.gov.mrtm.api.account.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import uk.gov.mrtm.api.account.domain.dto.MrtmCaSiteContactSearchCriteriaDTO;
import uk.gov.mrtm.api.account.domain.dto.MrtmAccountContactInfoDTO;
import uk.gov.mrtm.api.account.domain.dto.MrtmAccountContactInfoResponse;
import uk.gov.mrtm.api.account.repository.MrtmAccountRepository;
import uk.gov.netz.api.account.domain.AccountContactType;
import uk.gov.netz.api.authorization.core.domain.AppUser;
import uk.gov.netz.api.authorization.rules.domain.Scope;
import uk.gov.netz.api.authorization.rules.services.resource.CompAuthAuthorizationResourceService;
import uk.gov.netz.api.common.domain.PagingRequest;

@Service
@RequiredArgsConstructor
public class MrtmAccountCaSiteContactService {

    private final MrtmAccountRepository mrtmAccountRepository;
    private final MrtmApprovedAccountQueryService mrtmApprovedAccountQueryService;
    private final CompAuthAuthorizationResourceService compAuthAuthorizationResourceService;

    public MrtmAccountContactInfoResponse getAccountsAndCaSiteContacts(AppUser user, PagingRequest paging,
                                                                         MrtmCaSiteContactSearchCriteriaDTO searchCriteria) {
        PageRequest pageable = PageRequest.of(paging.getPageNumber(), paging.getPageSize());

        Page<MrtmAccountContactInfoDTO> contacts = mrtmAccountRepository.findAccountContactsByCaAndContactType(
            pageable,
            user.getCompetentAuthority(),
            AccountContactType.CA_SITE,
            mrtmApprovedAccountQueryService.getStatusesConsideredNotApproved(),
            searchCriteria.getBusinessId(),
            searchCriteria.getUserId());

        boolean isEditable = compAuthAuthorizationResourceService.hasUserScopeToCompAuth(user, Scope.EDIT_USER);

        return MrtmAccountContactInfoResponse.builder()
                .contacts(contacts.getContent())
                .totalItems(contacts.getTotalElements())
                .editable(isEditable)
                .build();
    }
}
