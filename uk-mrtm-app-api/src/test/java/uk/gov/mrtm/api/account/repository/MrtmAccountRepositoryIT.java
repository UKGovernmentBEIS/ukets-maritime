package uk.gov.mrtm.api.account.repository;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.test.annotation.DirtiesContext;
import org.testcontainers.junit.jupiter.Testcontainers;
import uk.gov.mrtm.api.account.domain.MrtmAccount;
import uk.gov.mrtm.api.account.domain.MrtmAccountStatus;
import uk.gov.mrtm.api.account.domain.MrtmEmissionTradingScheme;
import uk.gov.mrtm.api.account.domain.dto.MrtmAccountContactInfoDTO;
import uk.gov.mrtm.api.account.domain.dto.MrtmAccountInfoDTO;
import uk.gov.mrtm.api.account.domain.dto.MrtmCaSiteContactSearchCriteriaDTO;
import uk.gov.mrtm.api.account.domain.dto.MrtmVbSiteContactSearchCriteriaDTO;
import uk.gov.mrtm.api.common.domain.AddressState;
import uk.gov.netz.api.account.domain.AccountContactType;
import uk.gov.netz.api.common.AbstractContainerBaseTest;
import uk.gov.netz.api.competentauthority.CompetentAuthorityEnum;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
@Testcontainers
@DataJpaTest
@Import(ObjectMapper.class)
class MrtmAccountRepositoryIT extends AbstractContainerBaseTest {

    @Autowired
    private MrtmAccountRepository repository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void existsByImoNumber() {
        String imoNumber1 = "0000000";
        String imoNumber2 = "0000001";
        createAccount(1L, imoNumber1, null, CompetentAuthorityEnum.ENGLAND);
        createAccount(2L, imoNumber2, null, CompetentAuthorityEnum.ENGLAND);

        assertTrue(repository.existsByImoNumber(imoNumber1));
        assertTrue(repository.existsByImoNumber(imoNumber2));
        assertFalse(repository.existsByImoNumber("0000002"));
    }

    @Test
    void findAllByStatusIn() {
        MrtmAccount account1 = createAccount(1L, "0000000", null, CompetentAuthorityEnum.ENGLAND);

        assertEquals(1, repository.findAllByStatusIn(List.of(MrtmAccountStatus.NEW)).size());
        assertEquals(account1, repository.findAllByStatusIn(List.of(MrtmAccountStatus.NEW)).getFirst());
        assertEquals(0, repository.findAllByStatusIn(List.of(MrtmAccountStatus.WITHDRAWN)).size());
    }

    @Test
    void findByImoNumber() {
        String imoNumber1 = "0000000";
        String imoNumber2 = "0000001";
        MrtmAccount account1 = createAccount(1L, imoNumber1, null, CompetentAuthorityEnum.ENGLAND);
        MrtmAccount account2 = createAccount(2L, imoNumber2, null, CompetentAuthorityEnum.ENGLAND);

        assertEquals(account1, repository.findByImoNumber(imoNumber1).get());
        assertEquals(account2, repository.findByImoNumber(imoNumber2).get());
        assertTrue(repository.findByImoNumber("0000002").isEmpty());
    }

    @Test
    void findAccountIdByImoNumber() {
        String imoNumber1 = "0000000";
        String imoNumber2 = "0000001";
        long accountId1 = 1L;
        long accountId2 = 2L;
        createAccount(accountId1, imoNumber1, null, CompetentAuthorityEnum.ENGLAND);
        createAccount(accountId2, imoNumber2, null, CompetentAuthorityEnum.ENGLAND);

        assertEquals(accountId1, repository.findAccountIdByImoNumber(imoNumber1).get());
        assertEquals(accountId2, repository.findAccountIdByImoNumber(imoNumber2).get());
        assertTrue(repository.findAccountIdByImoNumber("0000002").isEmpty());
    }


    @Test
    void findVerificationBodyIdByImoNumber() {
        String imoNumber1 = "0000000";
        long accountId1 = 1L;
        createAccount(accountId1, imoNumber1, null, CompetentAuthorityEnum.ENGLAND);

        assertEquals(100L, repository.findVerificationBodyIdByImoNumber(imoNumber1).get());
        assertTrue(repository.findVerificationBodyIdByImoNumber("0000002").isEmpty());
    }

    @Test
    void findByImoNumberForUpdate() {
        String imoNumber = "0000099";
        MrtmAccount account = createAccount(99L, imoNumber, null, CompetentAuthorityEnum.ENGLAND);

        assertEquals(account, repository.findByImoNumberForUpdate(imoNumber).get());
        assertTrue(repository.findByImoNumberForUpdate("0000098").isEmpty());
    }

    @Test
    void findByBusinessId() {
        long accountId1 = 1234L;
        long accountId2 = 4321L;

        MrtmAccount account1 = createAccount(accountId1, "0000000", null, CompetentAuthorityEnum.ENGLAND);
        MrtmAccount account2 = createAccount(accountId2, "0000001", null, CompetentAuthorityEnum.ENGLAND);

        assertEquals(account1, repository.findByBusinessId(String.valueOf(accountId1)));
        assertEquals(account2, repository.findByBusinessId(String.valueOf(accountId2)));
        assertNull(repository.findByBusinessId("1"));
    }

    @Test
    void findByRegistryId() {
        int registryId1 = 1234567;
        int registryId2 = 7654321;

        createAccount(1234L, "1111111", registryId1, CompetentAuthorityEnum.ENGLAND);

        assertTrue(repository.findByRegistryId(registryId1).isPresent());
        assertFalse(repository.findByRegistryId(registryId2).isPresent());
    }

    @Test
    void findByUserId() {
        String imoNumber1 = "0000000";
        String imoNumber2 = "0000001";
        String imoNumber3 = "0000003";
        String contactValue1 = "01";
        String contactValue2 = "02";
        MrtmAccount account1 = createAccountWithContacts(1L, imoNumber1, contactValue1);
        MrtmAccount account2 = createAccountWithContacts(2L, imoNumber2, contactValue2);
        MrtmAccount account3 = createAccountWithContacts(3L, imoNumber3, contactValue1);

        assertEquals(List.of(account1, account3), repository.findByUserId("primaryContact" + contactValue1));
        assertEquals(List.of(account2), repository.findByUserId("secondaryContact" + contactValue2));
        assertEquals(List.of(), repository.findByUserId("notExistingServiceContact"));
    }

    @Test
    void existsByImoNumberAndId() {
        String imoNumber1 = "0000001";
        String imoNumber2 = "0000002";
        Long accountId1 = 1L;
        Long accountId2 = 2L;
        createAccount(accountId1, imoNumber1, null, CompetentAuthorityEnum.ENGLAND);
        createAccount(accountId2, imoNumber2, null, CompetentAuthorityEnum.ENGLAND);

        assertTrue(repository.existsByImoNumberAndId(imoNumber1, accountId1));
        assertTrue(repository.existsByImoNumberAndId(imoNumber2, accountId2));
        assertFalse(repository.existsByImoNumberAndId("0000002", 3L));
        assertFalse(repository.existsByImoNumberAndId(imoNumber1, accountId2));
    }

    @Test
    void findAllByCA() {
        String imoNumber1 = "0000001";
        String imoNumber2 = "0000002";
        Long accountId1 = 1L;
        Long accountId2 = 2L;

        MrtmAccountInfoDTO dto1 = MrtmAccountInfoDTO.builder()
            .id(accountId1).name("name").businessId(accountId1.toString()).imoNumber(imoNumber1)
            .build();
        createAccount(accountId1, imoNumber1, null, CompetentAuthorityEnum.ENGLAND);
        createAccount(accountId2, imoNumber2, null, CompetentAuthorityEnum.SCOTLAND);

        List<MrtmAccountInfoDTO> accountInfoDTOs = repository.findAllByCA(CompetentAuthorityEnum.ENGLAND);

        assertThat(accountInfoDTOs).hasSize(1);
        assertThat(new ArrayList<>(accountInfoDTOs).getFirst()).isEqualTo(dto1);
    }

    @Test
    void findAllByAccountIdIn() {
        String imoNumber1 = "0000001";
        String imoNumber2 = "0000002";
        Long accountId1 = 1L;
        Long accountId2 = 2L;
        MrtmAccountInfoDTO dto1 = MrtmAccountInfoDTO.builder()
            .id(accountId1).name("name").businessId(accountId1.toString()).imoNumber(imoNumber1)
            .build();
        createAccount(accountId1, imoNumber1, null, CompetentAuthorityEnum.ENGLAND);
        createAccount(accountId2, imoNumber2, null, CompetentAuthorityEnum.SCOTLAND);

        List<MrtmAccountInfoDTO> accountInfoDTOs = repository.findAllByAccountIdIn(Set.of(accountId1));

        assertThat(accountInfoDTOs).hasSize(1);
        assertThat(new ArrayList<>(accountInfoDTOs).getFirst()).isEqualTo(dto1);
    }

    @Test
    void findAccountContactsByVbAndContactType() {
        final Long vbId = 100L;
        MrtmAccount account1 = createAccount(1L, "0000001", null, CompetentAuthorityEnum.ENGLAND);
        account1.setName("Bravo");
        account1.getContacts().put(AccountContactType.VB_SITE, "verifier-1");
        MrtmAccount account2 = createAccount(2L, "0000002", null, CompetentAuthorityEnum.ENGLAND);
        account2.setName("Alpha");
        account2.getContacts().put(AccountContactType.VB_SITE, "verifier-2");
        createAccount(3L, "0000003", null, CompetentAuthorityEnum.ENGLAND).setName("Charlie"); // unassigned
        MrtmAccount otherVbAccount = createAccount(4L, "0000004", null, CompetentAuthorityEnum.ENGLAND);
        otherVbAccount.setVerificationBodyId(200L);
        entityManager.flush();
        entityManager.clear();

        // no filters: all accounts of the VB, unassigned included, paged, sorted by name asc
        Page<MrtmAccountContactInfoDTO> all = repository.findAccountContactsByVbAndContactType(
            PageRequest.of(0, 2, Sort.by(Sort.Direction.ASC, "name")), vbId, AccountContactType.VB_SITE, null, null);
        assertThat(all.getTotalElements()).isEqualTo(3);
        assertThat(all.getContent()).hasSize(2);
        assertThat(all.getContent().getFirst())
            .isEqualTo(new MrtmAccountContactInfoDTO(2L, "Alpha", "0000002", MrtmAccountStatus.NEW, "verifier-2"));
        assertThat(all.getContent()).extracting(MrtmAccountContactInfoDTO::getAccountName).containsExactly("Alpha", "Bravo");

        // sorted by name desc
        Page<MrtmAccountContactInfoDTO> desc = repository.findAccountContactsByVbAndContactType(
            PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "name")), vbId, AccountContactType.VB_SITE, null, null);
        assertThat(desc.getContent()).extracting(MrtmAccountContactInfoDTO::getAccountName)
            .containsExactly("Charlie", "Bravo", "Alpha");

        // filter by business id (exact)
        Page<MrtmAccountContactInfoDTO> byBusinessId = repository.findAccountContactsByVbAndContactType(
            PageRequest.of(0, 10), vbId, AccountContactType.VB_SITE, "2", null);
        assertThat(byBusinessId.getContent()).extracting(MrtmAccountContactInfoDTO::getAccountId).containsExactly(2L);

        // filter by assigned verifier
        Page<MrtmAccountContactInfoDTO> byUserId = repository.findAccountContactsByVbAndContactType(
            PageRequest.of(0, 10), vbId, AccountContactType.VB_SITE, null, "verifier-1");
        assertThat(byUserId.getContent()).extracting(MrtmAccountContactInfoDTO::getAccountId).containsExactly(1L);

        // business id + verifier combined
        Page<MrtmAccountContactInfoDTO> combined = repository.findAccountContactsByVbAndContactType(
            PageRequest.of(0, 10), vbId, AccountContactType.VB_SITE, "1", "verifier-1");
        assertThat(combined.getContent()).extracting(MrtmAccountContactInfoDTO::getAccountId).containsExactly(1L);

        // no match
        Page<MrtmAccountContactInfoDTO> none = repository.findAccountContactsByVbAndContactType(
            PageRequest.of(0, 10), vbId, AccountContactType.VB_SITE, "2", "verifier-1");
        assertThat(none.getTotalElements()).isZero();

        // SITE_CONTACTS_ALL — same as omitting userId
        Page<MrtmAccountContactInfoDTO> allSentinel = repository.findAccountContactsByVbAndContactType(
            PageRequest.of(0, 10), vbId, AccountContactType.VB_SITE, null,
            MrtmVbSiteContactSearchCriteriaDTO.SITE_CONTACTS_ALL);
        assertThat(allSentinel.getTotalElements()).isEqualTo(3);

        // SITE_CONTACTS_UNASSIGNED — only accounts with no assignee
        Page<MrtmAccountContactInfoDTO> unassigned = repository.findAccountContactsByVbAndContactType(
            PageRequest.of(0, 10), vbId, AccountContactType.VB_SITE, null,
            MrtmVbSiteContactSearchCriteriaDTO.SITE_CONTACTS_UNASSIGNED);
        assertThat(unassigned.getTotalElements()).isEqualTo(1);
        assertThat(unassigned.getContent()).extracting(MrtmAccountContactInfoDTO::getAccountId).containsExactly(3L);
        assertThat(unassigned.getContent().getFirst().getUserId()).isNull();
    }

    @Test
    void findAccountContactsByCaAndContactType() {
        final CompetentAuthorityEnum ca = CompetentAuthorityEnum.ENGLAND;
        final Set<MrtmAccountStatus> excluded = Set.of(MrtmAccountStatus.CLOSED);

        MrtmAccount account1 = createAccount(1L, "0000001", null, ca);
        account1.setName("Bravo");
        account1.getContacts().put(AccountContactType.CA_SITE, "regulator-1");
        MrtmAccount account2 = createAccount(2L, "0000002", null, ca);
        account2.setName("Alpha");
        account2.getContacts().put(AccountContactType.CA_SITE, "regulator-2");
        createAccount(3L, "0000003", null, ca).setName("Charlie"); // unassigned
        MrtmAccount closed = createAccount(4L, "0000004", null, ca);
        closed.setName("Closed");
        closed.setStatus(MrtmAccountStatus.CLOSED);
        createAccount(5L, "0000005", null, CompetentAuthorityEnum.SCOTLAND); // other CA
        entityManager.flush();
        entityManager.clear();

        Page<MrtmAccountContactInfoDTO> all = repository.findAccountContactsByCaAndContactType(
            PageRequest.of(0, 10), ca, AccountContactType.CA_SITE, excluded, null, null);
        assertThat(all.getTotalElements()).isEqualTo(3);
        assertThat(all.getContent()).extracting(MrtmAccountContactInfoDTO::getAccountName)
            .containsExactly("Alpha", "Bravo", "Charlie");
        assertThat(all.getContent().getFirst())
            .isEqualTo(new MrtmAccountContactInfoDTO(2L, "Alpha", "0000002", MrtmAccountStatus.NEW, "regulator-2"));

        Page<MrtmAccountContactInfoDTO> byBusinessId = repository.findAccountContactsByCaAndContactType(
            PageRequest.of(0, 10), ca, AccountContactType.CA_SITE, excluded, "1", null);
        assertThat(byBusinessId.getContent()).extracting(MrtmAccountContactInfoDTO::getAccountId).containsExactly(1L);

        Page<MrtmAccountContactInfoDTO> byUserId = repository.findAccountContactsByCaAndContactType(
            PageRequest.of(0, 10), ca, AccountContactType.CA_SITE, excluded, null, "regulator-1");
        assertThat(byUserId.getContent()).extracting(MrtmAccountContactInfoDTO::getAccountId).containsExactly(1L);

        Page<MrtmAccountContactInfoDTO> none = repository.findAccountContactsByCaAndContactType(
            PageRequest.of(0, 10), ca, AccountContactType.CA_SITE, excluded, "1", "regulator-2");
        assertThat(none.getTotalElements()).isZero();

        Page<MrtmAccountContactInfoDTO> allSentinel = repository.findAccountContactsByCaAndContactType(
            PageRequest.of(0, 10), ca, AccountContactType.CA_SITE, excluded, null,
            MrtmCaSiteContactSearchCriteriaDTO.SITE_CONTACTS_ALL);
        assertThat(allSentinel.getTotalElements()).isEqualTo(3);

        Page<MrtmAccountContactInfoDTO> unassigned = repository.findAccountContactsByCaAndContactType(
            PageRequest.of(0, 10), ca, AccountContactType.CA_SITE, excluded, null,
            MrtmCaSiteContactSearchCriteriaDTO.SITE_CONTACTS_UNASSIGNED);
        assertThat(unassigned.getTotalElements()).isEqualTo(1);
        assertThat(unassigned.getContent()).extracting(MrtmAccountContactInfoDTO::getAccountId).containsExactly(3L);
        assertThat(unassigned.getContent().getFirst().getUserId()).isNull();
    }

    private MrtmAccount createAccount(Long id, String imoNumber, Integer registryId,
                                      CompetentAuthorityEnum competentAuthority) {
        MrtmAccount account = MrtmAccount.builder()
                .id(id)
                .businessId(String.valueOf(id))
                .registryId(registryId)
                .name("name")
                .verificationBodyId(100L)
                .competentAuthority(competentAuthority)
                .status(MrtmAccountStatus.NEW)
                .emissionTradingScheme(MrtmEmissionTradingScheme.UK_MARITIME_EMISSION_TRADING_SCHEME)
                .imoNumber(imoNumber)
                .firstMaritimeActivityDate(LocalDate.now())
                .address(AddressState.builder()
                        .line1("line1")
                        .city("city")
                        .country("EN")
                        .build()
                )
                .build();

        entityManager.persist(account);
        return account;
    }

    private MrtmAccount createAccountWithContacts(Long id, String imoNumber, String contactValue){

        MrtmAccount account = createAccount(id, imoNumber, null, CompetentAuthorityEnum.ENGLAND);
        account.getContacts().put(AccountContactType.PRIMARY, "primaryContact" + contactValue);
        account.getContacts().put(AccountContactType.SECONDARY, "secondaryContact" + contactValue);
        account.getContacts().put(AccountContactType.SERVICE, "serviceContact" + contactValue);
        account.getContacts().put(AccountContactType.FINANCIAL, "financialContact" + contactValue);

        return account;
    }
}
