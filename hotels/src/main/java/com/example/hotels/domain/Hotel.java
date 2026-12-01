package com.example.hotels.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

@Entity
@Table(name = "hotels")
public class Hotel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String nom;

    @Column(nullable = false, length = 100)
    private String ville;

    @Column(nullable = false, length = 250)
    private String adresse;

    @Min(1)
    @Max(5)
    @Column(nullable = false)
    private Integer etoiles;

    protected Hotel() {
    }

    public Hotel(String nom, String ville, String adresse, Integer etoiles) {
        this.nom = nom;
        this.ville = ville;
        this.adresse = adresse;
        this.etoiles = etoiles;
    }

    public Long getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public String getVille() {
        return ville;
    }

    public String getAdresse() {
        return adresse;
    }

    public Integer getEtoiles() {
        return etoiles;
    }
}
