package br.edu.unifor.missaomarte.gdx;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Align;

/** Desenha texto pixelado nítido com sombra 8-bit. */
final class Pincel {
    private final SpriteBatch batch;
    private final BitmapFont fonte;
    private final GlyphLayout layout = new GlyphLayout();
    private final Color sombra = new Color(0.03f, 0.04f, 0.09f, 0.9f);

    Pincel(SpriteBatch batch, BitmapFont fonte) {
        this.batch = batch;
        this.fonte = fonte;
        this.fonte.getRegion().getTexture().setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        this.fonte.setUseIntegerPositions(true);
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

    void quebrado(String texto, float x, float topo, float largura, float escala, Color cor) {
        fonte.getData().setScale(escala);
        layout.setText(fonte, texto, sombra, largura, Align.left, true);
        fonte.draw(batch, layout, x + 2f, topo - 2f);
        layout.setText(fonte, texto, cor, largura, Align.left, true);
        fonte.draw(batch, layout, x, topo);
    }

    float larguraDe(String texto, float escala) {
        fonte.getData().setScale(escala);
        layout.setText(fonte, texto);
        return layout.width;
    }

    private void desenharComSombra(String texto, float x, float y, float escala, Color cor) {
        float off = Math.max(2f, 2f * escala);
        preparar(texto, escala, sombra);
        fonte.draw(batch, layout, x + off, y - off);
        preparar(texto, escala, cor);
        fonte.draw(batch, layout, x, y);
    }

    private void preparar(String texto, float escala, Color cor) {
        fonte.getData().setScale(escala);
        fonte.setColor(cor);
        layout.setText(fonte, texto);
    }
}