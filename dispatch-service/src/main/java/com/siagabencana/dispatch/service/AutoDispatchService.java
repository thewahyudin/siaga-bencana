package com.siagabencana.dispatch.service;

import com.siagabencana.dispatch.client.ReportServiceClient;
import com.siagabencana.dispatch.config.DispatchProperties;
import com.siagabencana.dispatch.dto.AssignmentResponse;
import com.siagabencana.dispatch.dto.AutoDispatchRequest;
import com.siagabencana.dispatch.dto.CandidateTeamDto;
import com.siagabencana.dispatch.model.TeamAvailability;
import com.siagabencana.dispatch.repository.AssignmentRepository;
import com.siagabencana.dispatch.repository.TeamRepository;
import com.siagabencana.dispatch.strategy.DispatchScoringStrategy;
import com.siagabencana.dispatch.util.LogsUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class AutoDispatchService {

    private static final Logger logger = LoggerFactory.getLogger(AutoDispatchService.class);

    private final TeamRepository teamRepository;
    private final AssignmentRepository assignmentRepository;
    private final ReportServiceClient reportServiceClient;
    private final DispatchProperties properties;
    private final Map<String, DispatchScoringStrategy> scoringStrategies;

    public AutoDispatchService(
            TeamRepository teamRepository,
            AssignmentRepository assignmentRepository,
            ReportServiceClient reportServiceClient,
            DispatchProperties properties,
            Map<String, DispatchScoringStrategy> scoringStrategies
    ) {
        this.teamRepository = teamRepository;
        this.assignmentRepository = assignmentRepository;
        this.reportServiceClient = reportServiceClient;
        this.properties = properties;
        this.scoringStrategies = scoringStrategies;
    }

    @Transactional
    public Optional<AssignmentResponse> dispatch(AutoDispatchRequest request) {
        String logsId = LogsUtil.generateLogsId();
        LocalDateTime startTime = LocalDateTime.now();

        Optional<CandidateTeamDto> selected = selectBestTeam(
                request.getLatitude(),
                request.getLongitude(),
                request.getDisasterTypeId(),
                request.getSeverity()
        );

        if (selected.isEmpty()) {
            logger.warn("{} - No available team within {} km for reportId={}",
                    logsId, properties.getMaxRadiusKm(), request.getReportId());
            return Optional.empty();
        }

        CandidateTeamDto team = selected.get();
        long assignmentId = assignmentRepository.insert(team.getTeamId(), request.getReportId());
        teamRepository.updateAvailability(team.getTeamId(), TeamAvailability.ON_DUTY);
        reportServiceClient.syncReportStatus(request.getReportId(), "IN_PROGRESS");

        logger.info("{} - Dispatched team={} ({} km) to reportId={} assignmentId={}. Time elapsed: {} ms",
                logsId, team.getTeamName(), team.getDistanceKm(), request.getReportId(), assignmentId,
                Duration.between(startTime, LocalDateTime.now()).toMillis());

        return assignmentRepository.findById(assignmentId);
    }

    public Optional<CandidateTeamDto> selectBestTeam(double lat, double lon, long disasterTypeId, String severity) {
        List<CandidateTeamDto> candidates = teamRepository.findCandidateTeams(lat, lon, disasterTypeId);
        DispatchScoringStrategy strategy = resolveStrategy(severity);

        return candidates.stream()
                .filter(c -> c.getDistanceKm() <= properties.getMaxRadiusKm())
                .min(Comparator.comparingDouble(strategy::score));
    }

    private DispatchScoringStrategy resolveStrategy(String severity) {
        String key = ("CRITICAL".equalsIgnoreCase(severity) || "HIGH".equalsIgnoreCase(severity))
                ? "severityWeighted"
                : "nearestDistance";
        return scoringStrategies.getOrDefault(key, scoringStrategies.get("nearestDistance"));
    }
}
