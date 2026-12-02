package br.edu.unifor.missaomarte.gdx;

import br.edu.unifor.missaomarte.apresentacao.Retangulo;
import br.edu.unifor.missaomarte.model.Dificuldade;
import br.edu.unifor.missaomarte.model.ModoDeJogo;
import br.edu.unifor.missaomarte.model.RankingEntry;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.math.Vector2;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Ranking em três abas (Local, Global, Meu histórico), sempre de um modo + dificuldade que o jogador escolhe: cada
 * combinação tem o seu Top 5. Começa na combinação configurada no menu. Global e histórico vêm do servidor, sem
 * travar a tela.
 */
final class RankingScreen extends TelaBase {
    private static final int LOCAL = 0, GLOBAL = 1, HISTORICO = 2;
    private static final String[] NOMES_ABAS = {"Local", "Global", "Meu histórico"};
    private static final ModoDeJogo[] MODOS = {ModoDeJogo.CLASSICO, ModoDeJogo.CACADA, ModoDeJogo.INFINITO};
    private static final Dificuldade[] DIFICULDADES = {Dificuldade.FACIL, Dificuldade.MEDIO, Dificuldade.DIFICIL};
    private static final String[] NOMES_DIFICULDADES = {"Fácil", "Médio", "Difícil"};

    private final Retangulo voltar = new Retangulo(60, 638, 160, 56);
    private final Retangulo[] abas = {
            new Retangulo(650, 638, 190, 56), new Retangulo(850, 638, 190, 56), new Retangulo(1050, 638, 190, 56)};
    private final Retangulo[] botoesModo = {
            new Retangulo(60, 562, 150, 52), new Retangulo(218, 562, 150, 52), new Retangulo(376, 562, 150, 52)};
    private final Retangulo[] botoesDificuldade = {
            new Retangulo(566, 562, 150, 52), new Retangulo(724, 562, 150, 52), new Retangulo(882, 562, 150, 52)};
    private final Retangulo apagar = new Retangulo(1060, 562, 180, 52);
    private final Retangulo painel = new Retangulo(60, 24, 1180, 518);

    private List<RankingEntry> top = new ArrayList<>();
    private String erro = "";
    private boolean carregando;
    private boolean confirmando;
    private int aba = LOCAL;
    private int modo;
    private int dificuldade;
    private int pedido; // descarta respostas que chegam depois de o jogador trocar de aba ou de filtro

    RankingScreen(MissaoMarteGame game) {
        super(game);
        modo = indice(MODOS, game.configuracao().modo());
        dificuldade = indice(DIFICULDADES, game.configuracao().dificuldade());
        carregar();
    }

    private static <T> int indice(T[] valores, T valor) {
        for (int i = 0; i < valores.length; i++) if (valores[i] == valor) return i;
        return 0;
    }

    private void carregar() {
        top = new ArrayList<>();
        erro = "";
        confirmando = false;
        carregando = false;
        int meu = ++pedido;
        ModoDeJogo m = MODOS[modo];
        Dificuldade d = DIFICULDADES[dificuldade];
        if (aba == LOCAL) {
            try {
                top = game.servico().top(5, m, d);
            } catch (RuntimeException e) {
                erro = "Não foi possível ler o ranking.";
            }
            return;
        }
        carregando = true;
        ClienteServidor c = game.cliente();
        Consumer<List<RankingEntry>> ok = lista -> {
            if (meu != pedido) return;
            carregando = false;
            top = lista.subList(0, Math.min(5, lista.size()));
        };
        Consumer<String> falha = msg -> {
            if (meu != pedido) return;
            carregando = false;
            erro = msg;
        };
        if (aba == GLOBAL) c.buscarRankingGlobal(m, d, ok, falha);
        else c.buscarMeuHistorico(m, d, ok, falha);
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
            public boolean keyDown(int tecla) {
                if (tecla == Input.Keys.ESCAPE || tecla == Input.Keys.BACK) game.trocarTela(new MenuScreen(game));
                return true;
            }
        });
    }

    private void tocar(float x, float y) {
        if (voltar.contem(x, y)) {
            game.recursos().tocar(Recursos.Som.CLIQUE);
            game.trocarTela(new MenuScreen(game));
            return;
        }
        for (int i = 0; i < abas.length; i++) {
            if (abas[i].contem(x, y) && aba != i) { aba = i; trocou(); return; }
        }
        for (int i = 0; i < botoesModo.length; i++) {
            if (botoesModo[i].contem(x, y) && modo != i) { modo = i; trocou(); return; }
        }
        for (int i = 0; i < botoesDificuldade.length; i++) {
            if (botoesDificuldade[i].contem(x, y) && dificuldade != i) { dificuldade = i; trocou(); return; }
        }
        if (aba == LOCAL && apagar.contem(x, y)) {
            game.recursos().tocar(Recursos.Som.CLIQUE);
            if (!confirmando) {
                confirmando = true;
                return;
            }
            try {
                game.servico().resetarRanking();
            } catch (RuntimeException e) {
                erro = "Não foi possível apagar.";
            }
            carregar();
        }
    }

    private void trocou() {
        game.recursos().tocar(Recursos.Som.CLIQUE);
        carregar();
    }

    /** "2026-12-02 15:04:05" → "02/12/26". */
    private static String data(String dataHora) {
        if (dataHora == null || dataHora.length() < 10 || dataHora.charAt(4) != '-') return "";
        return dataHora.substring(8, 10) + "/" + dataHora.substring(5, 7) + "/" + dataHora.substring(2, 4);
    }

    @Override
    public void render(float delta) {
        iniciarQuadro();
        game.batch().begin();
        desenharFundo();
        game.batch().end();

        abrirFormas();
        caixa(voltar, Cores.BOTAO, Cores.BORDA);
        for (int i = 0; i < abas.length; i++) botao(abas[i], i == aba);
        for (int i = 0; i < botoesModo.length; i++) botao(botoesModo[i], i == modo);
        for (int i = 0; i < botoesDificuldade.length; i++) botao(botoesDificuldade[i], i == dificuldade);
        if (aba == LOCAL) caixa(apagar, confirmando ? Cores.VERMELHO : Cores.BOTAO, Cores.BORDA);
        caixa(painel, Cores.PAINEL, Cores.BORDA);
        game.formas().end();

        Pincel t = game.pincel();
        Pincel o = game.titulo();
        game.batch().begin();
        t.centro("Voltar", voltar.centroX(), voltar.centroY(), 0.65f, Cores.BRANCO);
        o.esquerdaNoMeio("RANKING", 250, voltar.centroY(), 0.95f, Cores.AMARELO);
        for (int i = 0; i < abas.length; i++) {
            t.centro(NOMES_ABAS[i], abas[i].centroX(), abas[i].centroY(), 0.6f, i == aba ? Cores.BRANCO : Cores.CINZA);
        }
        for (int i = 0; i < botoesModo.length; i++) {
            t.centro(MODOS[i].getRotulo(), botoesModo[i].centroX(), botoesModo[i].centroY(), 0.6f, i == modo ? Cores.BRANCO : Cores.CINZA);
        }
        for (int i = 0; i < botoesDificuldade.length; i++) {
            t.centro(NOMES_DIFICULDADES[i], botoesDificuldade[i].centroX(), botoesDificuldade[i].centroY(), 0.6f,
                    i == dificuldade ? Cores.BRANCO : Cores.CINZA);
        }
        if (aba == LOCAL) {
            t.centro(confirmando ? "Confirmar?" : "Apagar", apagar.centroX(), apagar.centroY(), 0.6f, Cores.BRANCO);
        }

        o.esquerda("PILOTO", 110, 520, 0.4f, Cores.CINZA);
        o.direita("PONTOS", 640, 520, 0.4f, Cores.CINZA);
        o.direita("TEMPO", 820, 520, 0.4f, Cores.CINZA);
        o.direita("MOVS", 980, 520, 0.4f, Cores.CINZA);
        o.direita("DATA", 1190, 520, 0.4f, Cores.CINZA);
        if (carregando) {
            t.centro("Carregando servidor...", 640, 290, 0.7f, Cores.AZUL);
        } else if (!erro.isEmpty()) {
            t.centro(erro, 640, 290, 0.65f, Cores.VERMELHO);
        } else if (top.isEmpty()) {
            t.centro("Nenhuma partida neste modo e dificuldade.", 640, 290, 0.75f, Cores.CINZA);
        }
        for (int i = 0; i < top.size(); i++) {
            RankingEntry e = top.get(i);
            float y = 470 - i * 84;
            boolean lider = i == 0 && aba != HISTORICO;
            String posicao = aba == HISTORICO ? "" : (i + 1) + "º  ";
            t.esquerda(posicao + e.getNomeJogador(), 110, y, 0.85f, lider ? Cores.AMARELO : Cores.BRANCO);
            o.direita(String.valueOf(e.getPontos()), 640, y, 0.78f, lider ? Cores.AMARELO : Cores.BRANCO);
            t.direita(e.getDuracaoSegundos() + "s", 820, y, 0.78f, Cores.BRANCO);
            t.direita(String.valueOf(e.getMovimentos()), 980, y, 0.78f, Cores.BRANCO);
            t.direita(data(e.getDataHora()), 1190, y, 0.7f, Cores.CINZA);
        }
        game.batch().end();
    }

    private void botao(Retangulo r, boolean ativo) {
        caixa(r, ativo ? Cores.BOTAO_ATIVO : Cores.BOTAO, ativo ? Cores.AMARELO : Cores.BORDA);
    }
}
