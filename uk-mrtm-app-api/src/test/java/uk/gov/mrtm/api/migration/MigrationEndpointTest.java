package uk.gov.mrtm.api.migration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MigrationEndpointTest {

    @Mock
    private MigrationService migrationService;

    private MigrationEndpoint endpoint;

    @BeforeEach
    void setUp() {
        lenient().when(migrationService.getResource()).thenReturn("accounts");
        endpoint = new MigrationEndpoint(List.of(migrationService));
    }

    @Test
    void migrate_whenCsvEmpty_returnsPrompt() {
        assertThat(endpoint.migrate("accounts", ExecutionMode.COMMIT, null))
            .containsExactly("Please insert details for at least one account creation");
        assertThat(endpoint.migrate("accounts", ExecutionMode.DRY, ""))
            .containsExactly("Please insert details for at least one account creation");
        verifyNoInteractions(migrationService);
    }

    @Test
    void migrate_whenUnknownResource_throws() {
        assertThatThrownBy(() -> endpoint.migrate("unknown", ExecutionMode.COMMIT, "csv"))
            .isInstanceOf(UnsupportedOperationException.class)
            .hasMessageContaining("resource not supported");
    }

    @Test
    void migrate_commit_delegatesToService() {
        when(migrationService.migrate("csv")).thenReturn(List.of("ok"));

        assertThat(endpoint.migrate("accounts", ExecutionMode.COMMIT, "csv")).containsExactly("ok");
        verify(migrationService).migrate("csv");
    }

    @Test
    void migrate_dry_returnsErrorsFromDryRunException() {
        doThrow(new DryRunException(List.of("err1", "err2")))
            .when(migrationService).migrateDryRun("csv");

        assertThat(endpoint.migrate("accounts", ExecutionMode.DRY, "csv"))
            .containsExactly("err1", "err2");
    }

    @Test
    void migrate_dry_whenNoErrors_returnsEmpty() {
        assertThat(endpoint.migrate("accounts", ExecutionMode.DRY, "csv")).isEmpty();
        verify(migrationService).migrateDryRun("csv");
    }
}
