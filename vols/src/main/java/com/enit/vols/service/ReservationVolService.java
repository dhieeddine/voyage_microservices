package com.enit.vols.service;

import com.enit.vols.domain.ReservationVol;
import com.enit.vols.domain.StatutReservation;
import com.enit.vols.domain.Vol;
import com.enit.vols.dto.ReservationVolRequest;
import com.enit.vols.dto.ReservationVolResponse;
import com.enit.vols.exception.ResourceNotFoundException;
import com.enit.vols.exception.VolCompletException;
import com.enit.vols.repository.ReservationVolRepository;
import com.enit.vols.repository.VolRepository;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReservationVolService {

    private final VolRepository volRepository;
    private final ReservationVolRepository reservationVolRepository;

    public ReservationVolService(VolRepository volRepository,
                                 ReservationVolRepository reservationVolRepository) {
        this.volRepository = volRepository;
        this.reservationVolRepository = reservationVolRepository;
    }

    @Transactional
    public ReservationVolResponse reserver(Long volId, ReservationVolRequest request) {
        Vol vol = volRepository.findByIdForUpdate(volId)
                .orElseThrow(() -> new ResourceNotFoundException("Vol", volId));
        if (vol.getPlacesDisponibles() < request.nbPlaces()) {
            throw new VolCompletException(volId);
        }

        vol.setPlacesDisponibles(vol.getPlacesDisponibles() - request.nbPlaces());
        ReservationVol reservation = new ReservationVol(
                vol,
                request.userId(),
                request.nbPlaces(),
                StatutReservation.CONFIRMEE,
                LocalDateTime.now());
        return toResponse(reservationVolRepository.save(reservation));
    }

    @Transactional
    public ReservationVolResponse annuler(Long reservationId) {
        ReservationVol reservation = reservationVolRepository.findByIdForUpdate(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Réservation", reservationId));
        if (reservation.getStatut() == StatutReservation.CONFIRMEE) {
            Vol vol = volRepository.findByIdForUpdate(reservation.getVol().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Vol", reservation.getVol().getId()));
            vol.setPlacesDisponibles(vol.getPlacesDisponibles() + reservation.getNbPlaces());
            reservation.setStatut(StatutReservation.ANNULEE);
        }
        return toResponse(reservation);
    }

    @Transactional(readOnly = true)
    public ReservationVolResponse obtenirParId(Long id) {
        ReservationVol reservation = reservationVolRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Réservation", id));
        return toResponse(reservation);
    }

    private static ReservationVolResponse toResponse(ReservationVol reservation) {
        return new ReservationVolResponse(
                reservation.getId(),
                reservation.getVol().getId(),
                reservation.getUserId(),
                reservation.getNbPlaces(),
                reservation.getStatut(),
                reservation.getDateReservation());
    }
}
