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
 * Base das telas: mundo virtual de 1280x720, fundo espacial 8-bit animado (estrelas em parallax e
 * asteroides à deriva) e componentes de interface com borda estilo arcade.
 */
abstract class TelaBase extends ScreenAdapter {
    private static final int QTD_ESTRELAS = 95;
    private static final int QTD_ASTEROIDES_FUNDO = 4;

    private static final float[] ESTRELA_X = new float[QTD_ESTRELAS];
    private static final float[] ESTRELA_Y = new float[QTD_ESTRELAS];
    private static final float[] ESTRELA_VEL = new float[QTD_ESTRELAS];
    private static final int[] ESTRELA_TAM = new int[QTD_ESTRELAS];
    private static final float[] ESTRELA_BRILHO = new float[QTD_ESTRELAS];

    private static final float[] AST_X = new float[QTD_ASTEROIDES_FUNDO];
    private static final float[] AST_Y = new float[QTD_ASTEROIDES_FUNDO];
    private static final float[] AST_VX = new float[QTD_ASTEROIDES_FUNDO];
    private static final float[] AST_VY = new float[QTD_ASTEROIDES_FUNDO];
    private static final float[] AST_TAM = new float[QTD_ASTEROIDES_FUNDO];
    private static final float[] AST_ANG = new float[QTD_ASTEROIDES_FUNDO];
    private static boolean universoInicializado = false;
    private static float relogioUniverso = 0f;

    protected final MissaoMarteGame game;
    protected final FitViewport viewport = new FitViewport(LayoutDoJogo.LARGURA, LayoutDoJogo.ALTURA);
    private final Vector2 toque = new Vector2();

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
            ESTRELA_VEL[i] = 18f + camada * 26f + rnd.nextFloat() * 10f;
            ESTRELA_TAM[i] = (camada == 2) ? 4 : (camada == 1 ? 3 : 2);
            ESTRELA_BRILHO[i] = 0.45f + camada * 0.25f;
        }
        for (int i = 0; i < QTD_ASTEROIDES_FUNDO; i++) {
            AST_X[i] = rnd.nextFloat() * LayoutDoJogo.LARGURA;
            AST_Y[i] = rnd.nextFloat() * LayoutDoJogo.ALTURA;
            AST_VX[i] = -22f - rnd.nextFloat() * 28f;
            AST_VY[i] = -14f - rnd.nextFloat() * 20f;
            AST_TAM[i] = 26f + (i % 3) * 14f;
            AST_ANG[i] = rnd.nextFloat() * 360f;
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
            ESTRELA_Y[i] -= ESTRELA_VEL[i] * dt;
            if (ESTRELA_Y[i] < -6f) {
                ESTRELA_Y[i] = LayoutDoJogo.ALTURA + 6f;
                ESTRELA_X[i] = (ESTRELA_X[i] + 197f) % LayoutDoJogo.LARGURA;
            }
        }
        for (int i = 0; i < QTD_ASTEROIDES_FUNDO; i++) {
            AST_X[i] += AST_VX[i] * dt;
            AST_Y[i] += AST_VY[i] * dt;
            AST_ANG[i] = (AST_ANG[i] + (18f + i * 7f) * dt) % 360f;
            if (AST_X[i] < -60f || AST_Y[i] < -60f) {
                if ((i & 1) == 0) {
                    AST_X[i] = LayoutDoJogo.LARGURA + 40f;
                    AST_Y[i] = 180f + ((AST_Y[i] + 310f) % (LayoutDoJogo.ALTURA - 180f));
                } else {
                    AST_X[i] = 220f + ((AST_X[i] + 430f) % (LayoutDoJogo.LARGURA - 220f));
                    AST_Y[i] = LayoutDoJogo.ALTURA + 40f;
                }
            }
        }
    }

    /** Desenha o espaço 8-bit em movimento (deve ser chamado dentro de {@code batch.begin()}). */
    protected void desenharFundo() {
        SpriteBatch b = game.batch();
        b.setColor(0.85f, 0.88f, 1f, 1f);
        b.draw(game.recursos().imagem("fundo"), 0, 0, LayoutDoJogo.LARGURA, LayoutDoJogo.ALTURA);

        // Estrelas pixeladas em 3 camadas descendo + asteroides errantes
        Texture asteroide = game.recursos().imagem("asteroide");
        b.setColor(0.55f, 0.52f, 0.62f, 0.45f);
        for (int i = 0; i < QTD_ASTEROIDES_FUNDO; i++) {
            float s = AST_TAM[i];
            b.draw(asteroide, AST_X[i] - s / 2f, AST_Y[i] - s / 2f, s / 2f, s / 2f, s, s, 1f, 1f, AST_ANG[i],
                    0, 0, asteroide.getWidth(), asteroide.getHeight(), false, false);
        }
        b.setColor(Color.WHITE);
        b.end();

        // Pixels quadrados das estrelas (estética 8-bit)
        ShapeRenderer f = game.formas();
        f.begin(ShapeRenderer.ShapeType.Filled);
        for (int i = 0; i < QTD_ESTRELAS; i++) {
            float pisca = 0.85f + 0.15f * (float) Math.sin(relogioUniverso * 4f + i);
            float br = Math.min(1f, ESTRELA_BRILHO[i] * pisca);
            if (i % 7 == 0) f.setColor(br, br * 0.92f, br * 0.6f, 1f); // estrela amarelada
            else if (i % 5 == 0) f.setColor(br * 0.7f, br * 0.9f, br, 1f); // estrela azulada
            else f.setColor(br, br, br, 1f);
            float t = ESTRELA_TAM[i];
            f.rect((int) ESTRELA_X[i], (int) ESTRELA_Y[i], t, t);
        }
        f.end();

        b.begin();
    }

    /** Caixa estilo botão 8-bit com borda dupla, luz superior e sombra inferior. */
    protected void caixa(Retangulo r, Color fundo, Color borda) {
        ShapeRenderer f = game.formas();
        // Contorno externo escuro
        f.setColor(0.02f, 0.03f, 0.07f, 1f);
        f.rect(r.x - 4, r.y - 4, r.largura + 8, r.altura + 8);
        // Borda principal
        f.setColor(borda);
        f.rect(r.x - 2, r.y - 2, r.largura + 4, r.altura + 4);
        // Preenchimento
        f.setColor(fundo);
        f.rect(r.x, r.y, r.largura, r.altura);
        // Chanfro 8-bit: brilho no topo e sombra na base
        f.setColor(Math.min(1f, fundo.r + 0.16f), Math.min(1f, fundo.g + 0.16f), Math.min(1f, fundo.b + 0.22f), 1f);
        f.rect(r.x, r.y + r.altura - 4, r.largura, 4);
        f.setColor(Math.max(0f, fundo.r - 0.10f), Math.max(0f, fundo.g - 0.10f), Math.max(0f, fundo.b - 0.12f), 1f);
        f.rect(r.x, r.y, r.largura, 4);
    }
}