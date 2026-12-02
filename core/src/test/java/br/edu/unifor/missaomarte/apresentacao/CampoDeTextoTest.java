package br.edu.unifor.missaomarte.apresentacao;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CampoDeTextoTest {

    @Test
    void usuarioSoAceitaOsCaracteresDoServidorEAteOMaximo() {
        CampoDeTexto c = new CampoDeTexto(12, CampoDeTexto.USUARIO, false);
        c.definir("ana silva!_01-xyzwkq");
        assertEquals("anasilva_01-", c.texto(), "espaço e ! são recusados; corta em 12");
        assertEquals(c.texto(), c.exibicao());
    }

    @Test
    void senhaNuncaApareceNaTela() {
        CampoDeTexto c = new CampoDeTexto(64, null, true);
        c.definir("abc123");
        assertEquals("abc123", c.texto());
        assertEquals("******", c.exibicao());
        c.apagarUltimo();
        assertEquals("*****", c.exibicao());
    }

    @Test
    void controleEEspacoSaoIgnoradosEApagarNoVazioNaoQuebra() {
        CampoDeTexto c = new CampoDeTexto(80, null, false);
        c.digitar('\n');
        c.digitar('\b');
        c.digitar(' ');
        assertTrue(c.vazio());
        c.apagarUltimo();
        c.definir("http://10.0.2.2:8080");
        assertEquals("http://10.0.2.2:8080", c.texto());
    }
}
