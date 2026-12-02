package br.edu.unifor.missaomarte.apresentacao;

import br.edu.unifor.missaomarte.model.Asteroide;
import br.edu.unifor.missaomarte.model.Astronauta;
import br.edu.unifor.missaomarte.model.Dificuldade;
import br.edu.unifor.missaomarte.model.Engenheiro;
import br.edu.unifor.missaomarte.model.Missao;
import br.edu.unifor.missaomarte.model.Professor;
import br.edu.unifor.missaomarte.model.RankingEntry;
import br.edu.unifor.missaomarte.repository.RankingRepository;
import br.edu.unifor.missaomarte.service.PartidaService;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class SessaoDeJogoTest {

    static class Memoria implements RankingRepository {
        final List<RankingEntry> dados = new ArrayList<>();
        boolean falhar;
        public void salvar(RankingEntry e) {
            if (falhar) throw new IllegalStateException("disco cheio");
            dados.add(e);
            Collections.sort(dados);
        }
        public List<RankingEntry> listarOrdenado() { return new ArrayList<>(dados); }
        public boolean resetar() { dados.clear(); return true; }
    }

    private final Memoria ranking = new Memoria();

    private SessaoDeJogo sessaoSemPerigos(Dificuldade d) {
        ConfiguracaoDePartida cfg = new ConfiguracaoDePartida();
        cfg.dificuldade(d);
        cfg.definirPiloto("Ana");
        SessaoDeJogo s = new SessaoDeJogo(new PartidaService(ranking, new Random(1)), cfg);
        s.missao().getAsteroides().clear();
        s.missao().getInimigos().clear();
        // passageiros em lugares conhecidos (no jogo eles são sorteados)
        s.missao().getPassageiros().clear();
        s.missao().adicionarPassageiro(new Professor("Prof. Silva", 2, 2));
        s.missao().adicionarPassageiro(new Engenheiro("Eng. Souza", -2, 1));
        s.missao().adicionarPassageiro(new Astronauta("Astro. Yuri", 1, -2));
        s.missao().adicionarPassageiro(new Engenheiro("Eng. Ana", -1, -2));
        s.missao().adicionarPassageiro(new Astronauta("Astro. Bob", 2, -1));
        return s;
    }

    @Test
    void oModoEscolhidoNoMenuChegaNaPartida() {
        ConfiguracaoDePartida cfg = new ConfiguracaoDePartida();
        cfg.modo(br.edu.unifor.missaomarte.model.ModoDeJogo.CACADA);
        SessaoDeJogo s = new SessaoDeJogo(new PartidaService(ranking, new Random(1)), cfg);
        assertEquals(br.edu.unifor.missaomarte.model.ModoDeJogo.CACADA, s.missao().getModo());
    }

    private static final Comando[] ROTEIRO_COMPLETO = {
            Comando.DIREITA, Comando.DIREITA, Comando.CIMA, Comando.CIMA,
            Comando.BAIXO, Comando.BAIXO, Comando.BAIXO, Comando.BAIXO,
            Comando.ESQUERDA, Comando.ESQUERDA, Comando.ESQUERDA, Comando.ESQUERDA,
            Comando.CIMA, Comando.CIMA, Comando.CIMA, Comando.DIREITA, Comando.DIREITA, Comando.BAIXO};

    @Test
    void passoLivreTocaEfeitoDePassoEEsperarNaoToca() {
        SessaoDeJogo s = sessaoSemPerigos(Dificuldade.MEDIO);
        assertEquals(Efeito.PASSO, s.executar(Comando.DIREITA).efeito());
        assertEquals(Efeito.NENHUM, s.executar(Comando.ESPERAR).efeito());
    }

    @Test
    void bordaDoMapaNaoDisparaEfeitoDePasso() {
        SessaoDeJogo s = sessaoSemPerigos(Dificuldade.MEDIO);
        for (int i = 0; i < 5; i++) s.executar(Comando.CIMA);
        assertEquals(Efeito.PASSO, s.executar(Comando.ESQUERDA).efeito());
        for (int i = 0; i < 6; i++) s.executar(Comando.CIMA);
        assertTrue(s.missao().dentroDoMapa(s.missao().getNave().getX(), s.missao().getNave().getY()));
        assertEquals(Efeito.NENHUM, s.executar(Comando.CIMA).efeito());
    }

    @Test
    void partidaCompletaVenceRegistraNoRankingEBloqueiaNovosComandos() {
        SessaoDeJogo s = sessaoSemPerigos(Dificuldade.FACIL);
        Apresentacao ultima = Apresentacao.NADA;
        boolean viuTodosABordo = false;
        for (Comando c : ROTEIRO_COMPLETO) {
            ultima = s.executar(c);
            viuTodosABordo |= ultima.efeito() == Efeito.TODOS_A_BORDO;
        }
        assertTrue(viuTodosABordo);
        assertEquals(Efeito.VITORIA, ultima.efeito());
        assertTrue(s.encerrada());
        assertTrue(s.venceu());
        assertEquals(1, ranking.dados.size());
        assertEquals("Ana", ranking.dados.get(0).getNomeJogador());
        assertEquals("", s.avisoDoRanking());
        assertEquals(Efeito.NENHUM, s.executar(Comando.CIMA).efeito(), "depois do fim, comandos são ignorados");
        assertEquals(1, ranking.dados.size(), "não registra duas vezes");
    }

    @Test
    void falhaAoGravarORankingViraAvisoMasAVitoriaContinua() {
        ranking.falhar = true;
        SessaoDeJogo s = sessaoSemPerigos(Dificuldade.FACIL);
        for (Comando c : ROTEIRO_COMPLETO) s.executar(c);
        assertTrue(s.venceu());
        assertTrue(s.avisoDoRanking().contains("disco cheio"));
    }

    @Test
    void recordeSoQuandoSuperaORegistroAnterior() {
        SessaoDeJogo primeira = sessaoSemPerigos(Dificuldade.FACIL);
        for (Comando c : ROTEIRO_COMPLETO) primeira.executar(c);
        assertFalse(primeira.bateuRecorde(), "sem registro anterior não há recorde a bater");

        SessaoDeJogo segunda = sessaoSemPerigos(Dificuldade.FACIL);
        for (Comando c : ROTEIRO_COMPLETO) segunda.executar(c);
        assertFalse(segunda.bateuRecorde(), "pontuação igual não bate");

        SessaoDeJogo terceira = sessaoSemPerigos(Dificuldade.FACIL);
        ranking.dados.clear();
        ranking.salvar(new RankingEntry("X", 1, "", 1, "FACIL", 1, 1));
        for (Comando c : ROTEIRO_COMPLETO) terceira.executar(c);
        assertTrue(terceira.bateuRecorde());
    }

    @Test
    void noInfinitoPousarAbreOProximoSetorEQuedaRegistraACampanha() {
        ConfiguracaoDePartida cfg = new ConfiguracaoDePartida();
        cfg.modo(br.edu.unifor.missaomarte.model.ModoDeJogo.INFINITO);
        cfg.dificuldade(Dificuldade.FACIL);
        SessaoDeJogo s = new SessaoDeJogo(new PartidaService(ranking, new Random(1)), cfg);
        Missao setor1 = s.missao();
        setor1.getPassageiros().clear();
        setor1.getInimigos().clear();
        setor1.getAsteroides().clear();
        s.executar(Comando.DIREITA);
        Apresentacao a = s.executar(Comando.ESQUERDA);
        assertEquals(Efeito.VITORIA, a.efeito());
        assertTrue(a.mensagem().contains("Setor 2"), a.mensagem());
        assertFalse(s.encerrada(), "a campanha continua");
        assertNotSame(setor1, s.missao());
        assertTrue(ranking.dados.isEmpty(), "só registra no fim da campanha");

        Missao setor2 = s.missao();
        setor2.getInimigos().clear();
        setor2.getAsteroides().clear();
        setor2.getPassageiros().clear();
        setor2.adicionarAsteroide(new Asteroide(1, 0));
        for (int i = 0; i < 3; i++) s.executar(Comando.DIREITA);
        assertTrue(s.encerrada());
        assertFalse(s.venceu());
        assertTrue(s.registrada());
        assertEquals(28, ranking.dados.get(0).getPontos(), "30 do Fácil menos os 2 passos do setor 1");
    }

    @Test
    void colisaoDisparaEfeitoEVoltaANaveParaABase() {
        SessaoDeJogo s = sessaoSemPerigos(Dificuldade.FACIL);
        s.missao().adicionarAsteroide(new Asteroide(1, 0));
        Apresentacao a = s.executar(Comando.DIREITA);
        assertEquals(Efeito.COLISAO, a.efeito());
        assertTrue(a.mensagem().contains("2"));
        assertTrue(s.missao().getNave().estaEm(0, 0));
        assertFalse(s.encerrada());
    }

    @Test
    void tresColisoesEncerramComDerrota() {
        SessaoDeJogo s = sessaoSemPerigos(Dificuldade.FACIL);
        s.missao().adicionarAsteroide(new Asteroide(1, 0));
        s.executar(Comando.DIREITA);
        s.executar(Comando.DIREITA);
        assertEquals(Efeito.DERROTA, s.executar(Comando.DIREITA).efeito());
        assertTrue(s.encerrada());
        assertFalse(s.venceu());
        assertTrue(ranking.dados.isEmpty(), "derrota não vai ao ranking");
    }

    @Test
    void resgateMostraNomeEPontos() {
        SessaoDeJogo s = sessaoSemPerigos(Dificuldade.MEDIO);
        Apresentacao ultima = Apresentacao.NADA;
        for (Comando c : new Comando[]{Comando.DIREITA, Comando.DIREITA, Comando.CIMA, Comando.CIMA}) ultima = s.executar(c);
        assertEquals(Efeito.RESGATE, ultima.efeito());
        assertEquals("Resgatou Prof. Silva!  +10 pts", ultima.mensagem());
    }

    @Test
    void tempoParaDeContarQuandoAMissaoTermina() throws InterruptedException {
        SessaoDeJogo s = sessaoSemPerigos(Dificuldade.FACIL);
        s.missao().getPassageiros().clear();           // vai direto para a fase de pouso, em que andar gasta combustível
        Comando[] vaiEVolta = {Comando.DIREITA, Comando.DIREITA, Comando.ESQUERDA};   // nunca volta a (0,0) com sobra de passo
        for (int i = 0; !s.encerrada() && i < 500; i++) s.executar(vaiEVolta[i % 3]);
        assertTrue(s.encerrada());
        long fim = s.duracaoSegundos();
        Thread.sleep(1100);
        assertEquals(fim, s.duracaoSegundos(), "o tempo não anda depois do fim");
    }
}
