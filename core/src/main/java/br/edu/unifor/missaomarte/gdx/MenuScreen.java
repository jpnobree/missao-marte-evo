package br.edu.unifor.missaomarte.gdx;

import br.edu.unifor.missaomarte.apresentacao.ConfiguracaoDePartida;
import br.edu.unifor.missaomarte.apresentacao.Retangulo;
import br.edu.unifor.missaomarte.model.Dificuldade;
import br.edu.unifor.missaomarte.model.ModoDeJogo;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;

/** Menu inicial: piloto (edição direta com teclado nativo), modo de jogo, dificuldade, mapa, ranking e som. */
final class MenuScreen extends TelaBase {
    private final ConfiguracaoDePartida config;

    private final Retangulo campoNome = new Retangulo(440, 554, 400, 48);
    private final Retangulo botaoOkNome = new Retangulo(850, 554, 72, 48);

    private final Retangulo[] botoesModo = {
            new Retangulo(310, 466, 210, 44), new Retangulo(535, 466, 210, 44), new Retangulo(760, 466, 210, 44)};
    private final ModoDeJogo[] modos = {ModoDeJogo.CLASSICO, ModoDeJogo.CACADA, ModoDeJogo.RELAMPAGO};

    private final Retangulo[] botoesDificuldade = {
            new Retangulo(340, 356, 190, 44), new Retangulo(545, 356, 190, 44), new Retangulo(750, 356, 190, 44)};
    private final Dificuldade[] dificuldades = {Dificuldade.FACIL, Dificuldade.MEDIO, Dificuldade.DIFICIL};
    private final String[] rotulosDificuldade = {"Fácil", "Médio", "Difícil"};

    private final Retangulo menos = new Retangulo(500, 266, 60, 44);
    private final Retangulo mais = new Retangulo(720, 266, 60, 44);
    private final Retangulo jogar = new Retangulo(440, 184, 400, 62);
    private final Retangulo ranking = new Retangulo(340, 110, 280, 48);
    private final Retangulo som = new Retangulo(660, 110, 280, 48);
    private final Retangulo sair = new Retangulo(440, 44, 400, 44);
    private final boolean podeSair = Gdx.app.getType() == Application.ApplicationType.Desktop;

    private boolean editandoNome = false;
    private float tempo;

    MenuScreen(MissaoMarteGame game) {
        super(game);
        this.config = game.configuracao();
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override
            public boolean touchDown(int x, int y, int pointer, int button) {
                Vector2 p = paraMundo(x, y);
                tocar(p.x, p.y);
                return true;
            }

            @Override
            public boolean keyTyped(char c) {
                if (c == '\r' || c == '\n') {
                    if (editandoNome) encerrarEdicaoNome();
                    return true;
                }
                if (c == '\b') return true;
                if (editandoNome || podeSair) {
                    config.digitar(c);
                }
                return true;
            }

            @Override
            public boolean keyDown(int tecla) {
                if (tecla == Input.Keys.BACKSPACE || tecla == Input.Keys.DEL) {
                    if (editandoNome || podeSair) config.apagarUltimo();
                } else if (tecla == Input.Keys.ENTER) {
                    if (editandoNome) encerrarEdicaoNome();
                    else iniciarMissao();
                } else if (tecla == Input.Keys.ESCAPE || tecla == Input.Keys.BACK) {
                    if (editandoNome) encerrarEdicaoNome();
                    else if (podeSair) Gdx.app.exit();
                }
                return true;
            }
        });
    }

    @Override
    public void hide() {
        encerrarEdicaoNome();
        super.hide();
    }

    private void iniciarEdicaoNome() {
        editandoNome = true;
        Gdx.input.setOnscreenKeyboardVisible(true);
        game.recursos().tocar(Recursos.Som.CLIQUE);
    }

    private void encerrarEdicaoNome() {
        if (!editandoNome) return;
        editandoNome = false;
        Gdx.input.setOnscreenKeyboardVisible(false);
    }

    private void tocar(float x, float y) {
        if (campoNome.contem(x, y)) {
            iniciarEdicaoNome();
            return;
        }
        if (editandoNome) {
            encerrarEdicaoNome();
            game.recursos().tocar(Recursos.Som.CLIQUE);
            if (botaoOkNome.contem(x, y)) return;
        }
        for (int i = 0; i < botoesModo.length; i++) {
            if (botoesModo[i].contem(x, y)) {
                config.modo(modos[i]);
                game.recursos().tocar(Recursos.Som.CLIQUE);
                return;
            }
        }
        for (int i = 0; i < botoesDificuldade.length; i++) {
            if (botoesDificuldade[i].contem(x, y)) {
                config.dificuldade(dificuldades[i]);
                game.recursos().tocar(Recursos.Som.CLIQUE);
                return;
            }
        }
        if (menos.contem(x, y)) {
            config.diminuirTamanho();
            game.recursos().tocar(Recursos.Som.CLIQUE);
        } else if (mais.contem(x, y)) {
            config.aumentarTamanho();
            game.recursos().tocar(Recursos.Som.CLIQUE);
        } else if (jogar.contem(x, y)) {
            iniciarMissao();
        } else if (ranking.contem(x, y)) {
            game.recursos().tocar(Recursos.Som.CLIQUE);
            game.trocarTela(new RankingScreen(game));
        } else if (som.contem(x, y)) {
            game.alternarSom();
            game.recursos().tocar(Recursos.Som.CLIQUE);
        } else if (podeSair && sair.contem(x, y)) {
            Gdx.app.exit();
        }
    }

    private void iniciarMissao() {
        encerrarEdicaoNome();
        game.recursos().tocar(Recursos.Som.CLIQUE);
        game.trocarTela(new JogoScreen(game));
    }

    @Override
    public void render(float delta) {
        tempo += delta;
        iniciarQuadro();
        game.batch().begin();
        desenharFundo();
        game.batch().end();

        ShapeRenderer f = game.formas();
        f.begin(ShapeRenderer.ShapeType.Filled);
        caixa(campoNome, editandoNome ? Cores.BOTAO_ATIVO : Cores.BOTAO, editandoNome ? Cores.AMARELO : Cores.BORDA);
        if (editandoNome) {
            caixa(botaoOkNome, Cores.BOTAO_ATIVO, Cores.AMARELO);
        }
        for (int i = 0; i < botoesModo.length; i++) {
            boolean ativo = config.modo() == modos[i];
            caixa(botoesModo[i], ativo ? Cores.BOTAO_ATIVO : Cores.BOTAO, ativo ? Cores.AMARELO : Cores.BORDA);
        }
        for (int i = 0; i < botoesDificuldade.length; i++) {
            boolean ativo = config.dificuldade() == dificuldades[i];
            caixa(botoesDificuldade[i], ativo ? Cores.BOTAO_ATIVO : Cores.BOTAO, ativo ? Cores.AMARELO : Cores.BORDA);
        }
        caixa(menos, Cores.BOTAO, Cores.BORDA);
        caixa(mais, Cores.BOTAO, Cores.BORDA);
        caixa(jogar, Cores.BOTAO_ATIVO, Cores.AMARELO);
        caixa(ranking, Cores.BOTAO, Cores.BORDA);
        caixa(som, Cores.BOTAO, Cores.BORDA);
        if (podeSair) caixa(sair, Cores.BOTAO, Cores.BORDA);
        f.end();

        Pincel t = game.pincel();
        game.batch().begin();
        t.centro("MISSÃO MARTE", 640, 680, 1.85f, Cores.AMARELO);
        t.centro("RESGATE A TRIPULAÇÃO E POUSE NA PLATAFORMA", 640, 626, 0.56f, Cores.CINZA);

        boolean cursor = ((int) (tempo * 2.5f)) % 2 == 0;
        String nome = config.piloto();
        if (nome.isEmpty() && !editandoNome) {
            t.centro("toque para digitar o nome", campoNome.centroX(), campoNome.centroY(), 0.64f, Cores.CINZA);
        } else {
            String exibicao = nome + ((editandoNome || podeSair) && cursor ? "|" : "");
            t.centro(exibicao, campoNome.centroX(), campoNome.centroY(), 0.85f, Cores.BRANCO);
        }
        if (editandoNome) {
            t.centro("OK", botaoOkNome.centroX(), botaoOkNome.centroY(), 0.72f, Cores.AMARELO);
        }

        t.centro("Modo de Jogo", 640, 532, 0.58f, Cores.CINZA);
        for (int i = 0; i < botoesModo.length; i++) {
            t.centro(modos[i].getRotulo(), botoesModo[i].centroX(), botoesModo[i].centroY(), 0.72f, Cores.BRANCO);
        }
        t.centro(config.modo().getDescricao(), 640, 444, 0.50f, Cores.AMARELO);

        t.centro("Dificuldade", 640, 418, 0.58f, Cores.CINZA);
        for (int i = 0; i < botoesDificuldade.length; i++) {
            t.centro(rotulosDificuldade[i], botoesDificuldade[i].centroX(), botoesDificuldade[i].centroY(), 0.72f, Cores.BRANCO);
        }

        t.centro("Tamanho do mapa", 640, 332, 0.58f, Cores.CINZA);
        t.centro("-", menos.centroX(), menos.centroY(), 1.1f, Cores.BRANCO);
        t.centro("+", mais.centroX(), mais.centroY(), 1.1f, Cores.BRANCO);
        int lado = 2 * config.tamanho() + 1;
        t.centro(lado + " x " + lado, 640, 288, 0.80f, Cores.BRANCO);

        t.centro("INICIAR MISSÃO", jogar.centroX(), jogar.centroY(), 0.95f, Cores.BRANCO);
        t.centro("Ranking", ranking.centroX(), ranking.centroY(), 0.76f, Cores.BRANCO);
        t.centro(game.recursos().somLigado() ? "Som: ligado" : "Som: desligado", som.centroX(), som.centroY(), 0.76f, Cores.BRANCO);
        if (podeSair) t.centro("Sair", sair.centroX(), sair.centroY(), 0.74f, Cores.BRANCO);
        game.batch().end();
    }
}