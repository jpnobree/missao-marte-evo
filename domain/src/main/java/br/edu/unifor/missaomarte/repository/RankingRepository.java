package br.edu.unifor.missaomarte.repository;

import br.edu.unifor.missaomarte.model.RankingEntry;

import java.util.List;

public interface RankingRepository {
    void salvar(RankingEntry entry);
    List<RankingEntry> listarOrdenado();
    boolean resetar();
}
