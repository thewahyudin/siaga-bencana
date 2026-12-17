package com.siagabencana.dispatch.controller;

import com.siagabencana.dispatch.dto.ApiResponse;
import com.siagabencana.dispatch.dto.RegisterTeamRequest;
import com.siagabencana.dispatch.dto.TeamAnalyticsDto;
import com.siagabencana.dispatch.dto.TeamPerformanceSummary;
import com.siagabencana.dispatch.service.TeamService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/teams")
public class TeamController {

    private static final Logger logger = LoggerFactory.getLogger(TeamController.class);
    private final TeamService teamService;

    @GetMapping("/health_service")
    public Map<String, String> checkHealthService() {
        Map<String, String> response = new HashMap<>();
        response.put("Status", "OK");
        logger.info("/api/teams/health_service OK");
        return response;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Map<String, Long>>> registerTeam(@Valid @RequestBody RegisterTeamRequest request) {
        long teamId = teamService.registerTeam(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("01", "Rescue team registered successfully", Map.of("teamId", teamId)));
    }

    @GetMapping("/analytics")
    public ApiResponse<List<TeamAnalyticsDto>> getTeamAnalytics() {
        return ApiResponse.ok("00", "Team analytics retrieved successfully", teamService.getTeamAnalytics());
    }

    @GetMapping("/summary")
    public ApiResponse<TeamPerformanceSummary> getPerformanceSummary() {
        return ApiResponse.ok("00", "Team performance summary retrieved successfully", teamService.getPerformanceSummary());
    }
}
