package com.example.paiement.exception;

public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String resource, Long id) {
        super(resource + " avec l'identifiant " + id + " introuvable");
    }
}
