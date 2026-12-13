package com.cavescrapes.fscore.luggage.repository;

import com.cavescrapes.fscore.luggage.entity.LuggagePayment;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LuggagePaymentRepository extends JpaRepository<LuggagePayment, UUID> {

    Optional<LuggagePayment> findByLuggage_Id(UUID luggageId);

    Optional<LuggagePayment> findByPaymentReferenceId(String paymentReferenceId);
}
