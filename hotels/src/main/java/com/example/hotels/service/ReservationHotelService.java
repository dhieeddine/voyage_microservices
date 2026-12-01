package com.example.hotels.service;

import com.example.hotels.domain.Chambre;
import com.example.hotels.domain.ReservationHotel;
import com.example.hotels.domain.StatutReservationHotel;
import com.example.hotels.dto.ReservationHotelRequest;
import com.example.hotels.dto.ReservationHotelResponse;
import com.example.hotels.exception.BadRequestException;
import com.example.hotels.exception.ChambreIndisponibleException;
import com.example.hotels.exception.ResourceNotFoundException;
import com.example.hotels.repository.ChambreRepository;
import com.example.hotels.repository.ReservationHotelRepository;
import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReservationHotelService {

    private final ChambreRepository chambreRepository;
    private final ReservationHotelRepository reservationRepository;

    public ReservationHotelService(ChambreRepository chambreRepository,
                                   ReservationHotelRepository reservationRepository) {
        this.chambreRepository = chambreRepository;
        this.reservationRepository = reservationRepository;
    }

    @Transactional
    public ReservationHotelResponse reserver(Long hotelId, ReservationHotelRequest request) {
        validerDates(request.dateArrivee(), request.dateDepart());
        Chambre chambre = chambreRepository.findByIdForUpdate(request.chambreId())
                .orElseThrow(() -> new ResourceNotFoundException("Chambre", request.chambreId()));
        if (!chambre.getHotel().getId().equals(hotelId)) {
            throw new ResourceNotFoundException("Chambre de l'hôtel", request.chambreId());
        }
        if (!chambre.isDisponible()
                || reservationRepository.existsOverlappingReservation(
                        chambre.getId(), request.dateArrivee(), request.dateDepart(),
                        StatutReservationHotel.CONFIRMEE)) {
            throw new ChambreIndisponibleException(chambre.getId());
        }

        ReservationHotel reservation = reservationRepository.save(new ReservationHotel(
                chambre,
                request.userId(),
                request.dateArrivee(),
                request.dateDepart(),
                StatutReservationHotel.CONFIRMEE));
        return toResponse(reservation);
    }

    @Transactional(readOnly = true)
    public ReservationHotelResponse obtenir(Long id) {
        ReservationHotel reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Réservation hôtel", id));
        return toResponse(reservation);
    }

    @Transactional
    public void annuler(Long id) {
        ReservationHotel reservation = reservationRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Réservation hôtel", id));
        if (reservation.getStatut() == StatutReservationHotel.CONFIRMEE) {
            reservation.setStatut(StatutReservationHotel.ANNULEE);
        }
    }

    private static void validerDates(LocalDate dateArrivee, LocalDate dateDepart) {
        if (dateArrivee == null || dateDepart == null || !dateDepart.isAfter(dateArrivee)) {
            throw new BadRequestException(
                    "dateDepart doit être postérieure à dateArrivee");
        }
    }

    private static ReservationHotelResponse toResponse(ReservationHotel reservation) {
        return new ReservationHotelResponse(
                reservation.getId(),
                reservation.getChambre().getId(),
                reservation.getChambre().getHotel().getId(),
                reservation.getUserId(),
                reservation.getDateArrivee(),
                reservation.getDateDepart(),
                reservation.getStatut());
    }
}
