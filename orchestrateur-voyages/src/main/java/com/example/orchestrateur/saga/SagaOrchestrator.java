package com.example.orchestrateur.saga;

import com.example.orchestrateur.client.HotelReservationRequest;
import com.example.orchestrateur.client.HotelReservationResponse;
import com.example.orchestrateur.client.HotelsGateway;
import com.example.orchestrateur.client.PaiementGateway;
import com.example.orchestrateur.client.PaiementRequest;
import com.example.orchestrateur.client.VolReservationRequest;
import com.example.orchestrateur.client.VolReservationResponse;
import com.example.orchestrateur.client.VolsGateway;
import com.example.orchestrateur.domain.Reservation;
import com.example.orchestrateur.domain.StatutReservation;
import com.example.orchestrateur.domain.Voyage;
import com.example.orchestrateur.dto.ReservationResponse;
import com.example.orchestrateur.dto.ReservationRequest;
import com.example.orchestrateur.dto.PaiementDTO;
import com.example.orchestrateur.exception.DownstreamConflictException;
import com.example.orchestrateur.exception.PaymentRefusedException;
import com.example.orchestrateur.exception.ServiceUnavailableException;
import com.example.orchestrateur.service.ReservationStateService;
import com.example.orchestrateur.service.VoyageService;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class SagaOrchestrator {

    private static final Logger LOGGER = LoggerFactory.getLogger(SagaOrchestrator.class);

    private final VolsGateway volsGateway;
    private final HotelsGateway hotelsGateway;
    private final PaiementGateway paiementGateway;
    private final ReservationStateService reservationStateService;
    private final VoyageService voyageService;

    public SagaOrchestrator(VolsGateway volsGateway,
                            HotelsGateway hotelsGateway,
                            PaiementGateway paiementGateway,
                            ReservationStateService reservationStateService,
                            VoyageService voyageService) {
        this.volsGateway = volsGateway;
        this.hotelsGateway = hotelsGateway;
        this.paiementGateway = paiementGateway;
        this.reservationStateService = reservationStateService;
        this.voyageService = voyageService;
    }

    public ReservationResponse reserver(
            Long voyageId, ReservationRequest request, String userId, String correlationId) {
        Voyage voyage = voyageService.obtenirEntite(voyageId);
        UUID reservationId = UUID.randomUUID();
        var montant = voyage.getPrixParPersonne()
                .multiply(java.math.BigDecimal.valueOf(request.nbPlaces()))
                .setScale(2, RoundingMode.HALF_UP);
        Reservation reservation = reservationStateService.creerEnCours(new Reservation(
                reservationId, voyageId, userId, request.nbPlaces(), montant,
                voyage.getDevise(), request.methodePaiement()));

        List<Runnable> compensations = new ArrayList<>();
        AtomicReference<Long> volReservationId = new AtomicReference<>();
        AtomicReference<Long> hotelReservationId = new AtomicReference<>();
        try {
            SagaStep volStep = new SagaStep("Réservation du vol");
            LOGGER.info("Saga {} - {}", reservationId, volStep.name());
            VolReservationResponse volReservation = volsGateway.reserver(
                    voyage.getVolId(),
                    new VolReservationRequest(userId, request.nbPlaces()),
                    correlationId);
            if (volReservation == null || volReservation.id() == null) {
                throw new ServiceUnavailableException("Le service Vols a renvoyé une réservation invalide");
            }
            volReservationId.set(volReservation.id());
            ajouterCompensation(compensations, "annulation du vol",
                    () -> volsGateway.annuler(volReservationId.get(), correlationId));
            reservationStateService.associerVol(reservationId, volReservation.id());

            SagaStep hotelStep = new SagaStep("Réservation de l'hôtel");
            LOGGER.info("Saga {} - {}", reservationId, hotelStep.name());
            HotelReservationResponse hotelReservation = hotelsGateway.reserver(
                    voyage.getHotelId(),
                    new HotelReservationRequest(
                            voyage.getChambreId(), userId, voyage.getDateArrivee(), voyage.getDateDepart()),
                    correlationId);
            if (hotelReservation == null || hotelReservation.id() == null) {
                throw new ServiceUnavailableException("Le service Hôtels a renvoyé une réservation invalide");
            }
            hotelReservationId.set(hotelReservation.id());
            ajouterCompensation(compensations, "annulation de l'hôtel",
                    () -> hotelsGateway.annuler(hotelReservationId.get(), correlationId));
            reservationStateService.associerHotel(reservationId, hotelReservation.id());

            SagaStep paymentStep = new SagaStep("Paiement");
            LOGGER.info("Saga {} - {}", reservationId, paymentStep.name());
            PaiementDTO paiement = paiementGateway.payer(
                    new PaiementRequest(
                            reservationId.toString(), montant, voyage.getDevise(), request.methodePaiement()),
                    reservationId.toString(),
                    correlationId);
            if (paiement == null || !"SUCCESS".equals(paiement.statut())) {
                throw new PaymentRefusedException("Le paiement n'a pas été confirmé");
            }
            reservation = reservationStateService.confirmer(reservationId, paiement.id());
            return VoyageService.toResponse(reservation);
        } catch (RuntimeException failure) {
            RuntimeException compensationFailure = executerCompensations(reservationId, compensations, failure);
            if (compensationFailure != null) {
                throw compensationFailure;
            }
            try {
                reservation = reservationStateService.annuler(reservationId);
            } catch (RuntimeException stateFailure) {
                failure.addSuppressed(stateFailure);
                LOGGER.error("Impossible de sauvegarder l'état annulé de la Saga {}", reservationId, stateFailure);
            }
            throw failure;
        }
    }

    public ReservationResponse annuler(UUID id, String correlationId) {
        Reservation reservation = reservationStateService.obtenir(id);
        if (reservation.getStatut() == StatutReservation.ANNULEE) {
            return VoyageService.toResponse(reservation);
        }

        List<Runnable> compensations = new ArrayList<>();
        if (reservation.getReservationVolId() != null) {
            ajouterCompensation(compensations, "annulation du vol",
                    () -> volsGateway.annuler(reservation.getReservationVolId(), correlationId));
        }
        if (reservation.getReservationHotelId() != null) {
            ajouterCompensation(compensations, "annulation de l'hôtel",
                    () -> hotelsGateway.annuler(reservation.getReservationHotelId(), correlationId));
        }
        if (reservation.getPaiementId() != null) {
            ajouterCompensation(compensations, "remboursement du paiement",
                    () -> paiementGateway.rembourser(reservation.getPaiementId(), correlationId));
        }

        RuntimeException failure = executerCompensations(id, compensations, null);
        if (failure != null) {
            throw failure;
        }
        return VoyageService.toResponse(reservationStateService.annuler(id));
    }

    public PaiementDTO payerReservation(
            UUID id, String userId, String methodePaiement, String correlationId) {
        Reservation reservation = reservationStateService.obtenirPourUtilisateur(id, userId);
        if (reservation.getStatut() != StatutReservation.CONFIRMEE || reservation.getPaiementId() == null) {
            throw new DownstreamConflictException("La réservation n'est pas dans un état payable", null);
        }
        if (!reservation.getMethodePaiement().equals(methodePaiement)) {
            throw new DownstreamConflictException(
                    "La réservation a déjà été payée avec une autre méthode de paiement", null);
        }
        return paiementGateway.payer(
                new PaiementRequest(
                        reservation.getId().toString(),
                        reservation.getMontant(),
                        reservation.getDevise(),
                        reservation.getMethodePaiement()),
                reservation.getId().toString(),
                correlationId);
    }

    private RuntimeException executerCompensations(
            UUID reservationId, List<Runnable> compensations, RuntimeException originalFailure) {
        Collections.reverse(compensations);
        RuntimeException compensationFailure = null;
        for (Runnable compensation : compensations) {
            try {
                compensation.run();
            } catch (RuntimeException exception) {
                LOGGER.error("Échec d'une compensation pour la Saga {}", reservationId, exception);
                if (compensationFailure == null) {
                    compensationFailure = new ServiceUnavailableException(
                            "Une compensation de la réservation " + reservationId + " a échoué", exception);
                } else {
                    compensationFailure.addSuppressed(exception);
                }
            }
        }
        if (originalFailure != null && compensationFailure != null) {
            originalFailure.addSuppressed(compensationFailure);
            return new ServiceUnavailableException(
                    "La réservation a échoué et au moins une compensation est en échec", originalFailure);
        }
        return compensationFailure;
    }

    private static void ajouterCompensation(
            List<Runnable> compensations, String description, Runnable compensation) {
        compensations.add((CompensationAction) () -> {
            LOGGER.info("Exécution de la compensation: {}", description);
            compensation.run();
        });
    }
}
