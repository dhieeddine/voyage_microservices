package com.example.hotels.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.hotels.domain.Chambre;
import com.example.hotels.domain.Hotel;
import com.example.hotels.domain.ReservationHotel;
import com.example.hotels.domain.StatutReservationHotel;
import com.example.hotels.domain.TypeChambre;
import com.example.hotels.dto.ReservationHotelRequest;
import com.example.hotels.exception.ChambreIndisponibleException;
import com.example.hotels.repository.ChambreRepository;
import com.example.hotels.repository.ReservationHotelRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class ReservationHotelServiceTest {

    @Mock
    private ChambreRepository chambreRepository;

    @Mock
    private ReservationHotelRepository reservationRepository;

    private ReservationHotelService service;
    private Hotel hotel;
    private Chambre chambre;

    @BeforeEach
    void setUp() {
        service = new ReservationHotelService(chambreRepository, reservationRepository);
        hotel = new Hotel("Hotel Test", "Tunis", "Adresse test", 4);
        ReflectionTestUtils.setField(hotel, "id", 4L);
        chambre = new Chambre(hotel, "101", TypeChambre.DOUBLE, new BigDecimal("180.00"), true);
        ReflectionTestUtils.setField(chambre, "id", 12L);
    }

    @Test
    void reservationChevauchantUneReservationExistanteEstRefusee() {
        when(chambreRepository.findByIdForUpdate(12L)).thenReturn(Optional.of(chambre));
        when(reservationRepository.existsOverlappingReservation(
                12L, LocalDate.of(2030, 6, 10), LocalDate.of(2030, 6, 12),
                StatutReservationHotel.CONFIRMEE)).thenReturn(true);

        assertThrows(ChambreIndisponibleException.class, () -> service.reserver(
                4L, new ReservationHotelRequest(
                        12L, "user-1", LocalDate.of(2030, 6, 10), LocalDate.of(2030, 6, 12))));

        verify(reservationRepository, never()).save(any(ReservationHotel.class));
    }

    @Test
    void annulationPasseLeStatutEtLibereLaPeriode() {
        ReservationHotel reservation = new ReservationHotel(
                chambre, "user-1", LocalDate.of(2030, 6, 10),
                LocalDate.of(2030, 6, 12), StatutReservationHotel.CONFIRMEE);
        when(reservationRepository.findByIdForUpdate(31L)).thenReturn(Optional.of(reservation));

        service.annuler(31L);

        assertEquals(StatutReservationHotel.ANNULEE, reservation.getStatut());
        verify(reservationRepository).findByIdForUpdate(31L);
    }

    @Test
    void reservationAvecPeriodeDisponibleEstConfirmee() {
        when(chambreRepository.findByIdForUpdate(12L)).thenReturn(Optional.of(chambre));
        when(reservationRepository.existsOverlappingReservation(
                12L, LocalDate.of(2030, 6, 10), LocalDate.of(2030, 6, 12),
                StatutReservationHotel.CONFIRMEE)).thenReturn(false);
        when(reservationRepository.save(any(ReservationHotel.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var response = service.reserver(
                4L, new ReservationHotelRequest(
                        12L, "user-1", LocalDate.of(2030, 6, 10), LocalDate.of(2030, 6, 12)));

        assertEquals(StatutReservationHotel.CONFIRMEE, response.statut());
        assertEquals("user-1", response.userId());
    }
}
