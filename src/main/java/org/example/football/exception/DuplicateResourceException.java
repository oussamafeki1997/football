package org.example.football.exception;

/** Exception fonctionnelle levée lorsqu'une ressource (équipe) existe déjà. */
public class DuplicateResourceException extends RuntimeException {
    public DuplicateResourceException(String message) { super(message); }
}

