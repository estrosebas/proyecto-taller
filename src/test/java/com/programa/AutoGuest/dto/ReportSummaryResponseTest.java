package com.programa.AutoGuest.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class ReportSummaryResponseTest {

    @Test
    void constructorSanitizesNullableCollectionsAndAmounts() {
        ReportSummaryResponse report = new ReportSummaryResponse(
            LocalDate.of(2026, 4, 1),
            LocalDate.of(2026, 4, 30),
            0,
            0,
            null,
            0,
            0,
            null,
            null,
            null,
            null,
            null,
            null,
            "  Sin observaciones  "
        );

        assertThat(report.totalIncome()).isZero();
        assertThat(report.performedServices()).isEmpty();
        assertThat(report.attendedCustomers()).isEmpty();
        assertThat(report.attendedVehicles()).isEmpty();
        assertThat(report.commonServices()).isEmpty();
        assertThat(report.topCustomers()).isEmpty();
        assertThat(report.topVehicles()).isEmpty();
        assertThat(report.observations()).isEqualTo("Sin observaciones");
    }
}
