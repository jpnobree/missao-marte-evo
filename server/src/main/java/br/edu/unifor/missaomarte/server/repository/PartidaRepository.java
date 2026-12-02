package br.edu.unifor.missaomarte.server.repository;

import br.edu.unifor.missaomarte.server.entity.JogadorEntity;
import br.edu.unifor.missaomarte.server.entity.PartidaEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface PartidaRepository extends JpaRepository<PartidaEntity, Long> {
    // JOIN FETCH: o nome do jogador é lido depois da transação (open-in-view desligado); sem isso dava
    // LazyInitializationException no histórico.
    @Query("SELECT p FROM PartidaEntity p JOIN FETCH p.jogador WHERE p.jogador = :jogador ORDER BY p.registradaEm DESC")
    List<PartidaEntity> findByJogadorOrderByRegistradaEmDesc(@Param("jogador") JogadorEntity jogador, Pageable pageable);

    @Query("SELECT p FROM PartidaEntity p JOIN FETCH p.jogador ORDER BY p.pontos DESC, p.duracaoSegundos ASC, p.movimentos ASC")
    List<PartidaEntity> listarRankingGlobal(Pageable pageable);

    // Versões filtradas: cada modo + dificuldade tem o seu ranking (e o histórico pode ser visto do mesmo jeito).
    @Query("SELECT p FROM PartidaEntity p JOIN FETCH p.jogador WHERE p.modo = :modo AND p.dificuldade = :dificuldade "
            + "ORDER BY p.pontos DESC, p.duracaoSegundos ASC, p.movimentos ASC")
    List<PartidaEntity> listarRanking(@Param("modo") String modo, @Param("dificuldade") String dificuldade, Pageable pageable);

    @Query("SELECT p FROM PartidaEntity p JOIN FETCH p.jogador WHERE p.jogador = :jogador AND p.modo = :modo "
            + "AND p.dificuldade = :dificuldade ORDER BY p.registradaEm DESC")
    List<PartidaEntity> listarHistorico(@Param("jogador") JogadorEntity jogador, @Param("modo") String modo,
                                        @Param("dificuldade") String dificuldade, Pageable pageable);
}