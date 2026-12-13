package com.cavescrapes.fscore.booking.application;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cavescrapes.fscore.booking.api.dto.CreateBookingRequest;
import com.cavescrapes.fscore.booking.api.dto.CreateBookingResponse;
import com.cavescrapes.fscore.luggage.entity.Luggage;
import com.cavescrapes.fscore.luggage.entity.LuggagePiece;
import com.cavescrapes.fscore.luggage.repository.LuggagePieceRepository;
import com.cavescrapes.fscore.luggage.repository.LuggageRepository;

@Service
public class BookingService {

    private final LuggageRepository luggageRepository;
    private final LuggagePieceRepository luggagePieceRepository;

    public BookingService(
            LuggageRepository luggageRepository,
            LuggagePieceRepository luggagePieceRepository
    ) {
        this.luggageRepository = Objects.requireNonNull(luggageRepository, "luggageRepository must not be null");
        this.luggagePieceRepository = Objects.requireNonNull(
                luggagePieceRepository, "luggagePieceRepository must not be null");
    }

    @Transactional
    public CreateBookingResponse createBooking(UUID customerId, CreateBookingRequest request) {
        Objects.requireNonNull(customerId, "customerId must not be null");
        Objects.requireNonNull(request, "request must not be null");
        request.validate();

        BigDecimal estimatedTotalKg = request.pieces().stream()
                .map(CreateBookingRequest.PieceRequest::estimatedWeightKg)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        // TODO: Ask Navigation to assess the requested schedule and calculate the estimated pickup time.
        Luggage luggage = luggageRepository.save(new Luggage(
                createReferenceCode(),
                customerId,
                request.pickupLocationRef().trim(),
                request.dropoffLocationRef().trim(),
                request.scheduledPickupTime(),
                null,
                request.scheduledDeliveryTime(),
                null,
                request.pieces().size(),
                estimatedTotalKg,
                null
        ));

        List<LuggagePiece> pieces = new ArrayList<>(request.pieces().size());
        for (int index = 0; index < request.pieces().size(); index++) {
            CreateBookingRequest.PieceRequest requestPiece = request.pieces().get(index);
            pieces.add(new LuggagePiece(
                    luggage,
                    index + 1,
                    requestPiece.pieceType(),
                    requestPiece.serviceType(),
                    null,
                    requestPiece.description(),
                    requestPiece.imageUrls(),
                    requestPiece.estimatedWeightKg(),
                    null
            ));
        }
        luggagePieceRepository.saveAll(pieces);

        // TODO: Notify eligible guardians after the booking is committed.
        return new CreateBookingResponse(
                luggage.getId(),
                luggage.getReferenceCode(),
                luggage.getScheduledPickupTime(),
                luggage.getEstimatedPickupTime(),
                luggage.getScheduledDeliveryTime(),
                luggage.getPieceCount(),
                luggage.getEstimatedTotalKg(),
                luggage.getCreatedAt()
        );
    }

    private String createReferenceCode() {
        return "FS-" + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 16)
                .toUpperCase(Locale.ROOT);
    }
}
