package com.siagabencana.dispatch.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Assignment {
    private Long id;
    private Long teamId;
    private Long reportId;
    private AssignmentStatus status;
    private Integer rating;
    private String ratingComment;
    private LocalDateTime assignedAt;
    private LocalDateTime completedAt;
}
