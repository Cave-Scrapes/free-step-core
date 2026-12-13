package com.cavescrapes.fscore.booking.api.dto;

import java.time.Instant;
import java.util.UUID;

import com.cavescrapes.fscore.luggage.entity.LuggageAssignment.AssignmentStatus;
import com.cavescrapes.fscore.luggage.entity.LuggageAssignment.LegType;

public record PickupAssignmentResponse(
        UUID assignmentId,
        UUID luggageId,
        UUID guardianId,
        LegType legType,
        AssignmentStatus status,
        Instant assignedAt,
        Instant acceptedAt
) {
}
