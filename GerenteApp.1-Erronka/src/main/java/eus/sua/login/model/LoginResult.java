package eus.sua.login.model;

/** Resultado de un intento de login contra la API. */
public record LoginResult(boolean ok, int status, String message, String body) {}
