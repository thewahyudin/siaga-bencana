package com.siagabencana.dispatch.strategy;

import com.siagabencana.dispatch.dto.CandidateTeamDto;
import org.springframework.stereotype.Component;

@Component("severityWeighted")
public class SeverityWeightedStrategy implements DispatchScoringStrategy {

    @Override
    public double score(CandidateTeamDto candidate) {
        // Balance proximity with team track record for high-severity incidents
        double ratingBonus = candidate.getAverageRating() * 0.5;
        double experienceBonus = Math.min(candidate.getCompletedCount(), 20) * 0.1;
        return Math.max(0.0, candidate.getDistanceKm() - ratingBonus - experienceBonus);
    }
}
