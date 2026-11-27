package uk.gov.mrtm.api.account.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import uk.gov.mrtm.api.account.domain.MrtmAccountStatus;
import uk.gov.mrtm.api.account.domain.dto.MrtmAccountContactInfoDTO;
import uk.gov.mrtm.api.account.domain.dto.MrtmAccountContactInfoResponse;
import uk.gov.mrtm.api.account.domain.dto.MrtmVbSiteContactSearchCriteriaDTO;
import uk.gov.mrtm.api.account.repository.MrtmAccountRepository;
import uk.gov.netz.api.account.domain.AccountContactType;
import uk.gov.netz.api.authorization.core.domain.AppAuthority;
import uk.gov.netz.api.authorization.core.domain.AppUser;
import uk.gov.netz.api.authorization.rules.domain.Scope;
import uk.gov.netz.api.authorization.rules.services.resource.VerificationBodyAuthorizationResourceService;
import uk.gov.netz.api.common.constants.RoleTypeConstants;
import uk.gov.netz.api.common.domain.PagingRequest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MrtmAccountVbSiteContactServiceTest {

    @InjectMocks
    private MrtmAccountVbSiteContactService service;

    @Mock
    private MrtmAccountRepository mrtmAccountRepository;

    @Mock
    private VerificationBodyAuthorizationResourceService verificationBodyAuthorizationResourceService;

    @Test
    void getAccountsAndVbSiteContacts() {
        final Long vbId = 1L;
        final AppUser user = AppUser.builder().roleType(RoleTypeConstants.VERIFIER)
                .authorities(List.of(AppAuthority.builder().verificationBodyId(vbId).build())).build();
        final PagingRequest paging = PagingRequest.builder().pageNumber(0).pageSize(10).build();
        final MrtmVbSiteContactSearchCriteriaDTO searchCriteria = MrtmVbSiteContactSearchCriteriaDTO.builder()
            .businessId("MA0001").userId("verifier-1").direction(Sort.Direction.DESC).build();
        final List<MrtmAccountContactInfoDTO> contacts = List.of(
            MrtmAccountContactInfoDTO.builder().accountId(1L).accountName("name")
                .imoNumber("1234567").accountStatus(MrtmAccountStatus.LIVE).userId("verifier-1").build());
        final Page<MrtmAccountContactInfoDTO> page = new PageImpl<>(contacts);

        when(mrtmAccountRepository.findAccountContactsByVbAndContactType(
            PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "name")), vbId, AccountContactType.VB_SITE, "MA0001", "verifier-1")).thenReturn(page);
        when(verificationBodyAuthorizationResourceService.hasUserScopeToVerificationBody(user, vbId, Scope.EDIT_USER))
            .thenReturn(true);

        MrtmAccountContactInfoResponse actual = service.getAccountsAndVbSiteContacts(user, paging, searchCriteria);

        assertEquals(MrtmAccountContactInfoResponse.builder().contacts(contacts).editable(true).totalItems(1L).build(),
            actual);
        verify(mrtmAccountRepository, times(1)).findAccountContactsByVbAndContactType(
            PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "name")), vbId, AccountContactType.VB_SITE, "MA0001", "verifier-1");
        verify(verificationBodyAuthorizationResourceService, times(1))
            .hasUserScopeToVerificationBody(user, vbId, Scope.EDIT_USER);
    }

    @Test
    void getAccountsAndVbSiteContacts_noFilters_nullDirection_notEditable() {
        final Long vbId = 1L;
        final AppUser user = AppUser.builder().roleType(RoleTypeConstants.VERIFIER)
                .authorities(List.of(AppAuthority.builder().verificationBodyId(vbId).build())).build();
        final PagingRequest paging = PagingRequest.builder().pageNumber(0).pageSize(10).build();
        final MrtmVbSiteContactSearchCriteriaDTO searchCriteria = MrtmVbSiteContactSearchCriteriaDTO.builder().direction(null).build();

        when(mrtmAccountRepository.findAccountContactsByVbAndContactType(
            PageRequest.of(0, 10, Sort.by(Sort.Direction.ASC, "name")), vbId, AccountContactType.VB_SITE, null, null)).thenReturn(new PageImpl<>(List.of()));
        when(verificationBodyAuthorizationResourceService.hasUserScopeToVerificationBody(user, vbId, Scope.EDIT_USER))
            .thenReturn(false);

        MrtmAccountContactInfoResponse actual = service.getAccountsAndVbSiteContacts(user, paging, searchCriteria);

        assertEquals(MrtmAccountContactInfoResponse.builder().contacts(List.of()).editable(false).totalItems(0L).build(),
            actual);
    }
}
