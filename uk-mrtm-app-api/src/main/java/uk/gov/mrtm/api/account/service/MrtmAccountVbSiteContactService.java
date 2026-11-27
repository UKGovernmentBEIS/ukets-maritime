package uk.gov.mrtm.api.account.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import uk.gov.mrtm.api.account.domain.dto.MrtmAccountContactInfoDTO;
import uk.gov.mrtm.api.account.domain.dto.MrtmAccountContactInfoResponse;
import uk.gov.mrtm.api.account.domain.dto.MrtmVbSiteContactSearchCriteriaDTO;
import uk.gov.mrtm.api.account.repository.MrtmAccountRepository;
import uk.gov.netz.api.account.domain.AccountContactType;
import uk.gov.netz.api.authorization.core.domain.AppUser;
import uk.gov.netz.api.authorization.rules.domain.Scope;
import uk.gov.netz.api.authorization.rules.services.resource.VerificationBodyAuthorizationResourceService;
import uk.gov.netz.api.common.domain.PagingRequest;

@Service
@RequiredArgsConstructor
public class MrtmAccountVbSiteContactService {

    private final MrtmAccountRepository mrtmAccountRepository;
    private final VerificationBodyAuthorizationResourceService verificationBodyAuthorizationResourceService;

    public MrtmAccountContactInfoResponse getAccountsAndVbSiteContacts(AppUser user, PagingRequest paging,
                                                                         MrtmVbSiteContactSearchCriteriaDTO searchCriteria) {
        Long vbId = user.getVerificationBodyId();
        Sort.Direction direction = searchCriteria.getDirection() != null ? searchCriteria.getDirection() : Sort.Direction.ASC;
        PageRequest pageable = PageRequest.of(paging.getPageNumber(), paging.getPageSize(), Sort.by(direction, "name"));

        Page<MrtmAccountContactInfoDTO> contacts = mrtmAccountRepository.findAccountContactsByVbAndContactType(
            pageable, vbId, AccountContactType.VB_SITE, searchCriteria.getBusinessId(), searchCriteria.getUserId());

        boolean isEditable = verificationBodyAuthorizationResourceService.hasUserScopeToVerificationBody(user, vbId, Scope.EDIT_USER);

        return MrtmAccountContactInfoResponse.builder()
                .contacts(contacts.getContent())
                .totalItems(contacts.getTotalElements())
                .editable(isEditable)
                .build();
    }
}
