package br.edu.unifor.missaomarte.repository;

import br.edu.unifor.missaomarte.model.RankingEntry;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

/** Ranking em arquivo comum (console e testes). No Android use o repositório baseado em armazenamento do libGDX. */
public class ArquivoRankingRepository implements RankingRepository {
    private final Path arquivo;

    public ArquivoRankingRepository(String caminho) {
        this.arquivo = Paths.get(caminho);
    }

    @Override
    public void salvar(RankingEntry e) {
        String linha = RankingJson.formatar(e) + System.lineSeparator();
        try {
            Files.write(arquivo, linha.getBytes(StandardCharsets.UTF_8), StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }

    @Override
    public List<RankingEntry> listarOrdenado() {
        if (!Files.exists(arquivo)) return new ArrayList<>();
        try {
            return RankingJson.lerTodas(new String(Files.readAllBytes(arquivo), StandardCharsets.UTF_8));
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }

    @Override
    public boolean resetar() {
        try {
            return Files.deleteIfExists(arquivo);
        } catch (IOException ex) {
            return false;
        }
    }
}
