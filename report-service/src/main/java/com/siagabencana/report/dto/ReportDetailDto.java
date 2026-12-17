package com.siagabencana.report.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ReportDetailDto {
    private Long id;
    private Long disasterTypeId;
    private String disasterName;
    private String severity;
    private String status;
    private double latitude;
    private double longitude;
    private String address;
    private String description;
    private String informantName;
    private String informantPhone;
    private LocalDateTime createdAt;
}
