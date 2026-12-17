package com.siagabencana.report.dto;

import com.siagabencana.report.model.Severity;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreateReportRequest {
    @NotNull
    @Positive
    private Long disasterTypeId;

    @NotNull
    private Severity severity;

    @DecimalMin("-90.0")
    @DecimalMax("90.0")
    private double latitude;

    @DecimalMin("-180.0")
    @DecimalMax("180.0")
    private double longitude;

    @NotBlank
    private String address;

    private String description;

    @NotBlank
    private String informantName;

    @NotBlank
    private String informantPhone;
}
