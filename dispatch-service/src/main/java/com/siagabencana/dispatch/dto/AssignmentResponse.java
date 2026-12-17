package com.siagabencana.dispatch.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AssignmentResponse {
    private Long id;
    private Long teamId;
    private String teamName;
    private Long reportId;
    private String status;
    private Integer rating;
    private String ratingComment;
    private LocalDateTime assignedAt;
    private LocalDateTime completedAt;
}
