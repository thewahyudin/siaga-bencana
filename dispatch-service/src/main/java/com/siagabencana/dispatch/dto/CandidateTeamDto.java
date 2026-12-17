package com.siagabencana.dispatch.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CandidateTeamDto {
    private Long teamId;
    private String teamName;
    private String city;
    private double distanceKm;
    private double averageRating;
    private long completedCount;
}
