package com.example.orchestrateur.saga;

@FunctionalInterface
public interface CompensationAction extends Runnable {

    void compenser();

    @Override
    default void run() {
        compenser();
    }
}
