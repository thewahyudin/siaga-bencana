package com.siagabencana.report.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SeverityStatsDto {
    private String severity;
    private long totalReports;
    private long openReports;
    private long resolvedReports;
    private double avgResolutionMinutes;
}
