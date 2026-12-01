package com.enit.vols.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import java.time.LocalDateTime;

@Entity
public class ReservationVol {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Vol vol;

    private String userId;
    private Integer nbPlaces;

    @Enumerated(EnumType.STRING)
    private StatutReservation statut;

    private LocalDateTime dateReservation;

    protected ReservationVol() {
    }

    public ReservationVol(Vol vol, String userId, Integer nbPlaces, StatutReservation statut,
                          LocalDateTime dateReservation) {
        this.vol = vol;
        this.userId = userId;
        this.nbPlaces = nbPlaces;
        this.statut = statut;
        this.dateReservation = dateReservation;
    }

    public Long getId() {
        return id;
    }

    public Vol getVol() {
        return vol;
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

    public void setStatut(StatutReservation statut) {
        this.statut = statut;
    }

    public LocalDateTime getDateReservation() {
        return dateReservation;
    }
}
