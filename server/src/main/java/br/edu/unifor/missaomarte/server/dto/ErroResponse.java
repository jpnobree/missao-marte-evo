package br.edu.unifor.missaomarte.server.dto;

import java.time.Instant;

public record ErroResponse(int status, String erro, Instant timestamp) {
    public static ErroResponse de(int status, String erro) {
        return new ErroResponse(status, erro, Instant.now());
    }
}