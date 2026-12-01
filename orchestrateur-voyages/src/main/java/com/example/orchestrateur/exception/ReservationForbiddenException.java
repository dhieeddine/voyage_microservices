package com.example.orchestrateur.exception;

public class ReservationForbiddenException extends RuntimeException {

    public ReservationForbiddenException() {
        super("Cette réservation appartient à un autre utilisateur");
    }
}
