package uk.gov.mrtm.api.account.service.reportingstatus;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Year;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import uk.gov.mrtm.api.account.domain.AccountReportingStatus;
import uk.gov.mrtm.api.account.domain.dto.AccountReportingStatusDTO;
import uk.gov.mrtm.api.account.domain.dto.AccountReportingStatusListResponse;
import uk.gov.mrtm.api.account.repository.AccountReportingStatusRepository;
import uk.gov.mrtm.api.account.transform.AccountReportingStatusMapper;
import uk.gov.netz.api.common.exception.BusinessException;
import uk.gov.netz.api.common.exception.ErrorCode;

@ExtendWith(MockitoExtension.class)
class AccountReportingStatusQueryServiceTest {

    @InjectMocks
    private AccountReportingStatusQueryService service;

    @Mock
    private AccountReportingStatusRepository repository;

    @Mock
    private AccountReportingStatusMapper mapper;

    @Test
    void getAllReportingStatuses() {
        Long accountId = 1L;
        AccountReportingStatus entity = mock(AccountReportingStatus.class);
        AccountReportingStatusDTO dto = mock(AccountReportingStatusDTO.class);
        Page<AccountReportingStatus> page = mock(Page.class);

        when(repository.findByAccountIdOrderByYearDesc(PageRequest.of(0, 10), accountId)).thenReturn(page);
        when(page.get()).thenReturn(Stream.of(entity));
        when(page.getTotalElements()).thenReturn(1L);
        when(mapper.toReportingStatusDTOIgnoreReason(entity)).thenReturn(dto);

        AccountReportingStatusListResponse response = service.getAllReportingStatuses(accountId, 0, 10);

        assertThat(response.getReportingStatusList()).containsExactly(dto);
        assertThat(response.getTotal()).isEqualTo(1L);
        verify(repository).findByAccountIdOrderByYearDesc(PageRequest.of(0, 10), accountId);
    }

    @Test
    void getReportingStatusByYear_whenFound_returnsDto() {
        AccountReportingStatus entity = mock(AccountReportingStatus.class);
        AccountReportingStatusDTO dto = mock(AccountReportingStatusDTO.class);
        when(repository.findByAccountIdAndYear(1L, Year.of(2024))).thenReturn(entity);
        when(mapper.toReportingStatusDTO(entity)).thenReturn(dto);

        assertThat(service.getReportingStatusByYear(1L, Year.of(2024))).isEqualTo(dto);
    }

    @Test
    void getReportingStatusByYear_whenMissing_throws() {
        when(repository.findByAccountIdAndYear(1L, Year.of(2024))).thenReturn(null);

        assertThatThrownBy(() -> service.getReportingStatusByYear(1L, Year.of(2024)))
            .isInstanceOf(BusinessException.class)
            .extracting(ex -> ((BusinessException) ex).getErrorCode())
            .isEqualTo(ErrorCode.RESOURCE_NOT_FOUND);
    }
}
