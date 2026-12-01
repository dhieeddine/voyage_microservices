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
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;
import java.math.BigDecimal;

@Entity
@Table(name = "chambres", uniqueConstraints = {
        @UniqueConstraint(name = "uk_chambre_hotel_numero", columnNames = {"hotel_id", "numero"})
})
public class Chambre {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "hotel_id", nullable = false)
    private Hotel hotel;

    @Column(nullable = false, length = 20)
    private String numero;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TypeChambre type;

    @Column(name = "prix_par_nuit", nullable = false, precision = 12, scale = 2)
    private BigDecimal prixParNuit;

    @Column(nullable = false)
    private boolean disponible;

    @Version
    private Long version;

    protected Chambre() {
    }

    public Chambre(Hotel hotel, String numero, TypeChambre type, BigDecimal prixParNuit,
                   boolean disponible) {
        this.hotel = hotel;
        this.numero = numero;
        this.type = type;
        this.prixParNuit = prixParNuit;
        this.disponible = disponible;
    }

    public Long getId() {
        return id;
    }

    public Hotel getHotel() {
        return hotel;
    }

    public String getNumero() {
        return numero;
    }

    public TypeChambre getType() {
        return type;
    }

    public BigDecimal getPrixParNuit() {
        return prixParNuit;
    }

    public boolean isDisponible() {
        return disponible;
    }

    public Long getVersion() {
        return version;
    }
}
