package com.enit.vols.service;

import com.enit.vols.domain.Vol;
import com.enit.vols.dto.VolRequest;
import com.enit.vols.dto.VolResponse;
import com.enit.vols.exception.ResourceNotFoundException;
import com.enit.vols.repository.VolRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VolService {

    private final VolRepository volRepository;

    public VolService(VolRepository volRepository) {
        this.volRepository = volRepository;
    }

    @Transactional(readOnly = true)
    public List<VolResponse> rechercher(String depart, String destination) {
        List<Vol> vols;
        if (depart != null && destination != null) {
            vols = volRepository.findByDepartAndDestination(depart, destination);
        } else if (depart != null) {
            vols = volRepository.findByDepart(depart);
        } else if (destination != null) {
            vols = volRepository.findByDestination(destination);
        } else {
            vols = volRepository.findAll();
        }
        return vols.stream().map(VolService::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public VolResponse obtenirParId(Long id) {
        return toResponse(trouverVol(id));
    }

    @Transactional
    public VolResponse creer(VolRequest request) {
        validerDates(request);
        Vol vol = new Vol(
                request.numeroVol(),
                request.depart(),
                request.destination(),
                request.dateDepart(),
                request.dateArrivee(),
                request.prix(),
                request.placesDisponibles());
        return toResponse(volRepository.save(vol));
    }

    @Transactional
    public VolResponse modifier(Long id, VolRequest request) {
        validerDates(request);
        Vol vol = trouverVol(id);
        vol.setNumeroVol(request.numeroVol());
        vol.setDepart(request.depart());
        vol.setDestination(request.destination());
        vol.setDateDepart(request.dateDepart());
        vol.setDateArrivee(request.dateArrivee());
        vol.setPrix(request.prix());
        vol.setPlacesDisponibles(request.placesDisponibles());
        return toResponse(volRepository.save(vol));
    }

    private Vol trouverVol(Long id) {
        return volRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vol", id));
    }

    private static void validerDates(VolRequest request) {
        if (!request.dateArrivee().isAfter(request.dateDepart())) {
            throw new IllegalArgumentException("La date d'arrivée doit être postérieure à la date de départ");
        }
    }

    public static VolResponse toResponse(Vol vol) {
        return new VolResponse(
                vol.getId(),
                vol.getNumeroVol(),
                vol.getDepart(),
                vol.getDestination(),
                vol.getDateDepart(),
                vol.getDateArrivee(),
                vol.getPrix(),
                vol.getPlacesDisponibles(),
                vol.getVersion());
    }
}
