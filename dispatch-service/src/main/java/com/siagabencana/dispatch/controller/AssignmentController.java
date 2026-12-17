package com.siagabencana.dispatch.controller;

import com.siagabencana.dispatch.dto.ApiResponse;
import com.siagabencana.dispatch.dto.AssignmentResponse;
import com.siagabencana.dispatch.dto.AutoDispatchRequest;
import com.siagabencana.dispatch.dto.RateAssignmentRequest;
import com.siagabencana.dispatch.dto.UpdateAssignmentStatusRequest;
import com.siagabencana.dispatch.service.AssignmentService;
import com.siagabencana.dispatch.service.AutoDispatchService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/assignments")
public class AssignmentController {

    private final AssignmentService assignmentService;
    private final AutoDispatchService autoDispatchService;

    @PostMapping("/auto-dispatch")
    public ResponseEntity<ApiResponse<AssignmentResponse>> autoDispatch(
            @Valid @RequestBody AutoDispatchRequest request
    ) {
        return autoDispatchService.dispatch(request)
                .map(assignment -> ResponseEntity.status(HttpStatus.CREATED)
                        .body(ApiResponse.ok("01", "Rescue team dispatched successfully", assignment)))
                .orElseGet(() -> ResponseEntity.ok(ApiResponse.ok("02", "No available rescue team found within radius", null)));
    }

    @GetMapping
    public ApiResponse<List<AssignmentResponse>> listAssignments(@RequestParam(required = false) String status) {
        return ApiResponse.ok("00", "Assignments retrieved successfully", assignmentService.listAssignments(status));
    }

    @GetMapping("/{id}")
    public ApiResponse<AssignmentResponse> getAssignment(@PathVariable long id) {
        return ApiResponse.ok("00", "Assignment retrieved successfully", assignmentService.getAssignment(id));
    }

    @PostMapping("/{id}/status")
    public ApiResponse<AssignmentResponse> updateStatus(
            @PathVariable long id,
            @Valid @RequestBody UpdateAssignmentStatusRequest request
    ) {
        return ApiResponse.ok("00", "Assignment status updated successfully", assignmentService.updateStatus(id, request.getStatus()));
    }

    @PostMapping("/{id}/rating")
    public ApiResponse<AssignmentResponse> rateAssignment(
            @PathVariable long id,
            @Valid @RequestBody RateAssignmentRequest request
    ) {
        return ApiResponse.ok("00", "Assignment rated successfully", assignmentService.rateAssignment(id, request));
    }
}
