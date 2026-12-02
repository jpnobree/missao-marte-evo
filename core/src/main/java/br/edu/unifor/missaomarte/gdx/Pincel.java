package br.edu.unifor.missaomarte.gdx;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Align;

/** Desenha texto suavizado com uma sombra discreta. */
final class Pincel {
    private final SpriteBatch batch;
    private final BitmapFont fonte;
    private final GlyphLayout layout = new GlyphLayout();
    private final Color sombra = new Color(0.01f, 0.02f, 0.06f, 0.7f);

    private final float fator;

    /** {@code fator} converte a escala pedida pelas telas no tamanho real da fonte gerada. */
    Pincel(SpriteBatch batch, BitmapFont fonte, float fator) {
        this.batch = batch;
        this.fonte = fonte;
        this.fator = fator;
        this.fonte.setUseIntegerPositions(false);
    }

    void esquerda(String texto, float x, float topo, float escala, Color cor) {
        desenharComSombra(texto, x, topo, escala, cor);
    }

    void direita(String texto, float xDireita, float topo, float escala, Color cor) {
        preparar(texto, escala, cor);
        desenharComSombra(texto, xDireita - layout.width, topo, escala, cor);
    }

    void centro(String texto, float cx, float cy, float escala, Color cor) {
        preparar(texto, escala, cor);
        desenharComSombra(texto, cx - layout.width / 2f, cy + layout.height / 2f, escala, cor);
    }

    /** Alinhado à esquerda e centralizado na vertical em {@code cy}; devolve a largura desenhada. */
    float esquerdaNoMeio(String texto, float x, float cy, float escala, Color cor) {
        preparar(texto, escala, cor);
        float largura = layout.width;
        desenharComSombra(texto, x, cy + layout.height / 2f, escala, cor);
        return largura;
    }

    void quebrado(String texto, float x, float topo, float largura, float escala, Color cor) {
        fonte.getData().setScale(escala * fator);
        layout.setText(fonte, texto, sombra, largura, Align.left, true);
        fonte.draw(batch, layout, x + 1f, topo - 1f);
        layout.setText(fonte, texto, cor, largura, Align.left, true);
        fonte.draw(batch, layout, x, topo);
    }

    /** Texto com quebra de linha centralizado na vertical em {@code cy}. */
    void quebradoNoMeio(String texto, float x, float cy, float largura, float escala, Color cor) {
        fonte.getData().setScale(escala * fator);
        layout.setText(fonte, texto, cor, largura, Align.left, true);
        quebrado(texto, x, cy + layout.height / 2f, largura, escala, cor);
    }

    float larguraDe(String texto, float escala) {
        fonte.getData().setScale(escala * fator);
        layout.setText(fonte, texto);
        return layout.width;
    }

    private void desenharComSombra(String texto, float x, float y, float escala, Color cor) {
        float off = Math.max(1.5f, 1.5f * escala);
        preparar(texto, escala, sombra);
        fonte.draw(batch, layout, x + off, y - off);
        preparar(texto, escala, cor);
        fonte.draw(batch, layout, x, y);
    }

    private void preparar(String texto, float escala, Color cor) {
        fonte.getData().setScale(escala * fator);
        fonte.setColor(cor);
        layout.setText(fonte, texto);
    }
}