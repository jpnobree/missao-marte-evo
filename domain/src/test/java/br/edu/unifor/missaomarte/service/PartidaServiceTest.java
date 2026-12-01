package br.edu.unifor.missaomarte.service;

import br.edu.unifor.missaomarte.model.Asteroide;
import br.edu.unifor.missaomarte.model.Dificuldade;
import br.edu.unifor.missaomarte.model.Inimigo;
import br.edu.unifor.missaomarte.model.Missao;
import br.edu.unifor.missaomarte.model.Passageiro;
import br.edu.unifor.missaomarte.model.RankingEntry;
import br.edu.unifor.missaomarte.repository.RankingRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class PartidaServiceTest {

    /** Ranking em memória: a regra da partida não precisa de arquivo. */
    static class RankingFalso implements RankingRepository {
        final List<RankingEntry> dados = new ArrayList<>();
        public void salvar(RankingEntry e) { dados.add(e); Collections.sort(dados); }
        public List<RankingEntry> listarOrdenado() { return new ArrayList<>(dados); }
        public boolean resetar() { boolean tinha = !dados.isEmpty(); dados.clear(); return tinha; }
    }

    private final RankingFalso ranking = new RankingFalso();

    private PartidaService servico(long semente) {
        return new PartidaService(ranking, new Random(semente));
    }

    /** Missão sem perigos, para testar movimento, resgate e pouso sem sorteio atrapalhando. */
    private Missao limpa(Dificuldade d, int tamanho) {
        Missao m = servico(1).novaMissao("T", d, tamanho);
        m.getAsteroides().clear();
        m.getInimigos().clear();
        return m;
    }

    // ------------------------------------------------------------ montagem

    @Test
    void pontosIniciaisSaoOsDaDificuldade() {
        assertEquals(30, servico(1).novaMissao("T", Dificuldade.FACIL, 5).getPontos());
        assertEquals(20, servico(1).novaMissao("T", Dificuldade.MEDIO, 5).getPontos());
        assertEquals(15, servico(1).novaMissao("T", Dificuldade.DIFICIL, 5).getPontos());
    }

    @ParameterizedTest
    @EnumSource(Dificuldade.class)
    void missaoTemCincoPassageirosUmInimigoEAsteroidesDaDificuldade(Dificuldade d) {
        Missao m = servico(3).novaMissao("T", d, 5);
        assertEquals(5, m.getPassageiros().size());
        assertEquals(1, m.getInimigos().size());
        assertEquals(d.getQtdAsteroides(), m.getAsteroides().size());
        assertEquals(d.getCapacidadeNave(), m.getNave().getCapacidade());
        assertTrue(m.getNave().estaEm(0, 0));
    }

    @ParameterizedTest
    @EnumSource(Dificuldade.class)
    void asteroidesNuncaCobremPassageiroPlataformaInimigoNemOutroAsteroide(Dificuldade d) {
        for (int tamanho = PartidaService.TAMANHO_MINIMO; tamanho <= 8; tamanho++) {
            for (int semente = 0; semente < 1000; semente++) {
                Missao m = servico(semente).novaMissao("T", d, tamanho);
                Set<String> usadas = new HashSet<>();
                for (Asteroide a : m.getAsteroides()) {
                    assertTrue(m.dentroDoMapa(a.getX(), a.getY()), "fora do mapa");
                    assertFalse(a.estaEm(0, 0), "asteroide na plataforma");
                    for (Passageiro p : m.getPassageiros()) assertFalse(a.mesmaPosicao(p), "asteroide sobre passageiro");
                    for (Inimigo i : m.getInimigos()) assertFalse(a.mesmaPosicao(i), "asteroide sobre inimigo");
                    assertTrue(usadas.add(a.getX() + "," + a.getY()), "dois asteroides na mesma célula");
                }
            }
        }
    }

    @Test
    void todosOsElementosIniciaisCabemNoMapaMinimo() {
        Missao m = servico(1).novaMissao("T", Dificuldade.DIFICIL, PartidaService.TAMANHO_MINIMO);
        for (Passageiro p : m.getPassageiros()) assertTrue(m.dentroDoMapa(p.getX(), p.getY()));
        for (Inimigo i : m.getInimigos()) assertTrue(m.dentroDoMapa(i.getX(), i.getY()));
    }

    @Test
    void tamanhoForaDoIntervaloEhRejeitado() {
        assertThrows(IllegalArgumentException.class, () -> servico(1).novaMissao("T", Dificuldade.FACIL, 2));
        assertThrows(IllegalArgumentException.class, () -> servico(1).novaMissao("T", Dificuldade.FACIL, 0));
        assertThrows(IllegalArgumentException.class, () -> servico(1).novaMissao("T", Dificuldade.FACIL, 51));
    }

    @Test
    void mesmaSementeGeraMesmoCenario() {
        Missao a = servico(42).novaMissao("T", Dificuldade.MEDIO, 6);
        Missao b = servico(42).novaMissao("T", Dificuldade.MEDIO, 6);
        for (int i = 0; i < a.getAsteroides().size(); i++) {
            assertTrue(a.getAsteroides().get(i).mesmaPosicao(b.getAsteroides().get(i)));
        }
    }

    // ------------------------------------------------------------ turnos

    @Test
    void movimentoLivreContinuaEContaMovimentoSemGastarCombustivelNoResgate() {
        Missao m = limpa(Dificuldade.MEDIO, 5);
        assertEquals(ResultadoTurno.CONTINUA, servico(1).jogarTurno(m, 1, 0));
        assertEquals(1, m.getMovimentos());
        assertEquals(20, m.getPontos(), "na fase de resgate andar não gasta combustível");
    }

    @Test
    void resgateSomaOsPontosDoTipoEGuardaOUltimoResgatado() {
        Missao m = limpa(Dificuldade.MEDIO, 5);
        PartidaService s = servico(1);
        assertEquals(ResultadoTurno.CONTINUA, s.jogarTurno(m, 1, 0));
        assertEquals(ResultadoTurno.CONTINUA, s.jogarTurno(m, 0, -1));
        assertEquals(ResultadoTurno.RESGATE, s.jogarTurno(m, 0, -1)); // astronauta em (1,-2)
        assertEquals(40, m.getPontos());
        assertEquals(1, m.getResgatados());
        assertEquals("Astro. Yuri", m.getUltimoResgatado().getNome());
        assertEquals(4, m.getPassageiros().size());
    }

    @Test
    void naveNaoSaiDoMapaEBaterNaBordaViraTurnoSemMovimento() {
        Missao m = limpa(Dificuldade.MEDIO, 3);
        PartidaService s = servico(1);
        for (int i = 0; i < 3; i++) s.jogarTurno(m, 0, 1);
        assertTrue(m.getNave().estaEm(0, 3));
        int movimentos = m.getMovimentos();
        assertEquals(ResultadoTurno.CONTINUA, s.jogarTurno(m, 0, 1));
        assertTrue(m.getNave().estaEm(0, 3), "a nave ficou na borda");
        assertEquals(movimentos, m.getMovimentos(), "movimento barrado não conta");
        assertTrue(m.dentroDoMapa(m.getNave().getX(), m.getNave().getY()));
    }

    @Test
    void naveNuncaSaiDoMapaEmPassosAleatorios() {
        Random sorteio = new Random(9);
        for (int semente = 0; semente < 200; semente++) {
            Missao m = servico(semente).novaMissao("T", Dificuldade.FACIL, 3);
            PartidaService s = servico(semente);
            for (int passo = 0; passo < 80; passo++) {
                ResultadoTurno r = s.jogarTurno(m, sorteio.nextInt(3) - 1, sorteio.nextInt(3) - 1);
                assertTrue(m.dentroDoMapa(m.getNave().getX(), m.getNave().getY()));
                if (r.encerraMissao()) break;
            }
        }
    }

    @Test
    void ultimoPassageiroAvisaQueTodosEstaoABordo() {
        Missao m = limpa(Dificuldade.MEDIO, 5);
        PartidaService s = servico(1);
        m.getPassageiros().remove(0);
        m.getPassageiros().remove(0);
        m.getPassageiros().remove(0);
        m.getPassageiros().remove(0); // sobra Astro. Bob em (2,-1)
        s.jogarTurno(m, 1, 0);
        s.jogarTurno(m, 1, 0);
        assertEquals(ResultadoTurno.TODOS_A_BORDO, s.jogarTurno(m, 0, -1));
        assertTrue(m.todosResgatados());
    }

    @Test
    void naFaseDePousoCadaPassoGastaCombustivelEChegarNaBaseVence() {
        Missao m = limpa(Dificuldade.MEDIO, 5);
        PartidaService s = servico(1);
        m.getPassageiros().clear();
        int antes = m.getPontos();
        assertEquals(ResultadoTurno.CONTINUA, s.jogarTurno(m, -1, 0));
        assertEquals(antes - 1, m.getPontos());
        assertEquals(ResultadoTurno.VITORIA, s.jogarTurno(m, 1, 0));
        assertEquals(antes - 2, m.getPontos());
        assertTrue(ResultadoTurno.VITORIA.encerraMissao());
    }

    @Test
    void combustivelAcabandoNaFaseDePousoEncerraAMissao() {
        Missao m = limpa(Dificuldade.DIFICIL, 8); // 15 pontos
        PartidaService s = servico(1);
        m.getPassageiros().clear();
        ResultadoTurno r = ResultadoTurno.CONTINUA;
        s.jogarTurno(m, 1, 0); // (1,0): 14 de combustível
        for (int i = 0; i < 14 && !r.encerraMissao(); i++) {
            r = s.jogarTurno(m, i % 2 == 0 ? 1 : -1, 0); // vai e volta entre x=1 e x=2, sem passar pela base
        }
        assertEquals(ResultadoTurno.SEM_COMBUSTIVEL, r);
        assertTrue(r.encerraMissao());
    }

    @Test
    void colisaoCustaUmaVidaEMandaANaveDeVoltaParaABase() {
        Missao m = limpa(Dificuldade.FACIL, 3);
        m.adicionarAsteroide(new Asteroide(1, 0));
        PartidaService s = servico(1);
        assertEquals(ResultadoTurno.COLISAO, s.jogarTurno(m, 1, 0));
        assertEquals(2, m.getNave().getVidas());
        assertTrue(m.getNave().estaEm(0, 0));
        assertEquals(ResultadoTurno.COLISAO, s.jogarTurno(m, 1, 0));
        assertEquals(ResultadoTurno.NAVE_DESTRUIDA, s.jogarTurno(m, 1, 0));
        assertEquals(0, m.getNave().getVidas());
        assertTrue(ResultadoTurno.NAVE_DESTRUIDA.encerraMissao());
        assertFalse(ResultadoTurno.COLISAO.encerraMissao());
    }

    @Test
    void naveNaoEmbarcaAlemDaCapacidade() {
        Missao m = limpa(Dificuldade.MEDIO, 5);
        for (int i = 0; i < m.getNave().getCapacidade(); i++) {
            assertTrue(m.getNave().embarcar(m.getPassageiros().get(0)));
        }
        assertFalse(m.getNave().embarcar(m.getPassageiros().get(0)));
    }

    // ------------------------------------------------------------ propriedade: toda missão é vencível

    private static final int[][] PASSOS = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

    /** Caminho mais curto de (x,y) até (alvoX,alvoY) sem pisar em asteroides; {@code null} se não houver. */
    private static List<int[]> caminho(Missao m, int x, int y, int alvoX, int alvoY) {
        Set<String> bloqueadas = new HashSet<>();
        for (Asteroide a : m.getAsteroides()) bloqueadas.add(a.getX() + "," + a.getY());
        Deque<int[]> fila = new ArrayDeque<>();
        java.util.Map<String, String> veio = new java.util.HashMap<>();
        fila.add(new int[]{x, y});
        veio.put(x + "," + y, "");
        while (!fila.isEmpty()) {
            int[] c = fila.poll();
            if (c[0] == alvoX && c[1] == alvoY) break;
            for (int[] p : PASSOS) {
                int nx = c[0] + p[0], ny = c[1] + p[1];
                String k = nx + "," + ny;
                if (!m.dentroDoMapa(nx, ny) || bloqueadas.contains(k) || veio.containsKey(k)) continue;
                veio.put(k, c[0] + "," + c[1]);
                fila.add(new int[]{nx, ny});
            }
        }
        String atual = alvoX + "," + alvoY;
        if (!veio.containsKey(atual)) return null;
        List<int[]> passos = new ArrayList<>();
        while (!atual.equals(x + "," + y)) {
            String anterior = veio.get(atual);
            String[] a = atual.split(","), b = anterior.split(",");
            passos.add(0, new int[]{Integer.parseInt(a[0]) - Integer.parseInt(b[0]), Integer.parseInt(a[1]) - Integer.parseInt(b[1])});
            atual = anterior;
        }
        return passos;
    }

    @ParameterizedTest
    @EnumSource(Dificuldade.class)
    void todaMissaoGeradaPodeSerVencidaSemInimigos(Dificuldade d) {
        for (int tamanho : new int[]{3, 4, 6}) {
            for (int semente = 0; semente < 300; semente++) {
                PartidaService s = servico(semente);
                Missao m = s.novaMissao("T", d, tamanho);
                m.getInimigos().clear();
                ResultadoTurno r = ResultadoTurno.CONTINUA;
                while (!m.todosResgatados()) {
                    Passageiro alvo = m.getPassageiros().get(0);
                    List<int[]> rota = caminho(m, m.getNave().getX(), m.getNave().getY(), alvo.getX(), alvo.getY());
                    assertNotNull(rota, "passageiro inalcançável (semente " + semente + ", mapa " + tamanho + ")");
                    for (int[] p : rota) r = s.jogarTurno(m, p[0], p[1]);
                }
                List<int[]> volta = caminho(m, m.getNave().getX(), m.getNave().getY(), 0, 0);
                assertNotNull(volta, "base inalcançável");
                for (int[] p : volta) r = s.jogarTurno(m, p[0], p[1]);
                assertEquals(ResultadoTurno.VITORIA, r, "semente " + semente + ", mapa " + tamanho);
            }
        }
    }

    // ------------------------------------------------------------ ranking

    @Test
    void registrarGuardaOsDadosDaPartidaEOTopVemOrdenado() {
        PartidaService s = servico(1);
        Missao a = limpa(Dificuldade.FACIL, 5);
        Missao b = limpa(Dificuldade.FACIL, 5);
        b.getPassageiros().clear();
        s.registrar(a);
        s.jogarTurno(b, 1, 0);
        b.consumirCombustivel();
        s.registrar(b);
        List<RankingEntry> top = s.top(5);
        assertEquals(2, top.size());
        assertTrue(top.get(0).getPontos() >= top.get(1).getPontos());
        assertEquals("T", top.get(0).getNomeJogador());
        assertEquals("FACIL", top.get(0).getDificuldade());
        assertEquals(1, s.top(1).size());
    }

    @Test
    void bateuRecordeSoQuandoSuperaOMelhorRegistrado() {
        PartidaService s = servico(1);
        Missao m = limpa(Dificuldade.FACIL, 5);
        assertFalse(s.bateuRecorde(m), "sem ranking não há recorde a bater");
        s.registrar(m);
        assertFalse(s.bateuRecorde(m), "empate não bate");

        Missao melhor = limpa(Dificuldade.FACIL, 5);
        melhor.getNave().mover(2, 2);
        assertTrue(melhor.resgatarNaPosicaoDaNave(), "Prof. Silva está em (2,2)");
        assertTrue(s.bateuRecorde(melhor));
    }

    @Test
    void resetarApagaORanking() {
        PartidaService s = servico(1);
        s.registrar(limpa(Dificuldade.FACIL, 5));
        assertTrue(s.resetarRanking());
        assertTrue(s.top(5).isEmpty());
        assertFalse(s.resetarRanking());
    }
}
