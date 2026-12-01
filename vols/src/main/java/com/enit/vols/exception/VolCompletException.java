package com.enit.vols.exception;

public class VolCompletException extends RuntimeException {

    public VolCompletException(Long volId) {
        super("Places insuffisantes pour le vol " + volId);
    }
}
