package com.cavescrapes.fscore.luggage.repository;

import com.cavescrapes.fscore.luggage.entity.LuggageAssignment;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LuggageAssignmentRepository extends JpaRepository<LuggageAssignment, UUID> {

    List<LuggageAssignment> findAllByLuggage_IdOrderByAssignedAtAsc(UUID luggageId);

    List<LuggageAssignment> findAllByGuardianIdOrderByAssignedAtDesc(UUID guardianId);
}
