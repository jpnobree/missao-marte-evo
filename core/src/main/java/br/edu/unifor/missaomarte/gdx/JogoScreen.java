package br.edu.unifor.missaomarte.gdx;

import br.edu.unifor.missaomarte.apresentacao.AnimadorDePosicao;
import br.edu.unifor.missaomarte.apresentacao.Apresentacao;
import br.edu.unifor.missaomarte.apresentacao.Comando;
import br.edu.unifor.missaomarte.apresentacao.Efeito;
import br.edu.unifor.missaomarte.apresentacao.FlashDeColisao;
import br.edu.unifor.missaomarte.apresentacao.LayoutDoJogo;
import br.edu.unifor.missaomarte.apresentacao.Retangulo;
import br.edu.unifor.missaomarte.apresentacao.SessaoDeJogo;
import br.edu.unifor.missaomarte.model.Asteroide;
import br.edu.unifor.missaomarte.model.Inimigo;
import br.edu.unifor.missaomarte.model.Missao;
import br.edu.unifor.missaomarte.model.Passageiro;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Tela da partida. A regra vive em {@link SessaoDeJogo} (e, por baixo, em {@code PartidaService}); aqui só há
 * entrada (teclado, D-pad na tela, toque no mapa), animação e desenho.
 */
final class JogoScreen extends TelaBase {
    private static final float VELOCIDADE_SPRITE = 900f;

    private final SessaoDeJogo sessao;
    private final LayoutDoJogo layout;
    private final AnimadorDePosicao nave;
    private final List<AnimadorDePosicao> inimigos = new ArrayList<>();
    private final FlashDeColisao flash = new FlashDeColisao(0.6f);
    private final Retangulo botaoNovamente = new Retangulo(380, 190, 240, 64);
    private final Retangulo botaoMenuFim = new Retangulo(660, 190, 240, 64);
    private final Retangulo caixaFim = new Retangulo(340, 160, 600, 400);

    private String mensagem = "";
    private float tempoMensagem;
    private float tempo;

    JogoScreen(MissaoMarteGame game) {
        super(game);
        this.sessao = new SessaoDeJogo(game.servico(), game.configuracao());
        this.layout = new LayoutDoJogo(sessao.missao().getTamanhoMapa());
        this.nave = new AnimadorDePosicao(layout.centroX(0), layout.centroY(0), VELOCIDADE_SPRITE);
        for (Inimigo i : sessao.missao().getInimigos()) {
            inimigos.add(new AnimadorDePosicao(layout.centroX(i.getX()), layout.centroY(i.getY()), VELOCIDADE_SPRITE / 2f));
        }
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override
            public boolean keyDown(int tecla) {
                return teclaApertada(tecla);
            }

            @Override
            public boolean touchDown(int x, int y, int pointer, int button) {
                Vector2 p = paraMundo(x, y);
                toqueEm(p.x, p.y);
                return true;
            }
        });
    }

    // ------------------------------------------------------------------ entrada

    private boolean teclaApertada(int tecla) {
        if (sessao.encerrada()) {
            if (tecla == Input.Keys.ENTER || tecla == Input.Keys.R) novaPartida();
            else if (tecla == Input.Keys.ESCAPE || tecla == Input.Keys.BACK) irParaMenu();
            return true;
        }
        switch (tecla) {
            case Input.Keys.W: case Input.Keys.UP: executar(Comando.CIMA); break;
            case Input.Keys.S: case Input.Keys.DOWN: executar(Comando.BAIXO); break;
            case Input.Keys.A: case Input.Keys.LEFT: executar(Comando.ESQUERDA); break;
            case Input.Keys.D: case Input.Keys.RIGHT: executar(Comando.DIREITA); break;
            case Input.Keys.SPACE: executar(Comando.ESPERAR); break;
            case Input.Keys.M: game.alternarSom(); break;
            case Input.Keys.ESCAPE: case Input.Keys.BACK: irParaMenu(); break;
            default: return false;
        }
        return true;
    }

    private void toqueEm(float x, float y) {
        if (sessao.encerrada()) {
            if (botaoNovamente.contem(x, y)) novaPartida();
            else if (botaoMenuFim.contem(x, y)) irParaMenu();
            return;
        }
        if (layout.botaoMenu.contem(x, y)) {
            irParaMenu();
            return;
        }
        if (layout.botaoSom.contem(x, y)) {
            game.alternarSom();
            return;
        }
        Optional<Comando> doPainel = layout.comandoDoPainel(x, y);
        if (doPainel.isPresent()) {
            executar(doPainel.get());
            return;
        }
        Missao m = sessao.missao();
        Optional<Comando> doMapa = layout.comandoDoToqueNoMapa(x, y, m.getNave().getX(), m.getNave().getY());
        if (doMapa.isPresent()) executar(doMapa.get());
    }

    private void irParaMenu() {
        game.trocarTela(new MenuScreen(game));
    }

    private void novaPartida() {
        game.trocarTela(new JogoScreen(game));
    }

    // ------------------------------------------------------------------ turno

    private void executar(Comando comando) {
        Apresentacao a = sessao.executar(comando);
        Missao m = sessao.missao();
        if (a.efeito() == Efeito.COLISAO || (a.efeito() == Efeito.DERROTA && m.getNave().getVidas() == 0)) {
            nave.teleportar(layout.centroX(m.getNave().getX()), layout.centroY(m.getNave().getY()));
        } else {
            nave.irPara(layout.centroX(m.getNave().getX()), layout.centroY(m.getNave().getY()));
        }
        for (int i = 0; i < inimigos.size(); i++) {
            Inimigo e = m.getInimigos().get(i);
            inimigos.get(i).irPara(layout.centroX(e.getX()), layout.centroY(e.getY()));
        }
        if (!a.mensagem().isEmpty()) {
            mensagem = a.mensagem();
            tempoMensagem = 4f;
        }
        aplicarEfeito(a.efeito());
    }

    private void aplicarEfeito(Efeito efeito) {
        Recursos r = game.recursos();
        switch (efeito) {
            case PASSO: r.tocar(Recursos.Som.PASSO); break;
            case RESGATE: r.tocar(Recursos.Som.RESGATE); break;
            case TODOS_A_BORDO: r.tocar(Recursos.Som.TODOS); break;
            case COLISAO: flash.disparar(); r.tocar(Recursos.Som.COLISAO); break;
            case VITORIA: r.tocar(Recursos.Som.VITORIA); break;
            case DERROTA: flash.disparar(); r.tocar(Recursos.Som.DERROTA); break;
            default: break;
        }
    }

    // ------------------------------------------------------------------ desenho

    @Override
    public void render(float delta) {
        tempo += delta;
        nave.atualizar(delta);
        for (AnimadorDePosicao i : inimigos) i.atualizar(delta);
        flash.atualizar(delta);
        tempoMensagem = Math.max(0f, tempoMensagem - delta);

        iniciarQuadro();
        desenharMundo();
        desenharPainelFormas();
        desenharPainelTextos();
        desenharFimDeJogo();
    }

    private void sprite(Texture t, float cx, float cy, float lado) {
        game.batch().draw(t, cx - lado / 2f, cy - lado / 2f, lado, lado);
    }

    private void desenharMundo() {
        SpriteBatch b = game.batch();
        Recursos r = game.recursos();
        Missao m = sessao.missao();
        float c = layout.celula();
        int n = layout.tamanhoMapa();

        b.begin();
        desenharFundo();
        Texture solo = r.imagem("solo");
        for (int gy = -n; gy <= n; gy++) {
            for (int gx = -n; gx <= n; gx++) {
                boolean clara = ((gx + gy) & 1) == 0;
                b.setColor(clara ? 1f : 0.88f, clara ? 1f : 0.88f, clara ? 1f : 0.9f, 1f);
                b.draw(solo, layout.centroX(gx) - c / 2f, layout.centroY(gy) - c / 2f, c, c);
            }
        }
        b.setColor(Color.WHITE);
        sprite(r.imagem("plataforma"), layout.centroX(0), layout.centroY(0), c * 0.92f);
        for (Passageiro p : m.getPassageiros()) {
            float balanco = (float) Math.sin(tempo * 3f + p.getX() + p.getY()) * c * 0.03f;
            sprite(r.imagemDoPassageiro(p), layout.centroX(p.getX()), layout.centroY(p.getY()) + balanco, c * 0.8f);
        }
        for (Asteroide a : m.getAsteroides()) {
            sprite(r.imagem("asteroide"), layout.centroX(a.getX()), layout.centroY(a.getY()), c * 0.9f);
        }
        for (AnimadorDePosicao i : inimigos) sprite(r.imagem("inimigo"), i.x(), i.y(), c * 0.85f);
        sprite(r.imagem("nave"), nave.x(), nave.y(), c * 0.85f);
        b.end();
    }

    private void desenharPainelFormas() {
        ShapeRenderer f = game.formas();
        Missao m = sessao.missao();
        f.begin(ShapeRenderer.ShapeType.Filled);
        caixa(layout.painel, Cores.PAINEL, Cores.BORDA);
        caixa(layout.botaoCima, Cores.BOTAO, Cores.BORDA);
        caixa(layout.botaoBaixo, Cores.BOTAO, Cores.BORDA);
        caixa(layout.botaoEsquerda, Cores.BOTAO, Cores.BORDA);
        caixa(layout.botaoDireita, Cores.BOTAO, Cores.BORDA);
        caixa(layout.botaoEsperar, Cores.BOTAO, Cores.BORDA);
        caixa(layout.botaoMenu, Cores.BOTAO, Cores.BORDA);
        caixa(layout.botaoSom, Cores.BOTAO, Cores.BORDA);

        f.setColor(Cores.BRANCO);
        triangulo(layout.botaoCima, 0, 1);
        triangulo(layout.botaoBaixo, 0, -1);
        triangulo(layout.botaoEsquerda, -1, 0);
        triangulo(layout.botaoDireita, 1, 0);
        f.circle(layout.botaoEsperar.centroX(), layout.botaoEsperar.centroY(), 10f);

        for (int v = 0; v < m.getNave().getVidas(); v++) {
            f.setColor(Cores.VERMELHO);
            f.circle(880f + v * 36f, 426f, 12f);
        }
        f.end();
    }

    /** Seta que aponta para (dx,dy) dentro do botão. */
    private void triangulo(Retangulo r, int dx, int dy) {
        float cx = r.centroX(), cy = r.centroY(), a = 26f;
        ShapeRenderer f = game.formas();
        if (dy != 0) f.triangle(cx - a, cy - dy * a * 0.6f, cx + a, cy - dy * a * 0.6f, cx, cy + dy * a);
        else f.triangle(cx - dx * a * 0.6f, cy - a, cx - dx * a * 0.6f, cy + a, cx + dx * a, cy);
    }

    private void desenharPainelTextos() {
        Pincel t = game.pincel();
        Missao m = sessao.missao();
        int total = m.getResgatados() + m.getPassageiros().size();
        boolean pouso = m.todosResgatados();
        float x = 748f;

        game.batch().begin();
        t.esquerda("MISSÃO MARTE", x, 676, 0.8f, Cores.AMARELO);
        t.centro("Som: " + (game.recursos().somLigado() ? "on" : "off"), layout.botaoSom.centroX(), layout.botaoSom.centroY(), 0.6f, Cores.BRANCO);
        t.centro("Menu", layout.botaoMenu.centroX(), layout.botaoMenu.centroY(), 0.7f, Cores.BRANCO);
        t.esquerda("Piloto: " + m.getPiloto(), x, 616, 0.7f, Cores.BRANCO);
        t.esquerda(pouso ? "FASE 2: POUSO na plataforma L" : "FASE 1: RESGATE", x, 578, 0.7f, pouso ? Cores.VERDE : Cores.AMARELO);
        t.esquerda((pouso ? "Combustível: " : "Pontos: ") + m.getPontos(), x, 540, 0.7f, Cores.BRANCO);
        t.esquerda("Resgatados: " + m.getResgatados() + "/" + total, x, 502, 0.7f, Cores.BRANCO);
        t.esquerda("Movimentos: " + m.getMovimentos(), x, 464, 0.7f, Cores.BRANCO);
        t.esquerda("Vidas:", x, 438, 0.7f, Cores.BRANCO);
        if (tempoMensagem > 0f && !mensagem.isEmpty()) t.quebrado(mensagem, x, 398, 500, 0.62f, Cores.AZUL);
        game.batch().end();
    }

    private void desenharFimDeJogo() {
        ShapeRenderer f = game.formas();
        if (flash.ativo()) {
            f.begin(ShapeRenderer.ShapeType.Filled);
            f.setColor(1f, 0.1f, 0.1f, 0.35f * flash.alfa());
            f.rect(0, 0, LayoutDoJogo.LARGURA, LayoutDoJogo.ALTURA);
            f.end();
        }
        if (!sessao.encerrada()) return;

        f.begin(ShapeRenderer.ShapeType.Filled);
        f.setColor(Cores.VIDRO);
        f.rect(0, 0, LayoutDoJogo.LARGURA, LayoutDoJogo.ALTURA);
        caixa(caixaFim, new Color(0.06f, 0.08f, 0.16f, 1f), sessao.venceu() ? Cores.VERDE : Cores.VERMELHO);
        caixa(botaoNovamente, Cores.BOTAO_ATIVO, Cores.BORDA);
        caixa(botaoMenuFim, Cores.BOTAO, Cores.BORDA);
        f.end();

        Pincel t = game.pincel();
        Missao m = sessao.missao();
        game.batch().begin();
        t.centro(sessao.venceu() ? "MISSÃO CUMPRIDA!" : "GAME OVER", 640, 500, 1.6f, sessao.venceu() ? Cores.VERDE : Cores.VERMELHO);
        t.centro(mensagem, 640, 440, 0.65f, Cores.BRANCO);
        t.centro("Pontos: " + m.getPontos() + "    Movimentos: " + m.getMovimentos() + "    Tempo: " + sessao.duracaoSegundos() + "s",
                640, 385, 0.7f, Cores.BRANCO);
        t.centro("Resgatados: " + m.getResgatados(), 640, 345, 0.7f, Cores.BRANCO);
        if (sessao.venceu() && sessao.bateuRecorde()) t.centro("NOVO RECORDE!", 640, 300, 0.9f, Cores.AMARELO);
        else if (sessao.venceu() && sessao.avisoDoRanking().isEmpty()) t.centro("Pontuação registrada no ranking", 640, 300, 0.65f, Cores.CINZA);
        if (!sessao.avisoDoRanking().isEmpty()) t.centro(sessao.avisoDoRanking(), 640, 262, 0.5f, Cores.VERMELHO);
        t.centro("Jogar de novo", botaoNovamente.centroX(), botaoNovamente.centroY(), 0.8f, Cores.BRANCO);
        t.centro("Menu", botaoMenuFim.centroX(), botaoMenuFim.centroY(), 0.8f, Cores.BRANCO);
        game.batch().end();
    }
}
