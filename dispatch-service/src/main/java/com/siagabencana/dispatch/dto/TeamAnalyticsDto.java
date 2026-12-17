package com.siagabencana.dispatch.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TeamAnalyticsDto {
    private Long teamId;
    private String teamName;
    private String city;
    private String availability;
    private long totalAssignments;
    private long resolvedAssignments;
    private double averageRating;
    private int performanceRank;
}
