package br.edu.unifor.missaomarte.gdx;

import br.edu.unifor.missaomarte.apresentacao.ConfiguracaoDePartida;
import br.edu.unifor.missaomarte.apresentacao.Retangulo;
import br.edu.unifor.missaomarte.model.Dificuldade;
import br.edu.unifor.missaomarte.model.ModoDeJogo;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;

import java.util.ArrayList;
import java.util.List;

/**
 * Menu inicial no estilo dos jogos clássicos: título, uma lista vertical de opções com cursor (setas/mouse/toque)
 * à esquerda, Marte com a nave em órbita no meio e, à direita, o cartão de configuração da missão.
 */
final class MenuScreen extends TelaBase {
    private enum Opcao { INICIAR, RANKING, CONTA, SOM, SAIR }

    private final ConfiguracaoDePartida config;
    private final boolean podeSair = Gdx.app.getType() == Application.ApplicationType.Desktop;

    // ---- lista de opções (esquerda)
    private final List<Opcao> opcoes = new ArrayList<>();
    private final List<Retangulo> linhas = new ArrayList<>();
    private int selecionada = 0;

    // ---- cartão de configuração (direita)
    private final Retangulo cartao = new Retangulo(700, 190, 520, 490);
    private final Retangulo campoNome = new Retangulo(730, 528, 390, 48);
    private final Retangulo botaoOkNome = new Retangulo(1130, 528, 60, 48);
    private final Retangulo[] botoesModo = {
            new Retangulo(730, 430, 146, 46), new Retangulo(887, 430, 146, 46), new Retangulo(1044, 430, 146, 46)};
    private final ModoDeJogo[] modos = {ModoDeJogo.CLASSICO, ModoDeJogo.CACADA, ModoDeJogo.INFINITO};
    private final Retangulo[] botoesDificuldade = {
            new Retangulo(730, 322, 146, 46), new Retangulo(887, 322, 146, 46), new Retangulo(1044, 322, 146, 46)};
    private final Dificuldade[] dificuldades = {Dificuldade.FACIL, Dificuldade.MEDIO, Dificuldade.DIFICIL};
    private final String[] rotulosDificuldade = {"Fácil", "Médio", "Difícil"};
    private final Retangulo menos = new Retangulo(730, 226, 60, 46);
    private final Retangulo mais = new Retangulo(1130, 226, 60, 46);

    private boolean editandoNome = false;
    private float tempo;

    MenuScreen(MissaoMarteGame game) {
        super(game);
        this.config = game.configuracao();
        for (Opcao o : Opcao.values()) {
            if (o == Opcao.SAIR && !podeSair) continue; // Android não tem "sair": usa-se o botão Início do sistema
            opcoes.add(o);
            linhas.add(new Retangulo(72, 436 - linhas.size() * 64, 340, 50));
        }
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
            public boolean mouseMoved(int x, int y) {
                Vector2 p = paraMundo(x, y);
                int i = linhaEm(p.x, p.y);
                if (i >= 0) selecionada = i;
                return true;
            }

            @Override
            public boolean keyTyped(char c) {
                if (c == '\r' || c == '\n' || c == '\b') return true;
                if (editandoNome || podeSair) config.digitar(c);
                return true;
            }

            @Override
            public boolean keyDown(int tecla) {
                switch (tecla) {
                    case Input.Keys.BACKSPACE:
                        if (editandoNome || podeSair) config.apagarUltimo();
                        break;
                    case Input.Keys.UP:
                        selecionada = (selecionada + opcoes.size() - 1) % opcoes.size();
                        game.recursos().tocar(Recursos.Som.PASSO);
                        break;
                    case Input.Keys.DOWN:
                        selecionada = (selecionada + 1) % opcoes.size();
                        game.recursos().tocar(Recursos.Som.PASSO);
                        break;
                    case Input.Keys.ENTER:
                        if (editandoNome) encerrarEdicaoNome();
                        else escolher(opcoes.get(selecionada));
                        break;
                    case Input.Keys.ESCAPE:
                    case Input.Keys.BACK:
                        if (editandoNome) encerrarEdicaoNome();
                        else if (podeSair) Gdx.app.exit();
                        break;
                    default:
                        break;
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

    private int linhaEm(float x, float y) {
        for (int i = 0; i < linhas.size(); i++) if (linhas.get(i).contem(x, y)) return i;
        return -1;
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
        int linha = linhaEm(x, y);
        if (linha >= 0) {
            selecionada = linha;
            escolher(opcoes.get(linha));
            return;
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
        }
    }

    private void escolher(Opcao o) {
        game.recursos().tocar(Recursos.Som.CLIQUE);
        switch (o) {
            case INICIAR: game.trocarTela(new JogoScreen(game)); break;
            case RANKING: game.trocarTela(new RankingScreen(game)); break;
            case CONTA: game.trocarTela(new ContaScreen(game)); break;
            case SOM: game.alternarSom(); break;
            case SAIR: Gdx.app.exit(); break;
            default: break;
        }
    }

    private String rotulo(Opcao o) {
        switch (o) {
            case INICIAR: return "INICIAR MISSÃO";
            case RANKING: return "RANKING";
            case CONTA: return game.cliente().autenticado() ? "CONTA: " + game.cliente().usuarioLogado().toUpperCase() : "ENTRAR / CADASTRAR";
            case SOM: return game.recursos().somLigado() ? "SOM: LIGADO" : "SOM: DESLIGADO";
            default: return "SAIR";
        }
    }

    // ------------------------------------------------------------------ desenho

    @Override
    public void render(float delta) {
        tempo += delta;
        iniciarQuadro();
        game.batch().begin();
        desenharFundo();
        desenharCena();
        game.batch().end();

        ShapeRenderer f = game.formas();
        abrirFormas();
        f.setColor(Cores.LARANJA);
        f.rect(72, 600, 140, 4);
        // cursor da lista: faixa iluminada e seta piscando, como nos menus de fliperama
        Retangulo sel = linhas.get(selecionada);
        f.setColor(Cores.BOTAO_ATIVO.r, Cores.BOTAO_ATIVO.g, Cores.BOTAO_ATIVO.b, 0.55f);
        f.rect(sel.x, sel.y, sel.largura, sel.altura);
        f.setColor(Cores.AMARELO);
        f.rect(sel.x, sel.y, 4, sel.altura);
        if (((int) (tempo * 3f)) % 2 == 0) {
            float cy = sel.centroY();
            f.triangle(sel.x + 16, cy - 9, sel.x + 16, cy + 9, sel.x + 30, cy);
        }

        caixa(cartao, Cores.PAINEL, Cores.BORDA);
        f.setColor(Cores.BORDA.r, Cores.BORDA.g, Cores.BORDA.b, 0.25f);
        f.rect(730, 622, 460, 1.5f);
        caixa(campoNome, editandoNome ? Cores.BOTAO_ATIVO : Cores.BOTAO, editandoNome ? Cores.AMARELO : Cores.BORDA);
        if (editandoNome) caixa(botaoOkNome, Cores.BOTAO_ATIVO, Cores.AMARELO);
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
        f.end();

        Pincel t = game.pincel();
        Pincel o = game.titulo();
        game.batch().begin();
        o.esquerda("MISSÃO MARTE", 70, 676, 1.45f, Cores.AMARELO);
        t.quebrado("Resgate a tripulação perdida no setor e traga todos de volta à estação de pouso.",
                72, 584, 560, 0.56f, Cores.CINZA);
        boolean online = game.cliente().autenticado();
        t.esquerda(online ? "Online: vitórias vão para o ranking global" : "Convidado: ranking só neste aparelho",
                72, 518, 0.46f, online ? Cores.VERDE : Cores.AZUL);

        for (int i = 0; i < opcoes.size(); i++) {
            Retangulo r = linhas.get(i);
            boolean ativa = i == selecionada;
            o.esquerda(rotulo(opcoes.get(i)), r.x + 44, r.centroY() + 10, 0.5f, ativa ? Cores.AMARELO : Cores.BRANCO);
        }

        o.esquerda("CONFIGURAR MISSÃO", 730, 658, 0.48f, Cores.AZUL);
        o.esquerda("PILOTO", 730, 608, 0.38f, Cores.CINZA);
        boolean cursor = ((int) (tempo * 2.5f)) % 2 == 0;
        String nome = config.piloto();
        if (nome.isEmpty() && !editandoNome) {
            t.centro(podeSair ? "Digite seu nome" : "Toque para digitar o nome", campoNome.centroX(), campoNome.centroY(), 0.58f, Cores.CINZA);
        } else {
            String exibicao = nome + ((editandoNome || podeSair) && cursor ? "|" : "");
            t.centro(exibicao, campoNome.centroX(), campoNome.centroY(), 0.75f, Cores.BRANCO);
        }
        if (editandoNome) t.centro("OK", botaoOkNome.centroX(), botaoOkNome.centroY(), 0.65f, Cores.AMARELO);

        o.esquerda("MODO DE JOGO", 730, 502, 0.38f, Cores.CINZA);
        for (int i = 0; i < botoesModo.length; i++) {
            boolean ativo = config.modo() == modos[i];
            t.centro(modos[i].getRotulo(), botoesModo[i].centroX(), botoesModo[i].centroY(), 0.6f, ativo ? Cores.BRANCO : Cores.CINZA);
        }
        t.centro(config.modo().getDescricao(), 960, 412, 0.46f, Cores.AMARELO);

        o.esquerda("DIFICULDADE", 730, 388, 0.38f, Cores.CINZA);
        for (int i = 0; i < botoesDificuldade.length; i++) {
            boolean ativo = config.dificuldade() == dificuldades[i];
            t.centro(rotulosDificuldade[i], botoesDificuldade[i].centroX(), botoesDificuldade[i].centroY(), 0.6f, ativo ? Cores.BRANCO : Cores.CINZA);
        }

        o.esquerda("TAMANHO DO SETOR", 730, 298, 0.38f, Cores.CINZA);
        t.centro("-", menos.centroX(), menos.centroY(), 1f, Cores.BRANCO);
        t.centro("+", mais.centroX(), mais.centroY(), 1f, Cores.BRANCO);
        int lado = 2 * config.tamanho() + 1;
        o.centro(lado + " x " + lado, 960, 249, 0.72f, Cores.BRANCO);

        game.batch().end();
    }

    /** Marte com a nave de resgate em órbita (passa por trás do planeta na metade de cima da elipse). */
    private void desenharCena() {
        float px = 560f, py = 300f, lado = 290f;
        float ang = tempo * 0.4f;
        float rx = 175f, ry = 54f;
        float nx = px + rx * (float) Math.cos(ang);
        float ny = py + ry * (float) Math.sin(ang);
        boolean atras = Math.sin(ang) > 0;
        // a nave aponta para a tangente da órbita
        float vx = -rx * (float) Math.sin(ang), vy = ry * (float) Math.cos(ang);
        float graus = (float) Math.toDegrees(Math.atan2(vy, vx)) - 90f;
        float escala = atras ? 0.75f : 1f;

        if (atras) desenharNave(nx, ny, 58f * escala, graus);
        brilho(px, py, lado * 1.6f, 1f, 0.42f, 0.2f, 0.35f);
        Texture planeta = game.recursos().imagem("planeta");
        game.batch().draw(planeta, px - lado / 2f, py - lado / 2f, lado, lado);
        if (!atras) desenharNave(nx, ny, 58f * escala, graus);
    }

    private void desenharNave(float x, float y, float lado, float graus) {
        double rad = Math.toRadians(graus);
        float tx = x + (float) Math.sin(rad) * lado * 0.42f, ty = y - (float) Math.cos(rad) * lado * 0.42f;
        float chama = 1f + 0.18f * (float) Math.sin(tempo * 31f);
        brilho(tx, ty, lado * 0.7f * chama, 1f, 0.55f, 0.2f, 0.9f);
        sprite(game.recursos().imagem("nave"), x, y, lado, graus);
    }
}
