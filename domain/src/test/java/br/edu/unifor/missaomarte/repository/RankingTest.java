package br.edu.unifor.missaomarte.repository;

import br.edu.unifor.missaomarte.model.RankingEntry;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RankingTest {

    @TempDir
    Path pasta;

    private static RankingEntry e(String nome, int pontos) {
        return new RankingEntry(nome, pontos, "2026-11-25 10:00:00", 5, "MEDIO", 42, 28);
    }

    @Test
    void linhaTemOFormatoDocumentadoNoReadme() {
        assertEquals("{\"nome\":\"PilotoYuri\",\"pontos\":45,\"dataHora\":\"2026-08-26 14:30:00\",\"passageiros\":5,"
                        + "\"dificuldade\":\"MEDIO\",\"duracao\":42,\"movimentos\":28,\"modo\":\"CLASSICO\"}",
                RankingJson.formatar(new RankingEntry("PilotoYuri", 45, "2026-08-26 14:30:00", 5, "MEDIO", 42, 28)));
    }

    @Test
    void idaEVoltaPreservaTodosOsCampos() {
        RankingEntry lida = RankingJson.ler(RankingJson.formatar(e("Ana", 77)));
        assertEquals("Ana", lida.getNomeJogador());
        assertEquals(77, lida.getPontos());
        assertEquals("2026-11-25 10:00:00", lida.getDataHora());
        assertEquals(5, lida.getPassageirosColetados());
        assertEquals("MEDIO", lida.getDificuldade());
        assertEquals(42, lida.getDuracaoSegundos());
        assertEquals(28, lida.getMovimentos());
    }

    @Test
    void nomesComAspasVirgulasBarrasEChavesSobrevivem() {
        String nome = "Zé \"Ás\", o \\ {Piloto}: [1]\ncom\tquebra";
        assertEquals(nome, RankingJson.ler(RankingJson.formatar(e(nome, 1))).getNomeJogador());
    }

    @Test
    void leOArquivoAntigoDoRepositorioIncluindoLinhaComDoisObjetosColados() {
        String antigo = "[{\"name\":\"Joao\",\"score\":40}]{\"nome\":\"Joao\",\"pontos\":65,\"dataHora\":\"2026-08-26 11:17:07\",\"passageiros\":3,\"dificuldade\":\"NORMAL\"}\n"
                + "{\"nome\":\"Nobre\",\"pontos\":91,\"dataHora\":\"2026-08-26 11:24:15\",\"passageiros\":5,\"dificuldade\":\"DIFICIL\",\"duracao\":35,\"movimentos\":22}\n";
        List<RankingEntry> lidos = RankingJson.lerTodas(antigo);
        assertEquals(2, lidos.size());
        assertEquals("Nobre", lidos.get(0).getNomeJogador());
        assertEquals(35, lidos.get(0).getDuracaoSegundos());
        assertEquals("Joao", lidos.get(1).getNomeJogador());
        assertEquals(0, lidos.get(1).getMovimentos(), "linha antiga sem 'movimentos' vira 0");
    }

    @Test
    void linhasInvalidasSaoIgnoradasSemDerrubarAsValidas() {
        String texto = "lixo\n\n{\"nome\":\"A\"}\n{\"nome\":\"B\",\"pontos\":\"abc\"}\n{\"nome\":\"C\",\"pontos\":7}\n{\"nome\":\"D\",\"pontos\":";
        List<RankingEntry> lidos = RankingJson.lerTodas(texto);
        assertEquals(1, lidos.size());
        assertEquals("C", lidos.get(0).getNomeJogador());
    }

    @Test
    void ordenaPorPontuacaoMantendoOrdemNosEmpates() {
        String texto = RankingJson.formatar(e("A", 10)) + "\n" + RankingJson.formatar(e("B", 30)) + "\n"
                + RankingJson.formatar(e("C", 30)) + "\n";
        List<RankingEntry> lidos = RankingJson.lerTodas(texto);
        assertEquals("B", lidos.get(0).getNomeJogador());
        assertEquals("C", lidos.get(1).getNomeJogador());
        assertEquals("A", lidos.get(2).getNomeJogador());
    }

    @Test
    void repositorioDeArquivoSalvaListaEReseta() {
        ArquivoRankingRepository repo = new ArquivoRankingRepository(pasta.resolve("ranking.json").toString());
        assertTrue(repo.listarOrdenado().isEmpty());
        assertFalse(repo.resetar(), "nada para apagar");
        repo.salvar(e("A", 10));
        repo.salvar(e("B", 30));
        assertEquals("B", repo.listarOrdenado().get(0).getNomeJogador());
        assertTrue(repo.resetar());
        assertTrue(repo.listarOrdenado().isEmpty());
    }

    @Test
    void arquivoCorrompidoViraRankingVazio() throws IOException {
        Path arquivo = pasta.resolve("ranking.json");
        Files.write(arquivo, "isso não é json\n{{{{".getBytes(StandardCharsets.UTF_8));
        assertTrue(new ArquivoRankingRepository(arquivo.toString()).listarOrdenado().isEmpty());
    }
}
