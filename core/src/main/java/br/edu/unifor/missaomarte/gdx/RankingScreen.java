package br.edu.unifor.missaomarte.gdx;

import br.edu.unifor.missaomarte.apresentacao.Retangulo;
import br.edu.unifor.missaomarte.model.RankingEntry;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;

import java.util.ArrayList;
import java.util.List;

/** Top 5 do ranking local, com botão para apagar o histórico (pede confirmação com um segundo toque). */
final class RankingScreen extends TelaBase {
    private final Retangulo voltar = new Retangulo(340, 60, 260, 64);
    private final Retangulo apagar = new Retangulo(680, 60, 300, 64);
    private List<RankingEntry> top = new ArrayList<>();
    private String erro = "";
    private boolean confirmando;

    RankingScreen(MissaoMarteGame game) {
        super(game);
        carregar();
    }

    private void carregar() {
        try {
            top = game.servico().top(5);
            erro = "";
        } catch (RuntimeException e) {
            top = new ArrayList<>();
            erro = "Não foi possível ler o ranking: " + e.getMessage();
        }
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override
            public boolean touchDown(int x, int y, int pointer, int button) {
                Vector2 p = paraMundo(x, y);
                if (voltar.contem(p.x, p.y)) {
                    game.recursos().tocar(Recursos.Som.CLIQUE);
                    game.trocarTela(new MenuScreen(game));
                } else if (apagar.contem(p.x, p.y)) {
                    if (!confirmando) {
                        confirmando = true;
                    } else {
                        confirmando = false;
                        try {
                            game.servico().resetarRanking();
                        } catch (RuntimeException e) {
                            erro = "Não foi possível apagar: " + e.getMessage();
                        }
                        carregar();
                    }
                }
                return true;
            }

            @Override
            public boolean keyDown(int tecla) {
                if (tecla == Input.Keys.ESCAPE || tecla == Input.Keys.BACK) game.trocarTela(new MenuScreen(game));
                return true;
            }
        });
    }

    @Override
    public void render(float delta) {
        iniciarQuadro();
        game.batch().begin();
        desenharFundo();
        game.batch().end();

        ShapeRenderer f = game.formas();
        f.begin(ShapeRenderer.ShapeType.Filled);
        caixa(new Retangulo(120, 140, 1040, 450), Cores.PAINEL, Cores.BORDA);
        caixa(voltar, Cores.BOTAO, Cores.BORDA);
        caixa(apagar, confirmando ? Cores.VERMELHO : Cores.BOTAO, Cores.BORDA);
        f.end();

        Pincel t = game.pincel();
        game.batch().begin();
        t.centro("TOP 5 PILOTOS", 640, 660, 1.5f, Cores.AMARELO);
        t.esquerda("Piloto", 170, 575, 0.6f, Cores.CINZA);
        t.direita("Pontos", 640, 575, 0.6f, Cores.CINZA);
        t.esquerda("Dificuldade", 700, 575, 0.6f, Cores.CINZA);
        t.direita("Tempo", 1000, 575, 0.6f, Cores.CINZA);
        t.direita("Movs", 1130, 575, 0.6f, Cores.CINZA);
        if (top.isEmpty()) {
            t.centro("Nenhum registro ainda. Seja o primeiro a pousar!", 640, 380, 0.8f, Cores.CINZA);
        }
        for (int i = 0; i < top.size(); i++) {
            RankingEntry e = top.get(i);
            float y = 535 - i * 72;
            t.esquerda((i + 1) + "º  " + e.getNomeJogador(), 170, y, 0.9f, i == 0 ? Cores.AMARELO : Cores.BRANCO);
            t.direita(String.valueOf(e.getPontos()), 640, y, 0.9f, Cores.BRANCO);
            t.esquerda(e.getDificuldade(), 700, y, 0.8f, Cores.BRANCO);
            t.direita(e.getDuracaoSegundos() + "s", 1000, y, 0.8f, Cores.BRANCO);
            t.direita(String.valueOf(e.getMovimentos()), 1130, y, 0.8f, Cores.BRANCO);
        }
        if (!erro.isEmpty()) t.centro(erro, 640, 170, 0.6f, Cores.VERMELHO);
        t.centro("Voltar", voltar.centroX(), voltar.centroY(), 0.9f, Cores.BRANCO);
        t.centro(confirmando ? "Toque de novo p/ apagar" : "Apagar histórico", apagar.centroX(), apagar.centroY(),
                confirmando ? 0.7f : 0.85f, Cores.BRANCO);
        game.batch().end();
    }
}
