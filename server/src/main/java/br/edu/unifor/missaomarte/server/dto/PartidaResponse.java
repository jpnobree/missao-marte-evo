package br.edu.unifor.missaomarte.server.dto;

/** Partida como sai da API (nunca a entidade JPA): sem dados do jogador além do nome de usuário. */
public record PartidaResponse(
        Long id,
        String piloto,
        int pontos,
        String dificuldade,
        String modo,
        int resgatados,
        int movimentos,
        long duracaoSegundos,
        String registradaEm
) {}
