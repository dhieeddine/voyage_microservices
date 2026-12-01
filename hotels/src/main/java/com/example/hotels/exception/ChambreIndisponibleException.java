package com.example.hotels.exception;

public class ChambreIndisponibleException extends RuntimeException {

    public ChambreIndisponibleException(Long chambreId) {
        super("La chambre " + chambreId + " est indisponible pour les dates demandées");
    }
}
