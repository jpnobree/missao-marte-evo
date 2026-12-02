package br.edu.unifor.missaomarte.gdx;

import br.edu.unifor.missaomarte.apresentacao.LayoutDoJogo;
import br.edu.unifor.missaomarte.apresentacao.Retangulo;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;

import java.util.Random;

/**
 * Base das telas: mundo virtual de 1280x720, fundo de espaço com nebulosa e estrelas em parallax, e os
 * componentes visuais comuns (painéis de canto chanfrado, brilhos e sprites girados).
 */
abstract class TelaBase extends ScreenAdapter {
    private static final int QTD_ESTRELAS = 80;

    private static final float[] ESTRELA_X = new float[QTD_ESTRELAS];
    private static final float[] ESTRELA_Y = new float[QTD_ESTRELAS];
    private static final float[] ESTRELA_VEL = new float[QTD_ESTRELAS];
    private static final float[] ESTRELA_TAM = new float[QTD_ESTRELAS];
    private static final float[] ESTRELA_BRILHO = new float[QTD_ESTRELAS];
    private static boolean universoInicializado = false;
    private static float relogioUniverso = 0f;

    protected final MissaoMarteGame game;
    protected final FitViewport viewport = new FitViewport(LayoutDoJogo.LARGURA, LayoutDoJogo.ALTURA);
    private final Vector2 toque = new Vector2();
    private final Color tmp = new Color();

    TelaBase(MissaoMarteGame game) {
        this.game = game;
        inicializarUniverso();
    }

    private static void inicializarUniverso() {
        if (universoInicializado) return;
        universoInicializado = true;
        Random rnd = new Random(42);
        for (int i = 0; i < QTD_ESTRELAS; i++) {
            int camada = i % 3; // 0 = longe/lenta, 1 = média, 2 = perto/rápida
            ESTRELA_X[i] = rnd.nextFloat() * LayoutDoJogo.LARGURA;
            ESTRELA_Y[i] = rnd.nextFloat() * LayoutDoJogo.ALTURA;
            ESTRELA_VEL[i] = 6f + camada * 10f + rnd.nextFloat() * 4f;
            ESTRELA_TAM[i] = 1.5f + camada * 0.8f;
            ESTRELA_BRILHO[i] = 0.35f + camada * 0.25f;
        }
    }

    @Override
    public void resize(int largura, int altura) {
        viewport.update(largura, altura, true);
    }

    @Override
    public void hide() {
        Gdx.input.setInputProcessor(null);
    }

    protected Vector2 paraMundo(int telaX, int telaY) {
        toque.set(telaX, telaY);
        return viewport.unproject(toque);
    }

    protected void iniciarQuadro() {
        float dt = Math.min(Gdx.graphics.getDeltaTime(), 0.1f);
        atualizarUniverso(dt);
        ScreenUtils.clear(0.02f, 0.03f, 0.08f, 1f);
        viewport.apply();
        game.batch().setProjectionMatrix(viewport.getCamera().combined);
        game.formas().setProjectionMatrix(viewport.getCamera().combined);
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
    }

    private static void atualizarUniverso(float dt) {
        relogioUniverso += dt;
        for (int i = 0; i < QTD_ESTRELAS; i++) {
            ESTRELA_X[i] -= ESTRELA_VEL[i] * dt;
            if (ESTRELA_X[i] < -4f) {
                ESTRELA_X[i] = LayoutDoJogo.LARGURA + 4f;
                ESTRELA_Y[i] = (ESTRELA_Y[i] + 263f) % LayoutDoJogo.ALTURA;
            }
        }
    }

    /** Desenha o espaço (deve ser chamado dentro de {@code batch.begin()}; deixa o batch aberto). */
    protected void desenharFundo() {
        SpriteBatch b = game.batch();
        b.setColor(Color.WHITE);
        b.draw(game.recursos().imagem("fundo"), 0, 0, LayoutDoJogo.LARGURA, LayoutDoJogo.ALTURA);
        Texture luz = game.recursos().imagem("brilho");
        b.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE);
        for (int i = 0; i < QTD_ESTRELAS; i++) {
            float pisca = 0.75f + 0.25f * (float) Math.sin(relogioUniverso * 2.5f + i * 1.7f);
            float a = ESTRELA_BRILHO[i] * pisca;
            if (i % 7 == 0) b.setColor(1f, 0.9f, 0.7f, a);
            else if (i % 5 == 0) b.setColor(0.7f, 0.85f, 1f, a);
            else b.setColor(1f, 1f, 1f, a);
            float t = ESTRELA_TAM[i] * 3f;
            b.draw(luz, ESTRELA_X[i] - t / 2f, ESTRELA_Y[i] - t / 2f, t, t);
        }
        b.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        b.setColor(Color.WHITE);
    }

    /** Abre o ShapeRenderer com transparência ligada ({@code batch.end()} desliga o blending do OpenGL). */
    protected ShapeRenderer abrirFormas() {
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        game.formas().begin(ShapeRenderer.ShapeType.Filled);
        return game.formas();
    }

    /** Mancha de luz aditiva (dentro de {@code batch.begin()}). */
    protected void brilho(float cx, float cy, float tamanho, float r, float g, float bl, float alfa) {
        SpriteBatch b = game.batch();
        b.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE);
        b.setColor(r, g, bl, alfa);
        b.draw(game.recursos().imagem("brilho"), cx - tamanho / 2f, cy - tamanho / 2f, tamanho, tamanho);
        b.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        b.setColor(Color.WHITE);
    }

    /** Sprite quadrado centrado em (cx,cy), girado {@code graus} no sentido anti-horário. */
    protected void sprite(Texture t, float cx, float cy, float lado, float graus) {
        game.batch().draw(t, cx - lado / 2f, cy - lado / 2f, lado / 2f, lado / 2f, lado, lado, 1f, 1f, graus,
                0, 0, t.getWidth(), t.getHeight(), false, false);
    }

    /**
     * Painel/botão sci-fi: fundo translúcido com cantos chanfrados, contorno fino e cantos acesos na cor da borda.
     * Deve ser chamado dentro de {@code formas.begin(Filled)}.
     */
    protected void caixa(Retangulo r, Color fundo, Color borda) {
        ShapeRenderer f = game.formas();
        float c = Math.min(14f, Math.min(r.largura, r.altura) * 0.28f);
        float x0 = r.x, y0 = r.y, x1 = r.x + r.largura, y1 = r.y + r.altura;
        // contorno do polígono: chanfro no canto superior esquerdo e no inferior direito
        float[] v = {x0, y0, x1 - c, y0, x1, y0 + c, x1, y1, x0 + c, y1, x0, y1 - c};
        float cx = r.centroX(), cy = r.centroY();

        f.setColor(fundo);
        for (int i = 0; i < v.length; i += 2) {
            int j = (i + 2) % v.length;
            f.triangle(cx, cy, v[i], v[i + 1], v[j], v[j + 1]);
        }
        f.setColor(tmp.set(borda.r, borda.g, borda.b, 0.5f * borda.a));
        for (int i = 0; i < v.length; i += 2) {
            int j = (i + 2) % v.length;
            f.rectLine(v[i], v[i + 1], v[j], v[j + 1], 1.5f);
        }
        // cantos acesos
        f.setColor(borda);
        float l = Math.min(22f, r.largura / 4f);
        f.rectLine(x1 - l, y1 - 1f, x1, y1 - 1f, 3f);
        f.rectLine(x1 - 1f, y1, x1 - 1f, y1 - l, 3f);
        f.rectLine(x0, y0 + 1f, x0 + l, y0 + 1f, 3f);
        f.rectLine(x0 + 1f, y0, x0 + 1f, y0 + l, 3f);
        f.rectLine(x0, y1 - c, x0 + c, y1, 3f);
        f.rectLine(x1 - c, y0, x1, y0 + c, 3f);
    }
}
