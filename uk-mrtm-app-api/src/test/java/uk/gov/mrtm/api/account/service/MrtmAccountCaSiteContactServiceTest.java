package uk.gov.mrtm.api.account.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import uk.gov.mrtm.api.account.domain.MrtmAccountStatus;
import uk.gov.mrtm.api.account.domain.dto.MrtmCaSiteContactSearchCriteriaDTO;
import uk.gov.mrtm.api.account.domain.dto.MrtmAccountContactInfoDTO;
import uk.gov.mrtm.api.account.domain.dto.MrtmAccountContactInfoResponse;
import uk.gov.mrtm.api.account.repository.MrtmAccountRepository;
import uk.gov.netz.api.account.domain.AccountContactType;
import uk.gov.netz.api.account.domain.enumeration.AccountStatus;
import uk.gov.netz.api.authorization.core.domain.AppAuthority;
import uk.gov.netz.api.authorization.core.domain.AppUser;
import uk.gov.netz.api.authorization.rules.domain.Scope;
import uk.gov.netz.api.authorization.rules.services.resource.CompAuthAuthorizationResourceService;
import uk.gov.netz.api.common.constants.RoleTypeConstants;
import uk.gov.netz.api.common.domain.PagingRequest;
import uk.gov.netz.api.competentauthority.CompetentAuthorityEnum;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MrtmAccountCaSiteContactServiceTest {

    @InjectMocks
    private MrtmAccountCaSiteContactService service;

    @Mock
    private MrtmAccountRepository mrtmAccountRepository;

    @Mock
    private MrtmApprovedAccountQueryService mrtmApprovedAccountQueryService;

    @Mock
    private CompAuthAuthorizationResourceService compAuthAuthorizationResourceService;

    @Test
    void getAccountsAndCaSiteContacts() {
        final CompetentAuthorityEnum ca = CompetentAuthorityEnum.ENGLAND;
        final AppUser user = AppUser.builder().roleType(RoleTypeConstants.REGULATOR)
                .authorities(List.of(AppAuthority.builder().competentAuthority(ca).build())).build();
        final PagingRequest paging = PagingRequest.builder().pageNumber(0).pageSize(10).build();
        final MrtmCaSiteContactSearchCriteriaDTO searchCriteria = MrtmCaSiteContactSearchCriteriaDTO.builder()
            .businessId("MA0001").userId("regulator-1").build();
        final Set<AccountStatus> excluded = Set.of(MrtmAccountStatus.CLOSED);
        final List<MrtmAccountContactInfoDTO> contacts = List.of(
            MrtmAccountContactInfoDTO.builder().accountId(1L).accountName("name")
                .imoNumber("1234567").accountStatus(MrtmAccountStatus.LIVE).userId("regulator-1").build());

        when(mrtmApprovedAccountQueryService.getStatusesConsideredNotApproved()).thenReturn(excluded);
        when(mrtmAccountRepository.findAccountContactsByCaAndContactType(
            PageRequest.of(0, 10), ca, AccountContactType.CA_SITE, excluded, "MA0001", "regulator-1"))
            .thenReturn(new PageImpl<>(contacts));
        when(compAuthAuthorizationResourceService.hasUserScopeToCompAuth(user, Scope.EDIT_USER)).thenReturn(true);

        MrtmAccountContactInfoResponse actual = service.getAccountsAndCaSiteContacts(user, paging, searchCriteria);

        assertEquals(MrtmAccountContactInfoResponse.builder().contacts(contacts).editable(true).totalItems(1L).build(),
            actual);
        verify(mrtmAccountRepository, times(1)).findAccountContactsByCaAndContactType(
            PageRequest.of(0, 10), ca, AccountContactType.CA_SITE, excluded, "MA0001", "regulator-1");
        verify(compAuthAuthorizationResourceService, times(1)).hasUserScopeToCompAuth(user, Scope.EDIT_USER);
    }

    @Test
    void getAccountsAndCaSiteContacts_noFilters_notEditable() {
        final CompetentAuthorityEnum ca = CompetentAuthorityEnum.ENGLAND;
        final AppUser user = AppUser.builder().roleType(RoleTypeConstants.REGULATOR)
                .authorities(List.of(AppAuthority.builder().competentAuthority(ca).build())).build();
        final PagingRequest paging = PagingRequest.builder().pageNumber(0).pageSize(10).build();
        final MrtmCaSiteContactSearchCriteriaDTO searchCriteria = MrtmCaSiteContactSearchCriteriaDTO.builder().build();
        final Set<AccountStatus> excluded = Set.of(MrtmAccountStatus.CLOSED);

        when(mrtmApprovedAccountQueryService.getStatusesConsideredNotApproved()).thenReturn(excluded);
        when(mrtmAccountRepository.findAccountContactsByCaAndContactType(
            PageRequest.of(0, 10), ca, AccountContactType.CA_SITE, excluded, null, null))
            .thenReturn(new PageImpl<>(List.of()));
        when(compAuthAuthorizationResourceService.hasUserScopeToCompAuth(user, Scope.EDIT_USER)).thenReturn(false);

        MrtmAccountContactInfoResponse actual = service.getAccountsAndCaSiteContacts(user, paging, searchCriteria);

        assertEquals(MrtmAccountContactInfoResponse.builder().contacts(List.of()).editable(false).totalItems(0L).build(),
            actual);
    }
}
