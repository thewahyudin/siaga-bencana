package com.siagabencana.dispatch.dto;

import com.siagabencana.dispatch.model.AssignmentStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UpdateAssignmentStatusRequest {
    @NotNull
    private AssignmentStatus status;
}
