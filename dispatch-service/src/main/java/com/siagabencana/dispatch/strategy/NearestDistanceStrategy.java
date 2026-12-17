package com.siagabencana.dispatch.strategy;

import com.siagabencana.dispatch.dto.CandidateTeamDto;
import org.springframework.stereotype.Component;

@Component("nearestDistance")
public class NearestDistanceStrategy implements DispatchScoringStrategy {

    @Override
    public double score(CandidateTeamDto candidate) {
        return candidate.getDistanceKm();
    }
}
