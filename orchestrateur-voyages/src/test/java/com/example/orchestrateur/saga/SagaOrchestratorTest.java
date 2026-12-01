package com.example.orchestrateur.saga;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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
import com.example.orchestrateur.dto.PaiementDTO;
import com.example.orchestrateur.dto.ReservationRequest;
import com.example.orchestrateur.exception.DownstreamConflictException;
import com.example.orchestrateur.exception.PaymentRefusedException;
import com.example.orchestrateur.service.ReservationStateService;
import com.example.orchestrateur.service.VoyageService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class SagaOrchestratorTest {

    @Mock
    private VolsGateway volsGateway;

    @Mock
    private HotelsGateway hotelsGateway;

    @Mock
    private PaiementGateway paiementGateway;

    @Mock
    private ReservationStateService reservationStateService;

    @Mock
    private VoyageService voyageService;

    private SagaOrchestrator saga;
    private Voyage voyage;
    private AtomicReference<Reservation> reservationState;

    @BeforeEach
    void setUp() {
        saga = new SagaOrchestrator(
                volsGateway, hotelsGateway, paiementGateway, reservationStateService, voyageService);
        voyage = new Voyage(
                "Voyage Test", "Paris", 21L, 32L, 43L,
                LocalDate.of(2030, 6, 10), LocalDate.of(2030, 6, 12),
                new BigDecimal("450.00"), "TND");
        ReflectionTestUtils.setField(voyage, "id", 1L);
        reservationState = new AtomicReference<>();
        when(voyageService.obtenirEntite(1L)).thenReturn(voyage);
        when(reservationStateService.creerEnCours(any(Reservation.class)))
                .thenAnswer(invocation -> {
                    Reservation reservation = invocation.getArgument(0);
                    reservationState.set(reservation);
                    return reservation;
                });
    }

    @Test
    void parcoursReussiConfirmeApresLesTroisServices() {
        when(volsGateway.reserver(any(), any(VolReservationRequest.class), any()))
                .thenReturn(new VolReservationResponse(12L, 21L, "user-1", 2, "CONFIRMEE"));
        when(hotelsGateway.reserver(any(), any(HotelReservationRequest.class), any()))
                .thenReturn(new HotelReservationResponse(
                        13L, 43L, 32L, "user-1",
                        LocalDate.of(2030, 6, 10), LocalDate.of(2030, 6, 12), "CONFIRMEE"));
        when(paiementGateway.payer(any(PaiementRequest.class), any(), any()))
                .thenReturn(new PaiementDTO(14L, "reservation", new BigDecimal("900.00"),
                        "TND", "SUCCESS", "CARTE",
                        LocalDateTime.now(), LocalDateTime.now()));
        when(reservationStateService.confirmer(any(), any())).thenAnswer(invocation -> {
            Reservation reservation = reservationState.get();
            reservation.setStatut(StatutReservation.CONFIRMEE);
            reservation.setPaiementId(invocation.getArgument(1));
            return reservation;
        });

        var response = saga.reserver(
                1L, new ReservationRequest(2, "CARTE", null), "user-1", "correlation-1");

        assertEquals(StatutReservation.CONFIRMEE, response.statut());
        assertEquals(new BigDecimal("900.00"), response.montant());
        verify(volsGateway, never()).annuler(any(), any());
        verify(hotelsGateway, never()).annuler(any(), any());
    }

    @Test
    void echecEtapeHotelCompenseLaReservationVol() {
        when(volsGateway.reserver(any(), any(VolReservationRequest.class), any()))
                .thenReturn(new VolReservationResponse(12L, 21L, "user-1", 2, "CONFIRMEE"));
        when(hotelsGateway.reserver(any(), any(HotelReservationRequest.class), any()))
                .thenThrow(new DownstreamConflictException("Chambre déjà prise", null));

        assertThrows(DownstreamConflictException.class, () -> saga.reserver(
                1L, new ReservationRequest(2, "CARTE", null), "user-1", "correlation-1"));

        verify(volsGateway).annuler(12L, "correlation-1");
        verify(hotelsGateway, never()).annuler(any(), any());
        verify(reservationStateService).annuler(any());
    }

    @Test
    void echecPaiementCompenseHotelPuisVol() {
        when(volsGateway.reserver(any(), any(VolReservationRequest.class), any()))
                .thenReturn(new VolReservationResponse(12L, 21L, "user-1", 2, "CONFIRMEE"));
        when(hotelsGateway.reserver(any(), any(HotelReservationRequest.class), any()))
                .thenReturn(new HotelReservationResponse(
                        13L, 43L, 32L, "user-1",
                        LocalDate.of(2030, 6, 10), LocalDate.of(2030, 6, 12), "CONFIRMEE"));
        when(paiementGateway.payer(any(PaiementRequest.class), any(), any()))
                .thenThrow(new PaymentRefusedException("Plafond dépassé"));

        assertThrows(PaymentRefusedException.class, () -> saga.reserver(
                1L, new ReservationRequest(2, "CARTE", null), "user-1", "correlation-1"));

        InOrder compensationOrder = inOrder(hotelsGateway, volsGateway);
        compensationOrder.verify(hotelsGateway).annuler(13L, "correlation-1");
        compensationOrder.verify(volsGateway).annuler(12L, "correlation-1");
        verify(reservationStateService).annuler(any());
    }
}
