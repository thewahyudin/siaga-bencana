package com.siagabencana.report.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Report {
    private Long id;
    private Long disasterTypeId;
    private Long informantId;
    private Severity severity;
    private double latitude;
    private double longitude;
    private String address;
    private String description;
    private ReportStatus status;
    private LocalDateTime createdAt;
}
