package com.example.hotels.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;

@Entity
@Table(name = "reservations_hotel")
public class ReservationHotel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "chambre_id", nullable = false)
    private Chambre chambre;

    @Column(name = "user_id", nullable = false, length = 120)
    private String userId;

    @Column(name = "date_arrivee", nullable = false)
    private LocalDate dateArrivee;

    @Column(name = "date_depart", nullable = false)
    private LocalDate dateDepart;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutReservationHotel statut;

    protected ReservationHotel() {
    }

    public ReservationHotel(Chambre chambre, String userId, LocalDate dateArrivee,
                            LocalDate dateDepart, StatutReservationHotel statut) {
        this.chambre = chambre;
        this.userId = userId;
        this.dateArrivee = dateArrivee;
        this.dateDepart = dateDepart;
        this.statut = statut;
    }

    public Long getId() {
        return id;
    }

    public Chambre getChambre() {
        return chambre;
    }

    public String getUserId() {
        return userId;
    }

    public LocalDate getDateArrivee() {
        return dateArrivee;
    }

    public LocalDate getDateDepart() {
        return dateDepart;
    }

    public StatutReservationHotel getStatut() {
        return statut;
    }

    public void setStatut(StatutReservationHotel statut) {
        this.statut = statut;
    }
}
