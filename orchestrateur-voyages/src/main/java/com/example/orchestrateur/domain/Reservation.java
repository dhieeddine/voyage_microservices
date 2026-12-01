package com.example.orchestrateur.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "reservations")
public class Reservation {

    @Id
    private UUID id;

    @Column(name = "voyage_id", nullable = false)
    private Long voyageId;

    @Column(name = "user_id", nullable = false, length = 150)
    private String userId;

    @Column(name = "nb_places", nullable = false)
    private Integer nbPlaces;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutReservation statut;

    @Column(name = "reservation_vol_id")
    private Long reservationVolId;

    @Column(name = "reservation_hotel_id")
    private Long reservationHotelId;

    @Column(name = "paiement_id")
    private Long paiementId;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal montant;

    @Column(nullable = false, length = 3)
    private String devise;

    @Column(name = "methode_paiement", nullable = false, length = 50)
    private String methodePaiement;

    @Column(name = "date_creation", nullable = false)
    private Instant dateCreation;

    protected Reservation() {
    }

    public Reservation(UUID id, Long voyageId, String userId, Integer nbPlaces,
                       BigDecimal montant, String devise, String methodePaiement) {
        this.id = id;
        this.voyageId = voyageId;
        this.userId = userId;
        this.nbPlaces = nbPlaces;
        this.montant = montant;
        this.devise = devise;
        this.methodePaiement = methodePaiement;
        this.statut = StatutReservation.EN_COURS;
        this.dateCreation = Instant.now();
    }

    public void setReservationVolId(Long reservationVolId) {
        this.reservationVolId = reservationVolId;
    }

    public void setReservationHotelId(Long reservationHotelId) {
        this.reservationHotelId = reservationHotelId;
    }

    public void setPaiementId(Long paiementId) {
        this.paiementId = paiementId;
    }

    public void setStatut(StatutReservation statut) {
        this.statut = statut;
    }

    public UUID getId() {
        return id;
    }

    public Long getVoyageId() {
        return voyageId;
    }

    public String getUserId() {
        return userId;
    }

    public Integer getNbPlaces() {
        return nbPlaces;
    }

    public StatutReservation getStatut() {
        return statut;
    }

    public Long getReservationVolId() {
        return reservationVolId;
    }

    public Long getReservationHotelId() {
        return reservationHotelId;
    }

    public Long getPaiementId() {
        return paiementId;
    }

    public BigDecimal getMontant() {
        return montant;
    }

    public String getDevise() {
        return devise;
    }

    public String getMethodePaiement() {
        return methodePaiement;
    }

    public Instant getDateCreation() {
        return dateCreation;
    }
}
