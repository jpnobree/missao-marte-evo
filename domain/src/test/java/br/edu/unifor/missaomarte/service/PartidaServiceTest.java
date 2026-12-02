package br.edu.unifor.missaomarte.service;

import br.edu.unifor.missaomarte.model.Asteroide;
import br.edu.unifor.missaomarte.model.Astronauta;
import br.edu.unifor.missaomarte.model.Dificuldade;
import br.edu.unifor.missaomarte.model.Engenheiro;
import br.edu.unifor.missaomarte.model.Professor;
import br.edu.unifor.missaomarte.model.Inimigo;
import br.edu.unifor.missaomarte.model.Missao;
import br.edu.unifor.missaomarte.model.ModoDeJogo;
import br.edu.unifor.missaomarte.model.Nave;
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

    /** Missão sem perigos e com passageiros em lugares conhecidos, para testar movimento, resgate e pouso. */
    private Missao limpa(Dificuldade d, int tamanho) {
        Missao m = servico(1).novaMissao("T", d, tamanho);
        m.getAsteroides().clear();
        m.getInimigos().clear();
        m.getPassageiros().clear();
        m.adicionarPassageiro(new Professor("Prof. Silva", 2, 2));
        m.adicionarPassageiro(new Engenheiro("Eng. Souza", -2, 1));
        m.adicionarPassageiro(new Astronauta("Astro. Yuri", 1, -2));
        m.adicionarPassageiro(new Engenheiro("Eng. Ana", -1, -2));
        m.adicionarPassageiro(new Astronauta("Astro. Bob", 2, -1));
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
    void passageirosNascemEmQualquerParteDoMapa() {
        Set<String> celulas = new HashSet<>();
        for (int semente = 0; semente < 200; semente++) {
            for (Passageiro p : servico(semente).novaMissao("T", Dificuldade.FACIL, 8).getPassageiros()) {
                assertFalse(p.estaEm(0, 0), "passageiro na plataforma");
                celulas.add(p.getX() + "," + p.getY());
            }
        }
        assertTrue(celulas.contains("8,8") || celulas.contains("-8,-8") || celulas.contains("8,-8")
                || celulas.contains("-8,8"), "nenhum passageiro nasceu num canto do mapa 8");
        assertTrue(celulas.size() > 200, "passageiros concentrados em poucas células: " + celulas.size());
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
    void colisaoCustaUmaVidaEEmpurraANaveParaACasaDeOndeVeio() {
        Missao m = limpa(Dificuldade.FACIL, 3);
        m.adicionarAsteroide(new Asteroide(2, 0));
        PartidaService s = servico(1);
        s.jogarTurno(m, 1, 0);
        assertEquals(ResultadoTurno.COLISAO, s.jogarTurno(m, 1, 0));
        assertEquals(2, m.getNave().getVidas());
        assertTrue(m.getNave().estaEm(1, 0), "volta para (1,0), não para a base");
        assertEquals(ResultadoTurno.COLISAO, s.jogarTurno(m, 1, 0));
        assertEquals(ResultadoTurno.NAVE_DESTRUIDA, s.jogarTurno(m, 1, 0));
        assertEquals(0, m.getNave().getVidas());
        assertTrue(ResultadoTurno.NAVE_DESTRUIDA.encerraMissao());
        assertFalse(ResultadoTurno.COLISAO.encerraMissao());
    }

    @Test
    void naveNaoAtravessaOInimigoQuandoPisaNaCasaDele() {
        for (int semente = 0; semente < 100; semente++) {
            Missao m = limpa(Dificuldade.FACIL, 5);
            m.adicionarInimigo(new Inimigo(1, 0)); // patrulha aleatória: quase sempre sai da casa
            assertEquals(ResultadoTurno.COLISAO, servico(semente).jogarTurno(m, 1, 0), "semente " + semente);
        }
    }

    @Test
    void colisaoNaFaseDePousoNaoLevaABaseENemTrava() {
        Missao m = limpa(Dificuldade.MEDIO, 5); // 20 de combustível
        PartidaService s = servico(1);
        m.getPassageiros().clear();
        for (int i = 0; i < 3; i++) s.jogarTurno(m, 1, 0); // (3,0): 17
        m.adicionarAsteroide(new Asteroide(4, 0));
        assertEquals(ResultadoTurno.COLISAO, s.jogarTurno(m, 1, 0)); // gasta só o passo
        assertTrue(m.getNave().estaEm(3, 0));
        assertEquals(16, m.getPontos());
        s.jogarTurno(m, -1, 0);
        s.jogarTurno(m, -1, 0);
        assertEquals(ResultadoTurno.VITORIA, s.jogarTurno(m, -1, 0), "depois de bater dá para voltar e pousar");
    }

    @Test
    void inimigoQueEntraNaCasaDaNaveRecuaENaoBateDeNovo() {
        for (int semente = 0; semente < 200; semente++) {
            Missao m = limpa(Dificuldade.FACIL, 5);
            m.adicionarInimigo(new Inimigo(1, 1));
            PartidaService s = servico(semente);
            for (int turno = 0; turno < 10; turno++) {
                if (s.jogarTurno(m, 0, 0) == ResultadoTurno.COLISAO) {
                    assertTrue(m.getNave().estaEm(0, 0));
                    assertFalse(m.naveColidiu(), "inimigo ficou em cima da nave (semente " + semente + ")");
                }
            }
        }
    }

    // ------------------------------------------------------------ modo Infinito

    /** Vence o setor sem perigos: tira passageiros, inimigos e asteroides e pousa (sai e volta à base). */
    private static Missao vencerSetor(PartidaService s, Missao m) {
        m.getPassageiros().clear();
        m.getInimigos().clear();
        m.getAsteroides().clear();
        s.jogarTurno(m, 1, 0);
        assertEquals(ResultadoTurno.VITORIA, s.jogarTurno(m, -1, 0));
        return s.proximoSetor(m);
    }

    @Test
    void proximoSetorContinuaACampanha() {
        PartidaService s = servico(1);
        Missao m = s.novaMissao("T", Dificuldade.MEDIO, ModoDeJogo.INFINITO, 5);
        m.getNave().perderVida();
        assertEquals(0, m.getPontuacaoFinal(), "nada concluído ainda");
        Missao m2 = vencerSetor(s, m);
        assertEquals(2, m2.getSetor());
        assertEquals(2, m2.getNave().getVidas(), "vidas não são repostas");
        assertTrue(m2.getNave().estaEm(0, 0));
        assertEquals(18, m2.getPontuacaoFinal(), "20 de combustível menos os 2 passos do pouso");
        assertEquals(20, m2.getPontos(), "o combustível recomeça");
        assertEquals(2, m2.getMovimentosTotais());
        assertEquals(5, m2.getPassageiros().size());
        Missao m3 = vencerSetor(s, m2);
        assertEquals(36, m3.getPontuacaoFinal());
    }

    @Test
    void aCadaDoisSetoresADificuldadeSobe() {
        assertEquals(1, PartidaService.nivelDoSetor(1));
        assertEquals(1, PartidaService.nivelDoSetor(2));
        assertEquals(2, PartidaService.nivelDoSetor(3));
        assertEquals(3, PartidaService.nivelDoSetor(5));
        PartidaService s = servico(4);
        Missao m = s.novaMissao("T", Dificuldade.FACIL, ModoDeJogo.INFINITO, 6);
        int[] asteroides = new int[8];
        int[] inimigos = new int[8];
        for (int setor = 1; setor <= 7; setor++) {
            asteroides[setor] = m.getAsteroides().size();
            inimigos[setor] = m.getInimigos().size();
            m = vencerSetor(s, m);
        }
        assertEquals(asteroides[1], asteroides[2], "setores 1 e 2 são do nível 1");
        assertEquals(asteroides[1] + 2, asteroides[3]);
        assertEquals(asteroides[1] + 4, asteroides[5]);
        assertEquals(1, inimigos[4]);
        assertEquals(2, inimigos[5], "nível 3 ganha o segundo inimigo");
        assertEquals(asteroides[1], Dificuldade.FACIL.getQtdAsteroides());
    }

    @Test
    void setoresAvancadosNoMapaMinimoContinuamVenciveis() {
        PartidaService s = servico(7);
        Missao m = s.novaMissao("T", Dificuldade.DIFICIL, ModoDeJogo.INFINITO, PartidaService.TAMANHO_MINIMO);
        for (int setor = 1; setor < 40; setor++) m = vencerSetor(s, m);
        assertEquals(40, m.getSetor());
        for (Passageiro p : m.getPassageiros()) {
            assertNotNull(caminho(m, 0, 0, p.getX(), p.getY()), "passageiro cercado no setor 40");
        }
    }

    @Test
    void soOInfinitoTemSetorSeguinte() {
        PartidaService s = servico(1);
        assertThrows(IllegalStateException.class, () -> s.proximoSetor(s.novaMissao("T", Dificuldade.FACIL, 5)));
    }

    @Test
    void rankingDoInfinitoGuardaOTotalDaCampanha() {
        PartidaService s = servico(1);
        Missao m = vencerSetor(s, s.novaMissao("T", Dificuldade.FACIL, ModoDeJogo.INFINITO, 5));
        s.jogarTurno(m, 1, 0); // anda um pouco no setor 2 antes de cair
        s.registrar(m);
        assertEquals(28, s.top(1).get(0).getPontos());
        assertEquals(3, s.top(1).get(0).getMovimentos());
    }

    @Test
    void inimigoNasceLongeDaBase() {
        for (int semente = 0; semente < 300; semente++) {
            Inimigo i = servico(semente).novaMissao("T", Dificuldade.FACIL, 3).getInimigos().get(0);
            assertTrue(Math.abs(i.getX()) + Math.abs(i.getY()) >= 3, "semente " + semente);
        }
    }

    @Test
    void dificuldadesMaisAltasTemMaisAsteroides() {
        assertTrue(Dificuldade.FACIL.getQtdAsteroides() < Dificuldade.MEDIO.getQtdAsteroides());
        assertTrue(Dificuldade.MEDIO.getQtdAsteroides() < Dificuldade.DIFICIL.getQtdAsteroides());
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
    void rankingERecordeSaoSeparadosPorModoEDificuldade() {
        PartidaService s = servico(1);
        s.registrar(new Missao("Ana", Dificuldade.FACIL, ModoDeJogo.CLASSICO, new Nave("A-1", 5), 5));
        s.registrar(new Missao("Bia", Dificuldade.FACIL, ModoDeJogo.CACADA, new Nave("A-1", 5), 5));
        s.registrar(new Missao("Caio", Dificuldade.DIFICIL, ModoDeJogo.CACADA, new Nave("A-1", 5), 5));

        List<RankingEntry> cacadaFacil = s.top(5, ModoDeJogo.CACADA, Dificuldade.FACIL);
        assertEquals(1, cacadaFacil.size());
        assertEquals("Bia", cacadaFacil.get(0).getNomeJogador());
        assertEquals("CACADA", cacadaFacil.get(0).getModo());
        assertTrue(s.top(5, ModoDeJogo.INFINITO, Dificuldade.FACIL).isEmpty());
        assertEquals(3, s.top(5).size(), "o top sem filtro (console) continua com tudo");

        // registro de outra combinação não conta como recorde a bater
        Missao infinito = new Missao("Davi", Dificuldade.FACIL, ModoDeJogo.INFINITO, new Nave("A-1", 5), 5);
        assertFalse(s.bateuRecorde(infinito), "primeira partida da combinação: não há recorde a bater");
    }

    @Test
    void linhaAntigaSemModoContaComoClassico() {
        RankingEntry e = br.edu.unifor.missaomarte.repository.RankingJson.ler(
                "{\"nome\":\"Ana\",\"pontos\":45,\"dataHora\":\"\",\"passageiros\":5,\"dificuldade\":\"MEDIO\"}");
        assertEquals("CLASSICO", e.getModo());
        RankingEntry volta = br.edu.unifor.missaomarte.repository.RankingJson.ler(
                br.edu.unifor.missaomarte.repository.RankingJson.formatar(
                        new RankingEntry("Bia", 10, "", 5, "FACIL", 1, 2, "INFINITO")));
        assertEquals("INFINITO", volta.getModo());
    }

    @Test
    void resetarApagaORanking() {
        PartidaService s = servico(1);
        s.registrar(limpa(Dificuldade.FACIL, 5));
        assertTrue(s.resetarRanking());
        assertTrue(s.top(5).isEmpty());
        assertFalse(s.resetarRanking());
    }

    // ------------------------------------------------------------ Caçada

    /** Caçada sem asteroides nem passageiros sorteados, com um caçador na posição dada. */
    private Missao cacada(int ix, int iy) {
        Missao m = servico(1).novaMissao("T", Dificuldade.FACIL, ModoDeJogo.CACADA, 5);
        m.getAsteroides().clear();
        m.getInimigos().clear();
        m.getPassageiros().clear();
        m.adicionarInimigo(new Inimigo(ix, iy));
        return m;
    }

    @Test
    void cacadorAndaUmaCasaSemDiagonalACadaDoisTurnos() {
        Missao m = cacada(3, 2);
        m.adicionarPassageiro(new Professor("Prof. Silva", 5, 5));
        PartidaService s = servico(1);
        Inimigo i = m.getInimigos().get(0);
        s.jogarTurno(m, 0, 0);
        assertTrue(i.estaEm(3, 2), "no 1º turno o caçador descansa");
        s.jogarTurno(m, 0, 0);
        assertTrue(i.estaEm(2, 2), "anda só no eixo mais distante, nunca na diagonal");
        s.jogarTurno(m, 0, 0);
        s.jogarTurno(m, 0, 0);
        assertTrue(i.estaEm(1, 2) || i.estaEm(2, 1));
    }

    @Test
    void cacadorQueBateNaNaveEhRepelidoENaoFicaDeGuardaNoTripulante() {
        Missao m = cacada(1, 3);
        m.adicionarPassageiro(new Professor("Prof. Silva", 1, 3));
        m.moverNave(1, 2);
        PartidaService s = servico(1);
        assertEquals(ResultadoTurno.COLISAO, s.jogarTurno(m, 0, 1), "o caçador está em cima do tripulante");
        Inimigo i = m.getInimigos().get(0);
        assertTrue(i.estaEm(-5, -5), "vai para o canto mais longe da nave");
        assertEquals(ResultadoTurno.TODOS_A_BORDO, s.jogarTurno(m, 0, 1), "agora o resgate é possível");
    }
}
