package com.example.orchestrateur.client;

import com.example.orchestrateur.exception.BadRequestException;
import com.example.orchestrateur.exception.DownstreamConflictException;
import com.example.orchestrateur.exception.PaymentRefusedException;
import com.example.orchestrateur.exception.ResourceNotFoundException;
import com.example.orchestrateur.exception.ServiceUnavailableException;
import feign.FeignException;

public final class DownstreamErrors {

    private DownstreamErrors() {
    }

    public static RuntimeException map(String service, Throwable cause) {
        if (cause instanceof PaymentRefusedException
                || cause instanceof DownstreamConflictException
                || cause instanceof ResourceNotFoundException
                || cause instanceof BadRequestException
                || cause instanceof ServiceUnavailableException) {
            return (RuntimeException) cause;
        }
        if (cause instanceof FeignException feignException) {
            return switch (feignException.status()) {
                case 400 -> new BadRequestException("Requête refusée par le service " + service);
                case 402 -> new PaymentRefusedException("Le service Paiement a refusé la transaction");
                case 404 -> new ResourceNotFoundException("Ressource du service " + service, "demandée");
                case 409 -> new DownstreamConflictException(
                        "Conflit signalé par le service " + service, cause);
                default -> new ServiceUnavailableException(
                        "Le service " + service + " est indisponible", cause);
            };
        }
        return new ServiceUnavailableException("Le service " + service + " est indisponible", cause);
    }
}
