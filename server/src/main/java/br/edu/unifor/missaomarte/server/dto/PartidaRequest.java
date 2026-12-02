package br.edu.unifor.missaomarte.server.dto;

import jakarta.validation.constraints.*;

public record PartidaRequest(
        @Min(value = 1, message = "Pontuação deve ser positiva")
        @Max(value = 10000, message = "Pontuação fora do limite esperado")
        int pontos,

        @NotBlank(message = "Dificuldade é obrigatória")
        @Pattern(regexp = "^(FACIL|MEDIO|DIFICIL)$", message = "Dificuldade inválida")
        String dificuldade,

        @NotBlank(message = "Modo é obrigatório")
        @Pattern(regexp = "^(CLASSICO|CACADA|INFINITO|RELAMPAGO)$", message = "Modo inválido")
        String modo,

        // Limites largos o bastante para uma campanha longa do modo Infinito (5 resgates por setor).
        @Min(0) @Max(5000) int resgatados,
        @Min(1) @Max(100000) int movimentos,
        @Min(0) @Max(86400) long duracaoSegundos
) {}