package br.edu.unifor.missaomarte.console;

import br.edu.unifor.missaomarte.model.Astronauta;
import br.edu.unifor.missaomarte.model.Dificuldade;
import br.edu.unifor.missaomarte.model.Engenheiro;
import br.edu.unifor.missaomarte.model.Missao;
import br.edu.unifor.missaomarte.model.Professor;
import br.edu.unifor.missaomarte.repository.ArquivoRankingRepository;
import br.edu.unifor.missaomarte.service.PartidaService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Random;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Joga o console de ponta a ponta com entrada roteirizada. */
class JogoConsoleTest {

    @TempDir
    Path pasta;

    private final PrintStream original = System.out;
    private ByteArrayOutputStream bytes;

    @BeforeEach
    void capturarSaida() throws Exception {
        bytes = new ByteArrayOutputStream();
        System.setOut(new PrintStream(bytes, true, "UTF-8"));
    }

    @AfterEach
    void restaurarSaida() {
        System.setOut(original);
    }

    /** Serviço que cria a missão normal, mas sem asteroides nem inimigos, para o roteiro ser previsível. */
    private PartidaService servicoSemPerigos() {
        return new PartidaService(new ArquivoRankingRepository(pasta.resolve("ranking.json").toString()), new Random(1)) {
            @Override
            public Missao novaMissao(String piloto, Dificuldade dif, int tamanhoMapa) {
                Missao m = super.novaMissao(piloto, dif, tamanhoMapa);
                m.getAsteroides().clear();
                m.getInimigos().clear();
                m.getPassageiros().clear(); // lugares conhecidos para o roteiro (no jogo eles são sorteados)
                m.adicionarPassageiro(new Professor("Prof. Silva", 2, 2));
                m.adicionarPassageiro(new Engenheiro("Eng. Souza", -2, 1));
                m.adicionarPassageiro(new Astronauta("Astro. Yuri", 1, -2));
                m.adicionarPassageiro(new Engenheiro("Eng. Ana", -1, -2));
                m.adicionarPassageiro(new Astronauta("Astro. Bob", 2, -1));
                return m;
            }
        };
    }

    private String jogar(String roteiro) {
        new JogoConsole(new Scanner(roteiro), servicoSemPerigos(), new MapaRenderer()).iniciar();
        return new String(bytes.toByteArray(), StandardCharsets.UTF_8);
    }

    private static String linhas(String... l) {
        return String.join("\n", l) + "\n";
    }

    @Test
    void partidaCompletaTerminaEmVitoriaERegistraNoRanking() {
        String saida = jogar(linhas("1", "Ana", "1", "5",
                "D", "D", "W", "W",          // (2,2) Prof. Silva
                "S", "S", "S",               // (2,-1) Astro. Bob
                "S", "A",                    // (1,-2) Astro. Yuri
                "A", "A", "A",               // (-2,-2) passando por Eng. Ana em (-1,-2)
                "W", "W", "W",               // (-2,1) Eng. Souza
                "D", "D", "S",               // volta à plataforma
                "2", "4"));
        assertTrue(saida.contains("Resgatou Prof. Silva! +10 pts."), saida);
        assertTrue(saida.contains("TODOS OS PASSAGEIROS A BORDO"));
        assertTrue(saida.contains("POUSO CONCLUÍDO COM SUCESSO"));
        assertTrue(saida.contains("Passageiros resgatados: 5"));
        assertTrue(saida.contains("Pontuação registrada com sucesso!"));
        assertTrue(saida.contains("1º - Ana | Pontos: "), "ranking deve listar a partida");
    }

    @Test
    void desistirComQVoltaAoMenuSemRegistrar() {
        String saida = jogar(linhas("1", "Ana", "2", "4", "Q", "2", "4"));
        assertTrue(saida.contains("Nenhum registro encontrado no ranking."));
        assertFalse(saida.contains("Pontuação registrada"));
    }

    @Test
    void tamanhoInvalidoEhPerguntadoDeNovoAteSerValido() {
        String saida = jogar(linhas("1", "Ana", "1", "abc", "2", "0", "99", "4", "Q", "4"));
        int avisos = saida.split("Informe um número inteiro de 3 a 50\\.", -1).length - 1;
        assertEquals(4, avisos, saida);
        assertTrue(saida.contains("--- FASE 1: RESGATE TODOS OS PASSAGEIROS ---"));
    }

    @Test
    void entradaQueAcabaNoMeioDaPartidaEncerraSemExcecao() {
        String saida = jogar(linhas("1", "Ana", "1", "5", "D"));
        assertTrue(saida.contains("Entrada encerrada."), saida);
    }

    @Test
    void opcaoInvalidaNoMenuEhAvisada() {
        String saida = jogar(linhas("9", "4"));
        assertTrue(saida.contains("Opção inválida! Escolha de 1 a 4."));
        assertTrue(saida.contains("Encerrando o sistema espacial."));
    }

    @Test
    void resetarSemHistoricoAvisa() {
        assertTrue(jogar(linhas("3", "4")).contains("Não existe histórico de ranking para apagar."));
    }

    @Test
    void mapaDesenhaYParaCimaEPlataformaNaOrigem() {
        Missao m = new PartidaService(new ArquivoRankingRepository(pasta.resolve("r.json").toString()), new Random(1))
                .novaMissao("T", Dificuldade.FACIL, 3);
        m.getAsteroides().clear();
        m.getInimigos().clear();
        m.getNave().mover(0, 3); // topo do mapa (y = +3)
        String[] linhas = new MapaRenderer().renderizar(m).split("\n");
        // linhas[0] é vazia, linhas[1] é o título; a primeira linha do mapa é y=+3
        assertTrue(linhas[2].contains("@"), "nave em y=+3 aparece na primeira linha do desenho");
        assertTrue(new MapaRenderer().renderizar(m).contains("L"), "plataforma visível quando a nave sai de cima");
    }
}
