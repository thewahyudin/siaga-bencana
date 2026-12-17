package com.siagabencana.dispatch.service;

import com.siagabencana.dispatch.client.ReportServiceClient;
import com.siagabencana.dispatch.dto.AssignmentResponse;
import com.siagabencana.dispatch.dto.RateAssignmentRequest;
import com.siagabencana.dispatch.exception.BusinessException;
import com.siagabencana.dispatch.exception.ResourceNotFoundException;
import com.siagabencana.dispatch.model.AssignmentStatus;
import com.siagabencana.dispatch.model.TeamAvailability;
import com.siagabencana.dispatch.repository.AssignmentRepository;
import com.siagabencana.dispatch.repository.TeamRepository;
import com.siagabencana.dispatch.util.LogsUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AssignmentService {

    private static final Logger logger = LoggerFactory.getLogger(AssignmentService.class);

    private final AssignmentRepository assignmentRepository;
    private final TeamRepository teamRepository;
    private final ReportServiceClient reportServiceClient;

    public AssignmentService(
            AssignmentRepository assignmentRepository,
            TeamRepository teamRepository,
            ReportServiceClient reportServiceClient
    ) {
        this.assignmentRepository = assignmentRepository;
        this.teamRepository = teamRepository;
        this.reportServiceClient = reportServiceClient;
    }

    public List<AssignmentResponse> listAssignments(String status) {
        return assignmentRepository.findAll(status);
    }

    public AssignmentResponse getAssignment(long assignmentId) {
        return assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found: " + assignmentId));
    }

    @Transactional
    public AssignmentResponse updateStatus(long assignmentId, AssignmentStatus newStatus) {
        String logsId = LogsUtil.generateLogsId();
        AssignmentResponse current = getAssignment(assignmentId);
        int updated = assignmentRepository.updateStatus(assignmentId, newStatus);
        if (updated == 0) {
            throw new ResourceNotFoundException("Assignment not found: " + assignmentId);
        }

        if (newStatus == AssignmentStatus.RESOLVED) {
            teamRepository.updateAvailability(current.getTeamId(), TeamAvailability.AVAILABLE);
            reportServiceClient.syncReportStatus(current.getReportId(), "RESOLVED");
        } else if (newStatus == AssignmentStatus.EN_ROUTE || newStatus == AssignmentStatus.IN_PROGRESS) {
            reportServiceClient.syncReportStatus(current.getReportId(), "IN_PROGRESS");
        }

        logger.info("{} - Updated assignmentId={} status={}", logsId, assignmentId, newStatus);
        return getAssignment(assignmentId);
    }

    @Transactional
    public AssignmentResponse rateAssignment(long assignmentId, RateAssignmentRequest request) {
        int updated = assignmentRepository.updateRating(assignmentId, request.getRating(), request.getComment());
        if (updated == 0) {
            throw new BusinessException("Assignment must exist and be RESOLVED before rating");
        }
        return getAssignment(assignmentId);
    }
}
