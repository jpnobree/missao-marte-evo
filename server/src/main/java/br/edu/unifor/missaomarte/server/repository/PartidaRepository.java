package br.edu.unifor.missaomarte.server.repository;

import br.edu.unifor.missaomarte.server.entity.JogadorEntity;
import br.edu.unifor.missaomarte.server.entity.PartidaEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface PartidaRepository extends JpaRepository<PartidaEntity, Long> {
    List<PartidaEntity> findByJogadorOrderByRegistradaEmDesc(JogadorEntity jogador, Pageable pageable);

    @Query("SELECT p FROM PartidaEntity p JOIN FETCH p.jogador ORDER BY p.pontos DESC, p.duracaoSegundos ASC, p.movimentos ASC")
    List<PartidaEntity> listarRankingGlobal(Pageable pageable);
}