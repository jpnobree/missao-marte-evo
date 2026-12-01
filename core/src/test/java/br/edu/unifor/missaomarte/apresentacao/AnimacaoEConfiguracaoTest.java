package br.edu.unifor.missaomarte.apresentacao;

import br.edu.unifor.missaomarte.model.Dificuldade;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AnimacaoEConfiguracaoTest {

    @Test
    void animadorAndaEmVelocidadeConstanteESeNaoPassaDoAlvo() {
        AnimadorDePosicao a = new AnimadorDePosicao(0, 0, 100);
        a.irPara(100, 0);
        a.atualizar(0.5f);
        assertEquals(50f, a.x(), 0.001f);
        assertFalse(a.chegou());
        a.atualizar(5f);
        assertEquals(100f, a.x(), 0.001f);
        assertTrue(a.chegou());
    }

    @Test
    void animadorAndaEmDiagonalSemPassarDoAlvo() {
        AnimadorDePosicao a = new AnimadorDePosicao(0, 0, 100);
        a.irPara(30, 40);
        a.atualizar(0.25f);
        assertEquals(15f, a.x(), 0.01f);
        assertEquals(20f, a.y(), 0.01f);
        a.atualizar(10f);
        assertTrue(a.chegou());
    }

    @Test
    void teleportarVaiDiretoAoDestino() {
        AnimadorDePosicao a = new AnimadorDePosicao(0, 0, 10);
        a.teleportar(7, 9);
        assertTrue(a.chegou());
        assertEquals(7f, a.x());
        assertEquals(9f, a.y());
    }

    @Test
    void flashComecaForteESomeComOTempo() {
        FlashDeColisao f = new FlashDeColisao(0.5f);
        assertFalse(f.ativo());
        f.disparar();
        assertEquals(1f, f.alfa(), 0.001f);
        f.atualizar(0.25f);
        assertEquals(0.5f, f.alfa(), 0.001f);
        f.atualizar(1f);
        assertEquals(0f, f.alfa(), 0.001f);
        assertFalse(f.ativo());
    }

    @Test
    void nomeDoPilotoAceitaSoImprimiveisELimitaOTamanho() {
        ConfiguracaoDePartida c = new ConfiguracaoDePartida();
        assertEquals("Piloto", c.pilotoOuPadrao());
        c.digitar('A');
        c.digitar('\n');
        c.digitar('\b');
        c.digitar('é');
        assertEquals("Aé", c.piloto());
        for (int i = 0; i < 30; i++) c.digitar('x');
        assertEquals(ConfiguracaoDePartida.NOME_MAX, c.piloto().length());
        c.apagarUltimo();
        assertEquals(ConfiguracaoDePartida.NOME_MAX - 1, c.piloto().length());
    }

    @Test
    void nomeSoComEspacosViraPilotoPadraoEDefinirSubstitui() {
        ConfiguracaoDePartida c = new ConfiguracaoDePartida();
        c.definirPiloto("   ");
        assertEquals("Piloto", c.pilotoOuPadrao());
        c.definirPiloto("Maria Clara dos Santos Lima");
        assertEquals(ConfiguracaoDePartida.NOME_MAX, c.piloto().length());
        c.definirPiloto(null);
        assertEquals("", c.piloto());
        c.apagarUltimo();
        assertEquals("", c.piloto());
    }

    @Test
    void tamanhoDoMapaFicaEntreOsLimitesDaTela() {
        ConfiguracaoDePartida c = new ConfiguracaoDePartida();
        for (int i = 0; i < 20; i++) c.aumentarTamanho();
        assertEquals(ConfiguracaoDePartida.TAMANHO_MAX, c.tamanho());
        for (int i = 0; i < 20; i++) c.diminuirTamanho();
        assertEquals(ConfiguracaoDePartida.TAMANHO_MIN, c.tamanho());
        assertEquals(Dificuldade.MEDIO, c.dificuldade());
    }
}
