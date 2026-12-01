package com.example.orchestrateur.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "voyages")
public class Voyage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String titre;

    @Column(nullable = false, length = 100)
    private String destination;

    @Column(name = "vol_id", nullable = false)
    private Long volId;

    @Column(name = "hotel_id", nullable = false)
    private Long hotelId;

    @Column(name = "chambre_id", nullable = false)
    private Long chambreId;

    @Column(name = "date_arrivee", nullable = false)
    private LocalDate dateArrivee;

    @Column(name = "date_depart", nullable = false)
    private LocalDate dateDepart;

    @Column(name = "prix_par_personne", nullable = false, precision = 12, scale = 2)
    private BigDecimal prixParPersonne;

    @Column(nullable = false, length = 3)
    private String devise;

    protected Voyage() {
    }

    public Voyage(String titre, String destination, Long volId, Long hotelId, Long chambreId,
                  LocalDate dateArrivee, LocalDate dateDepart, BigDecimal prixParPersonne, String devise) {
        this.titre = titre;
        this.destination = destination;
        this.volId = volId;
        this.hotelId = hotelId;
        this.chambreId = chambreId;
        this.dateArrivee = dateArrivee;
        this.dateDepart = dateDepart;
        this.prixParPersonne = prixParPersonne;
        this.devise = devise;
    }

    public void mettreAJour(String titre, String destination, Long volId, Long hotelId, Long chambreId,
                            LocalDate dateArrivee, LocalDate dateDepart,
                            BigDecimal prixParPersonne, String devise) {
        this.titre = titre;
        this.destination = destination;
        this.volId = volId;
        this.hotelId = hotelId;
        this.chambreId = chambreId;
        this.dateArrivee = dateArrivee;
        this.dateDepart = dateDepart;
        this.prixParPersonne = prixParPersonne;
        this.devise = devise;
    }

    public Long getId() {
        return id;
    }

    public String getTitre() {
        return titre;
    }

    public String getDestination() {
        return destination;
    }

    public Long getVolId() {
        return volId;
    }

    public Long getHotelId() {
        return hotelId;
    }

    public Long getChambreId() {
        return chambreId;
    }

    public LocalDate getDateArrivee() {
        return dateArrivee;
    }

    public LocalDate getDateDepart() {
        return dateDepart;
    }

    public BigDecimal getPrixParPersonne() {
        return prixParPersonne;
    }

    public String getDevise() {
        return devise;
    }
}
