package com.cavescrapes.fscore.luggage.repository;

import com.cavescrapes.fscore.luggage.entity.Luggage;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LuggageRepository extends JpaRepository<Luggage, UUID> {

    Optional<Luggage> findByReferenceCode(String referenceCode);

    Page<Luggage> findByCustomerId(UUID customerId, Pageable pageable);
}
