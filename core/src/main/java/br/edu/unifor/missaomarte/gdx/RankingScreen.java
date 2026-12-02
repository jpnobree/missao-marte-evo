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

/**
 * Ranking em três abas: Local (Top 5 deste aparelho, com botão para apagar, que pede um segundo toque), Global e
 * Meu histórico (os dois vêm do servidor, carregados sem travar a tela).
 */
final class RankingScreen extends TelaBase {
    private static final int LOCAL = 0, GLOBAL = 1, HISTORICO = 2;
    private static final String[] TITULOS = {"RANKING LOCAL", "RANKING GLOBAL", "MEU HISTÓRICO"};
    private static final String[] NOMES_ABAS = {"Local", "Global", "Meu histórico"};

    private final Retangulo[] abas = {
            new Retangulo(310, 600, 210, 44), new Retangulo(535, 600, 210, 44), new Retangulo(760, 600, 210, 44)};
    private final Retangulo voltar = new Retangulo(340, 60, 260, 64);
    private final Retangulo apagar = new Retangulo(680, 60, 300, 64);
    private List<RankingEntry> top = new ArrayList<>();
    private String erro = "";
    private boolean carregando;
    private boolean confirmando;
    private int aba = LOCAL;
    private int pedido; // descarta respostas que chegam depois de o jogador trocar de aba

    RankingScreen(MissaoMarteGame game) {
        super(game);
        carregar();
    }

    private void carregar() {
        top = new ArrayList<>();
        erro = "";
        confirmando = false;
        int meu = ++pedido;
        if (aba == LOCAL) {
            try {
                top = game.servico().top(5);
            } catch (RuntimeException e) {
                erro = "Não foi possível ler o ranking: " + e.getMessage();
            }
            return;
        }
        carregando = true;
        ClienteServidor c = game.cliente();
        java.util.function.Consumer<List<RankingEntry>> ok = lista -> {
            if (meu != pedido) return;
            carregando = false;
            top = lista.subList(0, Math.min(5, lista.size()));
        };
        java.util.function.Consumer<String> falha = msg -> {
            if (meu != pedido) return;
            carregando = false;
            erro = msg;
        };
        if (aba == GLOBAL) c.buscarRankingGlobal(ok, falha);
        else c.buscarMeuHistorico(ok, falha);
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override
            public boolean touchDown(int x, int y, int pointer, int button) {
                Vector2 p = paraMundo(x, y);
                for (int i = 0; i < abas.length; i++) {
                    if (abas[i].contem(p.x, p.y) && aba != i) {
                        game.recursos().tocar(Recursos.Som.CLIQUE);
                        aba = i;
                        carregar();
                        return true;
                    }
                }
                if (voltar.contem(p.x, p.y)) {
                    game.recursos().tocar(Recursos.Som.CLIQUE);
                    game.trocarTela(new MenuScreen(game));
                } else if (aba == LOCAL && apagar.contem(p.x, p.y)) {
                    if (!confirmando) {
                        confirmando = true;
                    } else {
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
        abrirFormas();
        caixa(new Retangulo(120, 140, 1040, 440), Cores.PAINEL, Cores.BORDA);
        for (int i = 0; i < abas.length; i++) {
            caixa(abas[i], i == aba ? Cores.BOTAO_ATIVO : Cores.BOTAO, i == aba ? Cores.AMARELO : Cores.BORDA);
        }
        caixa(voltar, Cores.BOTAO, Cores.BORDA);
        if (aba == LOCAL) caixa(apagar, confirmando ? Cores.VERMELHO : Cores.BOTAO, Cores.BORDA);
        f.end();

        Pincel t = game.pincel();
        Pincel o = game.titulo();
        game.batch().begin();
        o.centro(TITULOS[aba], 640, 672, 1.05f, Cores.AMARELO);
        for (int i = 0; i < abas.length; i++) {
            t.centro(NOMES_ABAS[i], abas[i].centroX(), abas[i].centroY(), 0.6f, i == aba ? Cores.BRANCO : Cores.CINZA);
        }
        o.esquerda("PILOTO", 170, 565, 0.42f, Cores.CINZA);
        o.direita("PONTOS", 640, 565, 0.42f, Cores.CINZA);
        o.esquerda("DIFICULDADE", 700, 565, 0.42f, Cores.CINZA);
        o.direita("TEMPO", 1000, 565, 0.42f, Cores.CINZA);
        o.direita("MOVS", 1130, 565, 0.42f, Cores.CINZA);
        if (carregando) {
            t.centro("Carregando do servidor " + game.cliente().urlBase() + "...", 640, 380, 0.7f, Cores.AZUL);
        } else if (top.isEmpty() && erro.isEmpty()) {
            t.centro(aba == LOCAL ? "Nenhum registro ainda. Seja o primeiro a pousar!" : "Nenhuma partida registrada no servidor.",
                    640, 380, 0.8f, Cores.CINZA);
        }
        for (int i = 0; i < top.size(); i++) {
            RankingEntry e = top.get(i);
            float y = 525 - i * 72;
            String posicao = aba == HISTORICO ? "" : (i + 1) + "º  ";
            t.esquerda(posicao + e.getNomeJogador(), 170, y, 0.9f, i == 0 && aba != HISTORICO ? Cores.AMARELO : Cores.BRANCO);
            o.direita(String.valueOf(e.getPontos()), 640, y, 0.8f, Cores.BRANCO);
            t.esquerda(e.getDificuldade(), 700, y, 0.8f, Cores.BRANCO);
            t.direita(e.getDuracaoSegundos() + "s", 1000, y, 0.8f, Cores.BRANCO);
            t.direita(String.valueOf(e.getMovimentos()), 1130, y, 0.8f, Cores.BRANCO);
        }
        if (!erro.isEmpty()) t.centro(erro, 640, aba == LOCAL ? 170 : 380, 0.6f, Cores.VERMELHO);
        t.centro("Voltar", voltar.centroX(), voltar.centroY(), 0.9f, Cores.BRANCO);
        if (aba == LOCAL) {
            t.centro(confirmando ? "Toque de novo p/ apagar" : "Apagar histórico", apagar.centroX(), apagar.centroY(),
                    confirmando ? 0.7f : 0.85f, Cores.BRANCO);
        }
        game.batch().end();
    }
}
