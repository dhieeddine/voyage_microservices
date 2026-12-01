package com.example.hotels.service;

import com.example.hotels.domain.Chambre;
import com.example.hotels.domain.Hotel;
import com.example.hotels.domain.StatutReservationHotel;
import com.example.hotels.dto.ChambreRequest;
import com.example.hotels.dto.ChambreResponse;
import com.example.hotels.dto.HotelRequest;
import com.example.hotels.dto.HotelResponse;
import com.example.hotels.exception.BadRequestException;
import com.example.hotels.exception.ResourceNotFoundException;
import com.example.hotels.repository.ChambreRepository;
import com.example.hotels.repository.HotelRepository;
import com.example.hotels.repository.ReservationHotelRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class HotelService {

    private final HotelRepository hotelRepository;
    private final ChambreRepository chambreRepository;
    private final ReservationHotelRepository reservationRepository;

    public HotelService(HotelRepository hotelRepository,
                        ChambreRepository chambreRepository,
                        ReservationHotelRepository reservationRepository) {
        this.hotelRepository = hotelRepository;
        this.chambreRepository = chambreRepository;
        this.reservationRepository = reservationRepository;
    }

    @Transactional(readOnly = true)
    public List<HotelResponse> rechercher(String ville, LocalDate dateArrivee, LocalDate dateDepart) {
        validerPeriodeOptionnelle(dateArrivee, dateDepart);
        List<Hotel> hotels = ville == null || ville.isBlank()
                ? hotelRepository.findAll()
                : hotelRepository.findByVilleIgnoreCase(ville);
        if (dateArrivee == null) {
            return hotels.stream().map(HotelService::toResponse).toList();
        }
        return hotels.stream()
                .filter(hotel -> possedeChambreDisponible(hotel, dateArrivee, dateDepart))
                .map(HotelService::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public HotelResponse obtenir(Long id) {
        return toResponse(trouverHotel(id));
    }

    @Transactional
    public HotelResponse creer(HotelRequest request) {
        Hotel hotel = hotelRepository.save(new Hotel(
                request.nom(), request.ville(), request.adresse(), request.etoiles()));
        return toResponse(hotel);
    }

    @Transactional
    public ChambreResponse ajouterChambre(Long hotelId, ChambreRequest request) {
        Hotel hotel = trouverHotel(hotelId);
        Chambre chambre = chambreRepository.save(new Chambre(
                hotel, request.numero(), request.type(), request.prixParNuit(), true));
        return toResponse(chambre);
    }

    @Transactional(readOnly = true)
    public List<ChambreResponse> chambresDisponibles(
            Long hotelId, LocalDate dateArrivee, LocalDate dateDepart) {
        Hotel hotel = trouverHotel(hotelId);
        validerPeriodeOptionnelle(dateArrivee, dateDepart);
        return chambreRepository.findByHotel_IdAndDisponibleTrue(hotel.getId()).stream()
                .filter(chambre -> dateArrivee == null
                        || !reservationRepository.existsOverlappingReservation(
                                chambre.getId(), dateArrivee, dateDepart,
                                StatutReservationHotel.CONFIRMEE))
                .map(HotelService::toResponse)
                .toList();
    }

    private boolean possedeChambreDisponible(Hotel hotel, LocalDate dateArrivee, LocalDate dateDepart) {
        return chambreRepository.findByHotel_IdAndDisponibleTrue(hotel.getId()).stream()
                .anyMatch(chambre -> !reservationRepository.existsOverlappingReservation(
                        chambre.getId(), dateArrivee, dateDepart, StatutReservationHotel.CONFIRMEE));
    }

    private static void validerPeriodeOptionnelle(LocalDate dateArrivee, LocalDate dateDepart) {
        if ((dateArrivee == null) != (dateDepart == null)) {
            throw new BadRequestException("dateArrivee et dateDepart doivent être fournies ensemble");
        }
        if (dateArrivee != null && !dateDepart.isAfter(dateArrivee)) {
            throw new BadRequestException("dateDepart doit être postérieure à dateArrivee");
        }
    }

    private Hotel trouverHotel(Long id) {
        return hotelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hôtel", id));
    }

    private static HotelResponse toResponse(Hotel hotel) {
        return new HotelResponse(
                hotel.getId(), hotel.getNom(), hotel.getVille(), hotel.getAdresse(), hotel.getEtoiles());
    }

    private static ChambreResponse toResponse(Chambre chambre) {
        return new ChambreResponse(
                chambre.getId(),
                chambre.getHotel().getId(),
                chambre.getNumero(),
                chambre.getType(),
                chambre.getPrixParNuit(),
                chambre.isDisponible());
    }
}
