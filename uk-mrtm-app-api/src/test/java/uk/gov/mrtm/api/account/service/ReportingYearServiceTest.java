package uk.gov.mrtm.api.account.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Year;
import java.util.List;

import org.junit.jupiter.api.Test;

class ReportingYearServiceTest {

    @Test
    void calculateReportingYears_whenFirstActivityInFuture_returnsCurrentOnly() {
        Year current = Year.now();
        List<Year> years = ReportingYearService.calculateReportingYears(current.plusYears(2));
        assertThat(years).containsExactly(current);
    }

    @Test
    void calculateReportingYears_whenFirstActivityIsCurrent_returnsCurrentOnly() {
        Year current = Year.now();
        assertThat(ReportingYearService.calculateReportingYears(current)).containsExactly(current);
    }

    @Test
    void calculateReportingYears_whenFirstActivityInPast_returnsRangeInclusive() {
        Year current = Year.now();
        Year first = current.minusYears(2);
        assertThat(ReportingYearService.calculateReportingYears(first))
            .containsExactly(first, first.plusYears(1), current);
    }
}
