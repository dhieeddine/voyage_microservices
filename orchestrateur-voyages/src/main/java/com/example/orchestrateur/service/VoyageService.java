package com.example.orchestrateur.service;

import com.example.orchestrateur.client.HotelsGateway;
import com.example.orchestrateur.client.PaiementGateway;
import com.example.orchestrateur.client.VolsGateway;
import com.example.orchestrateur.domain.Reservation;
import com.example.orchestrateur.domain.Voyage;
import com.example.orchestrateur.dto.HotelDTO;
import com.example.orchestrateur.dto.PaiementDTO;
import com.example.orchestrateur.dto.ReservationResponse;
import com.example.orchestrateur.dto.VolDTO;
import com.example.orchestrateur.dto.VoyageDTO;
import com.example.orchestrateur.dto.VoyageDetailDTO;
import com.example.orchestrateur.dto.VoyageRequest;
import com.example.orchestrateur.exception.BadRequestException;
import com.example.orchestrateur.exception.ResourceNotFoundException;
import com.example.orchestrateur.repository.ReservationRepository;
import com.example.orchestrateur.repository.VoyageRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VoyageService {

    private final VoyageRepository voyageRepository;
    private final ReservationRepository reservationRepository;
    private final VolsGateway volsGateway;
    private final HotelsGateway hotelsGateway;
    private final PaiementGateway paiementGateway;

    public VoyageService(VoyageRepository voyageRepository,
                         ReservationRepository reservationRepository,
                         VolsGateway volsGateway,
                         HotelsGateway hotelsGateway,
                         PaiementGateway paiementGateway) {
        this.voyageRepository = voyageRepository;
        this.reservationRepository = reservationRepository;
        this.volsGateway = volsGateway;
        this.hotelsGateway = hotelsGateway;
        this.paiementGateway = paiementGateway;
    }

    @Transactional(readOnly = true)
    public Page<VoyageDTO> rechercher(String destination, Pageable pageable) {
        Page<Voyage> voyages = destination == null || destination.isBlank()
                ? voyageRepository.findAll(pageable)
                : voyageRepository.findByDestinationContainingIgnoreCase(destination, pageable);
        return voyages.map(VoyageService::toDto);
    }

    public VoyageDetailDTO obtenirDetail(Long id, String correlationId) {
        Voyage voyage = trouverVoyage(id);
        VolDTO vol = volsGateway.obtenir(voyage.getVolId(), correlationId);
        HotelDTO hotel = hotelsGateway.obtenir(voyage.getHotelId(), correlationId);
        List<Reservation> reservations = reservationRepository.findByVoyageIdOrderByDateCreationDesc(id);
        PaiementDTO paiement = reservations.stream()
                .filter(reservation -> reservation.getPaiementId() != null)
                .findFirst()
                .map(reservation -> paiementGateway.obtenir(reservation.getPaiementId(), correlationId))
                .orElse(null);
        return new VoyageDetailDTO(
                toDto(voyage),
                vol,
                hotel,
                reservations.stream().map(VoyageService::toResponse).toList(),
                paiement);
    }

    public VoyageDTO creer(VoyageRequest request, String correlationId) {
        validerDates(request.dateArrivee(), request.dateDepart());
        volsGateway.obtenir(request.volId(), correlationId);
        hotelsGateway.obtenir(request.hotelId(), correlationId);
        Voyage voyage = new Voyage(
                request.titre(), request.destination(), request.volId(), request.hotelId(),
                request.chambreId(), request.dateArrivee(), request.dateDepart(),
                request.prixParPersonne(), request.devise());
        return toDto(voyageRepository.save(voyage));
    }

    public VoyageDTO modifier(Long id, VoyageRequest request, String correlationId) {
        validerDates(request.dateArrivee(), request.dateDepart());
        volsGateway.obtenir(request.volId(), correlationId);
        hotelsGateway.obtenir(request.hotelId(), correlationId);
        Voyage voyage = trouverVoyage(id);
        voyage.mettreAJour(
                request.titre(), request.destination(), request.volId(), request.hotelId(),
                request.chambreId(), request.dateArrivee(), request.dateDepart(),
                request.prixParPersonne(), request.devise());
        return toDto(voyageRepository.save(voyage));
    }

    @Transactional
    public void supprimer(Long id) {
        Voyage voyage = trouverVoyage(id);
        voyageRepository.delete(voyage);
    }

    public Voyage obtenirEntite(Long id) {
        return trouverVoyage(id);
    }

    private Voyage trouverVoyage(Long id) {
        return voyageRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Voyage", id));
    }

    private static void validerDates(LocalDate dateArrivee, LocalDate dateDepart) {
        if (dateArrivee == null || dateDepart == null || !dateDepart.isAfter(dateArrivee)) {
            throw new BadRequestException("dateDepart doit être postérieure à dateArrivee");
        }
    }

    static VoyageDTO toDto(Voyage voyage) {
        return new VoyageDTO(
                voyage.getId(), voyage.getTitre(), voyage.getDestination(), voyage.getVolId(),
                voyage.getHotelId(), voyage.getChambreId(), voyage.getDateArrivee(),
                voyage.getDateDepart(), voyage.getPrixParPersonne(), voyage.getDevise());
    }

    public static ReservationResponse toResponse(Reservation reservation) {
        return new ReservationResponse(
                reservation.getId(), reservation.getVoyageId(), reservation.getUserId(),
                reservation.getNbPlaces(), reservation.getStatut(),
                reservation.getReservationVolId(), reservation.getReservationHotelId(),
                reservation.getPaiementId(), reservation.getMontant(),
                reservation.getDevise(), reservation.getDateCreation());
    }
}
