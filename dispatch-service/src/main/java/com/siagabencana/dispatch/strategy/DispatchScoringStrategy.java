package com.siagabencana.dispatch.strategy;

import com.siagabencana.dispatch.dto.CandidateTeamDto;

public interface DispatchScoringStrategy {
    // Lower score means higher priority
    double score(CandidateTeamDto candidate);
}
