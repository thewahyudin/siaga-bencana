package com.siagabencana.dispatch.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TeamPerformanceSummary {
    private int totalTeams;
    private long availableTeams;
    private double overallAverageRating;
    private Map<String, Long> availableTeamsByCity;
    private List<TeamAnalyticsDto> topPerformers;
}
