package com.example.paiement.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "paiements", uniqueConstraints = {
        @UniqueConstraint(name = "uk_paiement_idempotency_key", columnNames = "idempotency_key")
})
public class Paiement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "reservation_id", nullable = false, length = 100)
    private String reservationId;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal montant;

    @Column(nullable = false, length = 3)
    private String devise;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutPaiement statut;

    @Column(name = "methode_paiement", nullable = false, length = 50)
    private String methodePaiement;

    @Column(name = "date_creation", nullable = false)
    private LocalDateTime dateCreation;

    @Column(name = "date_traitement")
    private LocalDateTime dateTraitement;

    @Column(name = "idempotency_key", nullable = false)
    private UUID idempotencyKey;

    protected Paiement() {
    }

    public Paiement(String reservationId, BigDecimal montant, String devise,
                    StatutPaiement statut, String methodePaiement,
                    LocalDateTime dateCreation, LocalDateTime dateTraitement,
                    UUID idempotencyKey) {
        this.reservationId = reservationId;
        this.montant = montant;
        this.devise = devise;
        this.statut = statut;
        this.methodePaiement = methodePaiement;
        this.dateCreation = dateCreation;
        this.dateTraitement = dateTraitement;
        this.idempotencyKey = idempotencyKey;
    }

    public Long getId() {
        return id;
    }

    public String getReservationId() {
        return reservationId;
    }

    public BigDecimal getMontant() {
        return montant;
    }

    public String getDevise() {
        return devise;
    }

    public StatutPaiement getStatut() {
        return statut;
    }

    public void setStatut(StatutPaiement statut) {
        this.statut = statut;
    }

    public String getMethodePaiement() {
        return methodePaiement;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public LocalDateTime getDateTraitement() {
        return dateTraitement;
    }

    public void setDateTraitement(LocalDateTime dateTraitement) {
        this.dateTraitement = dateTraitement;
    }

    public UUID getIdempotencyKey() {
        return idempotencyKey;
    }
}
