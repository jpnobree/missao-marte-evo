package br.edu.unifor.missaomarte.model;

import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class InimigoETipoTest {

    @Test
    void inimigoAleatorioNuncaPassaDoLimite() {
        Inimigo i = new Inimigo(3, -1);
        Random r = new Random(5);
        for (int n = 0; n < 5000; n++) {
            i.moverAleatorio(r, 3);
            assertTrue(Math.abs(i.getX()) <= 3 && Math.abs(i.getY()) <= 3);
        }
    }

    @Test
    void pontuacaoPorTipoDePassageiro() {
        Passageiro[] todos = {new Professor("p", 0, 0), new Engenheiro("e", 0, 0), new Astronauta("a", 0, 0)};
        int[] esperado = {10, 15, 20};
        for (int k = 0; k < todos.length; k++) assertEquals(esperado[k], todos[k].getPontuacao());
    }

    @Test
    void posicionavelCompara() {
        Asteroide a = new Asteroide(2, 3);
        assertTrue(a.estaEm(2, 3));
        assertFalse(a.estaEm(3, 2));
        assertTrue(a.mesmaPosicao(new Professor("p", 2, 3)));
    }

    @Test
    void naveVoltaParaABaseEPerdeVidasSemFicarNegativa() {
        Nave n = new Nave("A", 5);
        n.mover(2, 2);
        n.voltarParaBase();
        assertTrue(n.estaEm(0, 0));
        for (int k = 0; k < 6; k++) n.perderVida();
        assertEquals(0, n.getVidas());
    }

    @Test
    void dificuldadesTemOsParametrosDoJogo() {
        assertEquals(5, Dificuldade.FACIL.getQtdAsteroides());
        assertEquals(3, Dificuldade.MEDIO.getQtdAsteroides());
        assertEquals(6, Dificuldade.DIFICIL.getQtdAsteroides());
        assertEquals(30, Dificuldade.FACIL.getPontosIniciais());
        assertEquals(15, Dificuldade.DIFICIL.getPontosIniciais());
    }
}
