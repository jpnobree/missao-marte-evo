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
}