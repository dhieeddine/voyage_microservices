package com.enit.vols.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.enit.vols.domain.ReservationVol;
import com.enit.vols.domain.StatutReservation;
import com.enit.vols.domain.Vol;
import com.enit.vols.dto.ReservationVolRequest;
import com.enit.vols.dto.ReservationVolResponse;
import com.enit.vols.exception.VolCompletException;
import com.enit.vols.repository.ReservationVolRepository;
import com.enit.vols.repository.VolRepository;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReservationVolServiceTest {

    @Mock
    private VolRepository volRepository;

    @Mock
    private ReservationVolRepository reservationVolRepository;

    private ReservationVolService reservationVolService;
    private Vol vol;

    @BeforeEach
    void setUp() {
        reservationVolService = new ReservationVolService(volRepository, reservationVolRepository);
        vol = new Vol("EN101", "Tunis", "Paris",
                LocalDateTime.of(2030, 5, 10, 8, 0),
                LocalDateTime.of(2030, 5, 10, 10, 30),
                250.0, 5);
    }

    @Test
    void reserverAvecPlacesDisponiblesDecrementeLeNombreDePlaces() {
        when(volRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(vol));
        when(reservationVolRepository.save(org.mockito.ArgumentMatchers.any(ReservationVol.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ReservationVolResponse response = reservationVolService.reserver(
                1L, new ReservationVolRequest("user-1", 2));

        assertEquals(3, vol.getPlacesDisponibles());
        assertEquals(StatutReservation.CONFIRMEE, response.statut());
        assertEquals("user-1", response.userId());
        verify(volRepository).findByIdForUpdate(1L);
        verify(reservationVolRepository).save(org.mockito.ArgumentMatchers.any(ReservationVol.class));
    }

    @Test
    void reserverSansAssezDePlacesLeveVolCompletException() {
        when(volRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(vol));

        assertThrows(VolCompletException.class, () -> reservationVolService.reserver(
                1L, new ReservationVolRequest("user-1", 6)));

        assertEquals(5, vol.getPlacesDisponibles());
        verify(reservationVolRepository, never())
                .save(org.mockito.ArgumentMatchers.any(ReservationVol.class));
    }
}
