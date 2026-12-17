package com.siagabencana.dispatch;

import com.siagabencana.dispatch.dto.RegisterTeamRequest;
import com.siagabencana.dispatch.dto.TeamAnalyticsDto;
import com.siagabencana.dispatch.dto.TeamPerformanceSummary;
import com.siagabencana.dispatch.exception.BusinessException;
import com.siagabencana.dispatch.repository.TeamRepository;
import com.siagabencana.dispatch.service.TeamService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TeamServiceTest {

    @Mock
    private TeamRepository teamRepository;

    private TeamService teamService;

    @BeforeEach
    void setUp() {
        teamService = new TeamService(teamRepository);
    }

    @Test
    void registerTeamShouldInsertTeamAndDistinctCompetencies() {
        RegisterTeamRequest request = new RegisterTeamRequest(
                "Tim Rescue Barat", "Jakarta Barat", "Jl. Daan Mogot",
                -6.16, 106.75, "0812999888", List.of(1L, 2L, 1L)
        );
        when(teamRepository.findIdByPhone("0812999888")).thenReturn(Optional.empty());
        when(teamRepository.insert(any())).thenReturn(7L);

        long teamId = teamService.registerTeam(request);

        assertThat(teamId).isEqualTo(7L);
        verify(teamRepository, times(1)).addCompetency(7L, 1L);
        verify(teamRepository, times(1)).addCompetency(7L, 2L);
    }

    @Test
    void registerTeamShouldRejectDuplicatePhone() {
        RegisterTeamRequest request = new RegisterTeamRequest(
                "Tim Dup", "Jakarta", "Jl. X", -6.2, 106.8, "0811100001", List.of(1L)
        );
        when(teamRepository.findIdByPhone("0811100001")).thenReturn(Optional.of(1L));

        assertThatThrownBy(() -> teamService.registerTeam(request))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void getPerformanceSummaryShouldAggregateStreamsCorrectly() {
        List<TeamAnalyticsDto> rows = List.of(
                new TeamAnalyticsDto(1L, "Team A", "Jakarta", "AVAILABLE", 5, 4, 4.5, 1),
                new TeamAnalyticsDto(2L, "Team B", "Jakarta", "ON_DUTY", 3, 2, 3.5, 2),
                new TeamAnalyticsDto(3L, "Team C", "Bandung", "AVAILABLE", 0, 0, 0.0, 3)
        );
        when(teamRepository.findTeamAnalytics()).thenReturn(rows);

        TeamPerformanceSummary summary = teamService.getPerformanceSummary();

        assertThat(summary.getTotalTeams()).isEqualTo(3);
        assertThat(summary.getAvailableTeams()).isEqualTo(2);
        assertThat(summary.getOverallAverageRating()).isEqualTo(4.0);
        assertThat(summary.getAvailableTeamsByCity()).containsEntry("Jakarta", 1L).containsEntry("Bandung", 1L);
        assertThat(summary.getTopPerformers()).hasSize(2);
    }
}
