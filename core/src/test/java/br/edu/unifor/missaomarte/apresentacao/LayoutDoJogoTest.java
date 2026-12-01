package br.edu.unifor.missaomarte.apresentacao;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class LayoutDoJogoTest {

    @ParameterizedTest
    @ValueSource(ints = {3, 4, 5, 6, 7, 8})
    void mapaCabeNaAreaReservadaEFicaCentralizado(int tamanho) {
        LayoutDoJogo l = new LayoutDoJogo(tamanho);
        assertTrue(l.celula() <= LayoutDoJogo.CELULA_MAXIMA);
        assertTrue(l.celula() >= 30, "célula legível mesmo no maior mapa");
        assertTrue(l.mapaX() >= 24 && l.mapaX() + l.mapaLado() <= 24 + 672 + 0.01f);
        assertTrue(l.mapaY() >= 24 && l.mapaY() + l.mapaLado() <= 24 + 672 + 0.01f);
        assertTrue(l.mapaX() + l.mapaLado() < l.painel.x, "o mapa não invade o painel");
        assertEquals(l.centroX(0), l.mapaX() + l.mapaLado() / 2f, 0.01f, "a plataforma (0,0) fica no centro");
        assertEquals(l.centroY(0), l.mapaY() + l.mapaLado() / 2f, 0.01f);
    }

    @Test
    void yCrescePraCimaECadaCelulaTemUmCelulaDeLargura() {
        LayoutDoJogo l = new LayoutDoJogo(3);
        assertTrue(l.centroY(1) > l.centroY(0));
        assertTrue(l.centroX(1) > l.centroX(0));
        assertEquals(l.celula(), l.centroX(1) - l.centroX(0), 0.001f);
        assertEquals(l.mapaY() + l.mapaLado() - l.celula() / 2f, l.centroY(3), 0.01f, "y=+3 é a linha de cima");
    }

    @Test
    void botoesDoPainelNaoSeSobrepoemENemSaemDoPainel() {
        LayoutDoJogo l = new LayoutDoJogo(5);
        Retangulo[] bs = {l.botaoCima, l.botaoBaixo, l.botaoEsquerda, l.botaoDireita, l.botaoEsperar};
        for (Retangulo a : bs) {
            assertTrue(a.x >= l.painel.x && a.x + a.largura <= l.painel.x + l.painel.largura, "x dentro do painel");
            assertTrue(a.y >= l.painel.y && a.y + a.altura <= l.painel.y + l.painel.altura, "y dentro do painel");
            assertTrue(a.largura >= 96 && a.altura >= 96, "alvo de toque grande o bastante");
        }
        for (int i = 0; i < bs.length; i++) {
            for (int j = i + 1; j < bs.length; j++) {
                boolean separa = bs[i].x + bs[i].largura <= bs[j].x || bs[j].x + bs[j].largura <= bs[i].x
                        || bs[i].y + bs[i].altura <= bs[j].y || bs[j].y + bs[j].altura <= bs[i].y;
                assertTrue(separa, "botões " + i + " e " + j + " se sobrepõem");
            }
        }
    }

    @Test
    void toqueNoDpadViraComando() {
        LayoutDoJogo l = new LayoutDoJogo(5);
        assertEquals(Optional.of(Comando.CIMA), l.comandoDoPainel(l.botaoCima.centroX(), l.botaoCima.centroY()));
        assertEquals(Optional.of(Comando.BAIXO), l.comandoDoPainel(l.botaoBaixo.centroX(), l.botaoBaixo.centroY()));
        assertEquals(Optional.of(Comando.ESQUERDA), l.comandoDoPainel(l.botaoEsquerda.centroX(), l.botaoEsquerda.centroY()));
        assertEquals(Optional.of(Comando.DIREITA), l.comandoDoPainel(l.botaoDireita.centroX(), l.botaoDireita.centroY()));
        assertEquals(Optional.of(Comando.ESPERAR), l.comandoDoPainel(l.botaoEsperar.centroX(), l.botaoEsperar.centroY()));
        assertEquals(Optional.empty(), l.comandoDoPainel(10, 10));
    }

    @Test
    void toqueNoMapaAndaNaDirecaoDoPontoTocado() {
        LayoutDoJogo l = new LayoutDoJogo(5);
        int nx = 1, ny = -2;
        assertEquals(Optional.of(Comando.DIREITA), l.comandoDoToqueNoMapa(l.centroX(4), l.centroY(-2), nx, ny));
        assertEquals(Optional.of(Comando.ESQUERDA), l.comandoDoToqueNoMapa(l.centroX(-3), l.centroY(-2), nx, ny));
        assertEquals(Optional.of(Comando.CIMA), l.comandoDoToqueNoMapa(l.centroX(1), l.centroY(3), nx, ny));
        assertEquals(Optional.of(Comando.BAIXO), l.comandoDoToqueNoMapa(l.centroX(1), l.centroY(-5), nx, ny));
        assertEquals(Optional.of(Comando.ESPERAR), l.comandoDoToqueNoMapa(l.centroX(1), l.centroY(-2), nx, ny));
        assertEquals(Optional.of(Comando.DIREITA), l.comandoDoToqueNoMapa(l.centroX(3), l.centroY(-1), nx, ny), "eixo x domina");
    }

    @Test
    void toqueForaDoMapaNaoFazNada() {
        LayoutDoJogo l = new LayoutDoJogo(3);
        assertEquals(Optional.empty(), l.comandoDoToqueNoMapa(l.mapaX() - 1, l.mapaY() + 10, 0, 0));
        assertEquals(Optional.empty(), l.comandoDoToqueNoMapa(l.mapaX() + l.mapaLado() + 1, l.mapaY() + 10, 0, 0));
        assertEquals(Optional.empty(), l.comandoDoToqueNoMapa(900, 300, 0, 0), "painel não é mapa");
    }

    @Test
    void comandoTemDeslocamentoComYParaCima() {
        assertEquals(1, Comando.CIMA.dy());
        assertEquals(-1, Comando.BAIXO.dy());
        assertEquals(-1, Comando.ESQUERDA.dx());
        assertEquals(1, Comando.DIREITA.dx());
        assertEquals(0, Comando.ESPERAR.dx() + Comando.ESPERAR.dy());
    }

    @Test
    void layoutInvalidoEhRejeitado() {
        assertThrows(IllegalArgumentException.class, () -> new LayoutDoJogo(0));
    }
}
