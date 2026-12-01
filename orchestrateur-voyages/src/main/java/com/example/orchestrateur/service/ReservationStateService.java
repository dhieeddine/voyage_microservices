package com.example.orchestrateur.service;

import com.example.orchestrateur.domain.Reservation;
import com.example.orchestrateur.domain.StatutReservation;
import com.example.orchestrateur.exception.ReservationForbiddenException;
import com.example.orchestrateur.exception.ResourceNotFoundException;
import com.example.orchestrateur.repository.ReservationRepository;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReservationStateService {

    private final ReservationRepository repository;

    public ReservationStateService(ReservationRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Reservation creerEnCours(Reservation reservation) {
        return repository.saveAndFlush(reservation);
    }

    @Transactional
    public Reservation associerVol(UUID id, Long reservationVolId) {
        Reservation reservation = trouverPourModification(id);
        reservation.setReservationVolId(reservationVolId);
        return repository.save(reservation);
    }

    @Transactional
    public Reservation associerHotel(UUID id, Long reservationHotelId) {
        Reservation reservation = trouverPourModification(id);
        reservation.setReservationHotelId(reservationHotelId);
        return repository.save(reservation);
    }

    @Transactional
    public Reservation confirmer(UUID id, Long paiementId) {
        Reservation reservation = trouverPourModification(id);
        reservation.setPaiementId(paiementId);
        reservation.setStatut(StatutReservation.CONFIRMEE);
        return repository.save(reservation);
    }

    @Transactional
    public Reservation annuler(UUID id) {
        Reservation reservation = trouverPourModification(id);
        reservation.setStatut(StatutReservation.ANNULEE);
        return repository.save(reservation);
    }

    @Transactional(readOnly = true)
    public Reservation obtenir(UUID id) {
        return trouver(id);
    }

    @Transactional(readOnly = true)
    public Reservation obtenirPourUtilisateur(UUID id, String userId) {
        Reservation reservation = trouver(id);
        if (!reservation.getUserId().equals(userId)) {
            throw new ReservationForbiddenException();
        }
        return reservation;
    }

    private Reservation trouver(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Réservation", id));
    }

    private Reservation trouverPourModification(UUID id) {
        return repository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Réservation", id));
    }
}
