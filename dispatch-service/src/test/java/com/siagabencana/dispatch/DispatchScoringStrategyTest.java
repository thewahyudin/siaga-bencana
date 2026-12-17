package com.siagabencana.dispatch;

import com.siagabencana.dispatch.client.ReportServiceClient;
import com.siagabencana.dispatch.config.DispatchProperties;
import com.siagabencana.dispatch.dto.AssignmentResponse;
import com.siagabencana.dispatch.dto.AutoDispatchRequest;
import com.siagabencana.dispatch.dto.CandidateTeamDto;
import com.siagabencana.dispatch.model.TeamAvailability;
import com.siagabencana.dispatch.repository.AssignmentRepository;
import com.siagabencana.dispatch.repository.TeamRepository;
import com.siagabencana.dispatch.service.AutoDispatchService;
import com.siagabencana.dispatch.strategy.DispatchScoringStrategy;
import com.siagabencana.dispatch.strategy.NearestDistanceStrategy;
import com.siagabencana.dispatch.strategy.SeverityWeightedStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DispatchScoringStrategyTest {

    @Mock
    private TeamRepository teamRepository;

    @Mock
    private AssignmentRepository assignmentRepository;

    @Mock
    private ReportServiceClient reportServiceClient;

    private AutoDispatchService autoDispatchService;

    @BeforeEach
    void setUp() {
        DispatchProperties props = new DispatchProperties();
        props.setMaxRadiusKm(50.0);
        props.setReportServiceUrl("http://localhost:9101");

        Map<String, DispatchScoringStrategy> strategies = Map.of(
                "nearestDistance", new NearestDistanceStrategy(),
                "severityWeighted", new SeverityWeightedStrategy()
        );
        autoDispatchService = new AutoDispatchService(
                teamRepository, assignmentRepository, reportServiceClient, props, strategies
        );
    }

    @Test
    void lowSeverityShouldPickNearestTeamWithinRadius() {
        List<CandidateTeamDto> candidates = List.of(
                new CandidateTeamDto(1L, "Team A", "Jakarta", 8.5, 4.9, 15),
                new CandidateTeamDto(2L, "Team B", "Jakarta", 3.0, 2.0, 1),
                new CandidateTeamDto(3L, "Team Far", "Bandung", 120.0, 5.0, 30)
        );
        when(teamRepository.findCandidateTeams(-6.2, 106.8, 1L)).thenReturn(candidates);

        Optional<CandidateTeamDto> chosen = autoDispatchService.selectBestTeam(-6.2, 106.8, 1L, "LOW");

        assertThat(chosen).isPresent();
        assertThat(chosen.get().getTeamId()).isEqualTo(2L);
    }

    @Test
    void criticalSeverityShouldFavorExperiencedHighRatedTeamWhenDistanceClose() {
        List<CandidateTeamDto> candidates = List.of(
                new CandidateTeamDto(1L, "Team A", "Jakarta", 4.5, 5.0, 20),
                new CandidateTeamDto(2L, "Team B", "Jakarta", 3.5, 1.0, 0)
        );
        when(teamRepository.findCandidateTeams(-6.2, 106.8, 1L)).thenReturn(candidates);

        Optional<CandidateTeamDto> chosen = autoDispatchService.selectBestTeam(-6.2, 106.8, 1L, "CRITICAL");

        assertThat(chosen).isPresent();
        assertThat(chosen.get().getTeamId()).isEqualTo(1L);
    }

    @Test
    void shouldReturnEmptyWhenAllTeamsExceedMaxRadius() {
        List<CandidateTeamDto> candidates = List.of(
                new CandidateTeamDto(3L, "Team Far", "Bandung", 120.0, 5.0, 30)
        );
        when(teamRepository.findCandidateTeams(-6.2, 106.8, 1L)).thenReturn(candidates);

        Optional<CandidateTeamDto> chosen = autoDispatchService.selectBestTeam(-6.2, 106.8, 1L, "HIGH");

        assertThat(chosen).isEmpty();
    }

    @Test
    void dispatchShouldAssignBestTeamAndSyncReportStatus() {
        AutoDispatchRequest request = new AutoDispatchRequest(10L, 1L, "HIGH", -6.2, 106.8);
        List<CandidateTeamDto> candidates = List.of(
                new CandidateTeamDto(2L, "Team B", "Jakarta", 3.0, 4.5, 10)
        );
        AssignmentResponse expected = new AssignmentResponse(
                100L, 2L, "Team B", 10L, "ASSIGNED", null, null, LocalDateTime.now(), null
        );

        when(teamRepository.findCandidateTeams(-6.2, 106.8, 1L)).thenReturn(candidates);
        when(assignmentRepository.insert(2L, 10L)).thenReturn(100L);
        when(assignmentRepository.findById(100L)).thenReturn(Optional.of(expected));

        Optional<AssignmentResponse> result = autoDispatchService.dispatch(request);

        assertThat(result).isPresent();
        assertThat(result.get().getId()).isEqualTo(100L);
        verify(teamRepository).updateAvailability(2L, TeamAvailability.ON_DUTY);
        verify(reportServiceClient).syncReportStatus(10L, "IN_PROGRESS");
    }
}
