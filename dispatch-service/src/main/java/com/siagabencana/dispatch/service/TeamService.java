package com.siagabencana.dispatch.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.siagabencana.dispatch.dto.RegisterTeamRequest;
import com.siagabencana.dispatch.dto.TeamAnalyticsDto;
import com.siagabencana.dispatch.dto.TeamPerformanceSummary;
import com.siagabencana.dispatch.exception.BusinessException;
import com.siagabencana.dispatch.model.Team;
import com.siagabencana.dispatch.model.TeamAvailability;
import com.siagabencana.dispatch.repository.TeamRepository;
import com.siagabencana.dispatch.util.LogsUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class TeamService {

    private static final Logger logger = LoggerFactory.getLogger(TeamService.class);
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final TeamRepository teamRepository;

    public TeamService(TeamRepository teamRepository) {
        this.teamRepository = teamRepository;
    }

    @Transactional
    public long registerTeam(RegisterTeamRequest request) {
        String logsId = LogsUtil.generateLogsId();
        LocalDateTime startTime = LocalDateTime.now();

        logger.info("{} - Service registerTeam started. Inc Req: {}", logsId, toJsonSafe(request));

        teamRepository.findIdByPhone(request.getPhoneNumber()).ifPresent(existingId -> {
            throw new BusinessException("Phone number already registered for team ID: " + existingId);
        });

        Team team = new Team();
        team.setTeamName(request.getTeamName());
        team.setCity(request.getCity());
        team.setAddress(request.getAddress());
        team.setLatitude(request.getLatitude());
        team.setLongitude(request.getLongitude());
        team.setPhoneNumber(request.getPhoneNumber());

        long teamId = teamRepository.insert(team);
        request.getDisasterTypeIds().stream()
                .distinct()
                .forEach(disasterTypeId -> teamRepository.addCompetency(teamId, disasterTypeId));

        logger.info("{} - Service registerTeam finished teamId={}. Time elapsed: {} ms",
                logsId, teamId, Duration.between(startTime, LocalDateTime.now()).toMillis());
        return teamId;
    }

    public List<TeamAnalyticsDto> getTeamAnalytics() {
        return teamRepository.findTeamAnalytics();
    }

    public TeamPerformanceSummary getPerformanceSummary() {
        List<TeamAnalyticsDto> analytics = teamRepository.findTeamAnalytics();

        long availableCount = analytics.stream()
                .filter(t -> TeamAvailability.AVAILABLE.name().equals(t.getAvailability()))
                .count();

        double overallAvgRating = analytics.stream()
                .filter(t -> t.getResolvedAssignments() > 0 && t.getAverageRating() > 0)
                .mapToDouble(TeamAnalyticsDto::getAverageRating)
                .average()
                .orElse(0.0);

        Map<String, Long> availableByCity = analytics.stream()
                .filter(t -> TeamAvailability.AVAILABLE.name().equals(t.getAvailability()))
                .collect(Collectors.groupingBy(TeamAnalyticsDto::getCity, Collectors.counting()));

        List<TeamAnalyticsDto> topPerformers = analytics.stream()
                .filter(t -> t.getResolvedAssignments() > 0)
                .limit(5)
                .toList();

        return new TeamPerformanceSummary(
                analytics.size(),
                availableCount,
                Math.round(overallAvgRating * 100.0) / 100.0,
                availableByCity,
                topPerformers
        );
    }

    private String toJsonSafe(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception ex) {
            return String.valueOf(obj);
        }
    }
}
