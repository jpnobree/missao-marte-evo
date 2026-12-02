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
import br.edu.unifor.missaomarte.model.ModoDeJogo;
import br.edu.unifor.missaomarte.model.Passageiro;
import br.edu.unifor.missaomarte.service.PartidaService;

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
    private Missao missaoDesenhada;
    private final List<AnimadorDePosicao> inimigos = new ArrayList<>();
    private final FlashDeColisao flash = new FlashDeColisao(0.6f);
    private final Retangulo botaoNovamente = new Retangulo(380, 190, 240, 64);
    private final Retangulo botaoMenuFim = new Retangulo(660, 190, 240, 64);
    private final Retangulo caixaFim = new Retangulo(340, 160, 600, 400);

    private String mensagem = "";
    private String statusOnline = "";
    private float anguloNave;
    private float anguloAlvo;
    private int combustivelFase2 = -1;
    private final Color tmp = new Color();
    private float tempoMensagem;
    private float tempo;

    JogoScreen(MissaoMarteGame game) {
        super(game);
        this.sessao = new SessaoDeJogo(game.servico(), game.configuracao());
        this.layout = new LayoutDoJogo(sessao.missao().getTamanhoMapa());
        this.nave = new AnimadorDePosicao(layout.centroX(0), layout.centroY(0), VELOCIDADE_SPRITE);
        prepararSetor();
    }

    /** Põe a nave na base e cria as animações dos inimigos do setor atual (no Infinito, a cada setor novo). */
    private void prepararSetor() {
        missaoDesenhada = sessao.missao();
        nave.teleportar(layout.centroX(0), layout.centroY(0));
        combustivelFase2 = -1;
        inimigos.clear();
        for (Inimigo i : missaoDesenhada.getInimigos()) {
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
        boolean jaEncerrada = sessao.encerrada();
        Apresentacao a = sessao.executar(comando);
        Missao m = sessao.missao();
        if (!jaEncerrada && sessao.pontuou() && game.cliente().autenticado()) {
            // Envio assíncrono: a resposta chega depois pelo postRunnable, sem travar o desenho.
            statusOnline = "Carregando servidor...";
            game.cliente().enviarPartidaSeLogado(m, sessao.duracaoSegundos(), msg -> statusOnline = msg);
        }
        if (comando != Comando.ESPERAR) {
            anguloAlvo = (float) Math.toDegrees(Math.atan2(comando.dy(), comando.dx())) - 90f;
        }
        if (m != missaoDesenhada) {
            prepararSetor(); // Infinito: pousou e começou o setor seguinte
        } else if (m.todosResgatados() && combustivelFase2 < 0) {
            combustivelFase2 = Math.max(1, m.getPontos());
        }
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

    private static final float BARRA_CY = LayoutDoJogo.ALTURA - LayoutDoJogo.ALTURA_BARRA / 2f;
    private final Retangulo seloFase = new Retangulo(262, BARRA_CY - 18, 150, 36);
    // avisos na coluna vazia à direita do mapa (o D-pad fica à esquerda), para não cobrir o jogo
    private final Retangulo aviso = new Retangulo(980, 548, 284, 96);
    private final Color dpadFundo = new Color(0.12f, 0.3f, 0.55f, 0.16f);
    private final Color dpadBorda = new Color(0.45f, 0.75f, 1f, 0.4f);

    @Override
    public void render(float delta) {
        tempo += delta;
        nave.atualizar(delta);
        for (AnimadorDePosicao i : inimigos) i.atualizar(delta);
        flash.atualizar(delta);
        tempoMensagem = Math.max(0f, tempoMensagem - delta);
        float diferenca = ((anguloAlvo - anguloNave) % 360f + 540f) % 360f - 180f; // menor giro
        anguloNave += diferenca * Math.min(1f, delta * 14f);

        iniciarQuadro();
        desenharMundo();
        desenharHudFormas();
        desenharHudConteudo();
        desenharFimDeJogo();
    }

    private void desenharMundo() {
        SpriteBatch b = game.batch();
        Recursos r = game.recursos();
        Missao m = sessao.missao();
        float c = layout.celula();
        int n = layout.tamanhoMapa();
        boolean pouso = m.todosResgatados();

        b.begin();
        desenharFundo();
        Texture setor = r.imagem("setor");
        for (int gy = -n; gy <= n; gy++) {
            for (int gx = -n; gx <= n; gx++) {
                float tom = ((gx + gy) & 1) == 0 ? 1f : 0.8f;
                b.setColor(tom, tom, tom, 1f);
                b.draw(setor, layout.centroX(gx) - c / 2f, layout.centroY(gy) - c / 2f, c, c);
            }
        }
        b.setColor(Color.WHITE);

        float bx = layout.centroX(0), by = layout.centroY(0);
        if (pouso) {
            float pulsa = 0.55f + 0.35f * (float) Math.sin(tempo * 4f);
            brilho(bx, by, c * 2.4f, 1f, 0.78f, 0.2f, pulsa);
        }
        sprite(r.imagem("plataforma"), bx, by, c * 0.96f, tempo * 6f);

        for (Passageiro p : m.getPassageiros()) {
            float fase = p.getX() * 1.3f + p.getY();
            float balanco = (float) Math.sin(tempo * 2.2f + fase) * c * 0.04f;
            sprite(r.imagemDoPassageiro(p), layout.centroX(p.getX()), layout.centroY(p.getY()) + balanco, c * 0.8f,
                    (float) Math.sin(tempo * 1.4f + fase) * 8f);
        }
        List<Asteroide> asteroides = m.getAsteroides();
        for (int i = 0; i < asteroides.size(); i++) {
            Asteroide a = asteroides.get(i);
            float giro = tempo * (10f + (i % 3) * 6f) * (i % 2 == 0 ? 1f : -1f) + i * 47f;
            sprite(r.imagem("asteroide"), layout.centroX(a.getX()), layout.centroY(a.getY()), c * 0.9f, giro);
        }
        for (AnimadorDePosicao i : inimigos) {
            brilho(i.x(), i.y(), c * 1.5f, 1f, 0.15f, 0.3f, 0.45f + 0.2f * (float) Math.sin(tempo * 5f));
            sprite(r.imagem("inimigo"), i.x(), i.y(), c * 0.82f, tempo * 50f);
        }

        float flutua = (float) Math.sin(tempo * 2.6f) * c * 0.03f;
        double rad = Math.toRadians(anguloNave);
        float cauda = c * 0.4f;
        float tx = nave.x() + (float) Math.sin(rad) * cauda, ty = nave.y() + flutua - (float) Math.cos(rad) * cauda;
        float chama = 1f + 0.2f * (float) Math.sin(tempo * 33f);
        brilho(tx, ty, c * 0.75f * chama, 1f, 0.5f, 0.15f, 0.95f);
        sprite(r.imagem("nave"), nave.x(), nave.y() + flutua, c * 0.9f, anguloNave);
        b.end();
    }

    private boolean temMensagem() {
        return tempoMensagem > 0f && !mensagem.isEmpty();
    }

    /** Moldura do mapa, barra de cima, selo da fase, aviso temporário e D-pad translúcido. */
    private void desenharHudFormas() {
        ShapeRenderer f = game.formas();
        Missao m = sessao.missao();
        boolean pouso = m.todosResgatados();
        abrirFormas();

        float x0 = layout.mapaX(), y0 = layout.mapaY(), lado = layout.mapaLado();
        f.setColor(Cores.BORDA.r, Cores.BORDA.g, Cores.BORDA.b, 0.55f);
        f.rectLine(x0, y0, x0 + lado, y0, 2f);
        f.rectLine(x0 + lado, y0, x0 + lado, y0 + lado, 2f);
        f.rectLine(x0 + lado, y0 + lado, x0, y0 + lado, 2f);
        f.rectLine(x0, y0 + lado, x0, y0, 2f);

        Retangulo barra = layout.barra;
        f.setColor(0.02f, 0.04f, 0.1f, 0.88f);
        f.rect(barra.x, barra.y, barra.largura, barra.altura);
        f.setColor(Cores.BORDA.r, Cores.BORDA.g, Cores.BORDA.b, 0.6f);
        f.rect(barra.x, barra.y, barra.largura, 2f);

        Color corFase = pouso ? Cores.VERDE : Cores.AMARELO;
        caixa(seloFase, tmp.set(corFase.r * 0.18f, corFase.g * 0.18f, corFase.b * 0.18f, 0.95f), corFase);
        caixa(layout.botaoSom, Cores.BOTAO, Cores.BORDA);
        caixa(layout.botaoMenu, Cores.BOTAO, Cores.BORDA);

        if (temMensagem()) {
            float alfa = Math.min(1f, tempoMensagem * 2f);
            caixa(aviso, tmp.set(0.02f, 0.05f, 0.12f, 0.85f * alfa), Cores.AZUL);
        }

        Retangulo[] dpad = {layout.botaoCima, layout.botaoBaixo, layout.botaoEsquerda, layout.botaoDireita, layout.botaoEsperar};
        for (Retangulo d : dpad) caixa(d, dpadFundo, dpadBorda);
        f.setColor(Cores.AZUL.r, Cores.AZUL.g, Cores.AZUL.b, 0.6f);
        triangulo(layout.botaoCima, 0, 1);
        triangulo(layout.botaoBaixo, 0, -1);
        triangulo(layout.botaoEsquerda, -1, 0);
        triangulo(layout.botaoDireita, 1, 0);
        f.circle(layout.botaoEsperar.centroX(), layout.botaoEsperar.centroY(), 9f, 24);
        f.end();
    }

    /** Seta que aponta para (dx,dy) dentro do botão. */
    private void triangulo(Retangulo r, int dx, int dy) {
        float cx = r.centroX(), cy = r.centroY(), a = 20f;
        ShapeRenderer f = game.formas();
        if (dy != 0) f.triangle(cx - a, cy - dy * a * 0.6f, cx + a, cy - dy * a * 0.6f, cx, cy + dy * a);
        else f.triangle(cx - dx * a * 0.6f, cy - a, cx - dx * a * 0.6f, cy + a, cx + dx * a, cy);
    }

    /** Barra de cima: setor/modo · fase · tripulação · vidas · pontos (ou combustível) · total · som · menu. */
    private void desenharHudConteudo() {
        SpriteBatch b = game.batch();
        Recursos r = game.recursos();
        Pincel t = game.pincel();
        Pincel o = game.titulo();
        Missao m = sessao.missao();
        boolean pouso = m.todosResgatados();
        boolean infinito = m.getModo() == ModoDeJogo.INFINITO;
        float cy = BARRA_CY;

        b.begin();
        o.esquerdaNoMeio(infinito
                ? "SETOR " + m.getSetor() + " · NÍVEL " + PartidaService.nivelDoSetor(m.getSetor())
                : m.getModo().getRotulo().toUpperCase() + " · " + rotuloDificuldade(m).toUpperCase(), 24, cy, 0.42f, Cores.BRANCO);
        o.centro(pouso ? "POUSE NA L" : "RESGATE", seloFase.centroX(), seloFase.centroY(), 0.4f, pouso ? Cores.VERDE : Cores.AMARELO);

        // tripulação: a bordo acesa, ainda no mapa apagada
        float x = 452f;
        for (Passageiro p : m.getNave().getEmbarcados()) {
            sprite(r.imagemDoPassageiro(p), x, cy, 34, 0);
            x += 38f;
        }
        b.setColor(1f, 1f, 1f, 0.25f);
        for (Passageiro p : m.getPassageiros()) {
            sprite(r.imagemDoPassageiro(p), x, cy, 34, 0);
            x += 38f;
        }
        for (int v = 0; v < 3; v++) {
            boolean viva = v < m.getNave().getVidas();
            if (viva) b.setColor(Color.WHITE);
            else b.setColor(0.35f, 0.38f, 0.5f, 0.45f);
            float pulsa = viva && m.getNave().getVidas() == 1 ? 1f + 0.08f * (float) Math.sin(tempo * 8f) : 1f;
            sprite(r.imagem("coracao"), 676f + v * 36f, cy, 30 * pulsa, 0);
        }
        b.setColor(Color.WHITE);

        float px = 790f;
        px += o.esquerdaNoMeio(pouso ? "COMBUSTÍVEL" : "PONTOS", px, cy, 0.32f, Cores.CINZA) + 10f;
        Color corPontos = Cores.BRANCO;
        if (pouso && combustivelFase2 > 0) {
            float frac = m.getPontos() / (float) combustivelFase2;
            corPontos = frac > 0.5f ? Cores.VERDE : frac > 0.25f ? Cores.AMARELO : Cores.VERMELHO;
        }
        px += o.esquerdaNoMeio(String.valueOf(m.getPontos()), px, cy, 0.6f, corPontos);
        if (infinito) {
            px += 22f;
            px += o.esquerdaNoMeio("TOTAL", px, cy, 0.32f, Cores.CINZA) + 10f;
            o.esquerdaNoMeio(String.valueOf(m.getPontuacaoFinal()), px, cy, 0.6f, Cores.AMARELO);
        }

        t.centro(game.recursos().somLigado() ? "Som" : "Mudo", layout.botaoSom.centroX(), layout.botaoSom.centroY(), 0.5f, Cores.BRANCO);
        t.centro("Menu", layout.botaoMenu.centroX(), layout.botaoMenu.centroY(), 0.5f, Cores.BRANCO);

        if (temMensagem()) {
            Color c = tmp.set(Cores.AZUL);
            c.a = Math.min(1f, tempoMensagem * 2f);
            t.quebradoNoMeio(mensagem, aviso.x + 16f, aviso.centroY(), aviso.largura - 32f, 0.46f, c);
        }
        b.end();
    }

    private static String rotuloDificuldade(Missao m) {
        switch (m.getDificuldade()) {
            case FACIL: return "Fácil";
            case DIFICIL: return "Difícil";
            default: return "Médio";
        }
    }

    private void desenharFimDeJogo() {
        ShapeRenderer f = game.formas();
        if (flash.ativo()) {
            abrirFormas();
            f.setColor(1f, 0.1f, 0.1f, 0.35f * flash.alfa());
            f.rect(0, 0, LayoutDoJogo.LARGURA, LayoutDoJogo.ALTURA);
            f.end();
        }
        if (!sessao.encerrada()) return;

        abrirFormas();
        f.setColor(Cores.VIDRO);
        f.rect(0, 0, LayoutDoJogo.LARGURA, LayoutDoJogo.ALTURA);
        caixa(caixaFim, tmp.set(0.03f, 0.06f, 0.13f, 0.97f), sessao.venceu() ? Cores.VERDE : Cores.VERMELHO);
        caixa(botaoNovamente, Cores.BOTAO_ATIVO, Cores.AMARELO);
        caixa(botaoMenuFim, Cores.BOTAO, Cores.BORDA);
        f.end();

        Pincel t = game.pincel();
        Pincel o = game.titulo();
        Missao m = sessao.missao();
        game.batch().begin();
        boolean infinito = m.getModo() == ModoDeJogo.INFINITO;
        if (infinito) o.centro("FIM DA CAMPANHA", 640, 500, 1.1f, Cores.AMARELO);
        else o.centro(sessao.venceu() ? "MISSÃO CUMPRIDA!" : "MISSÃO FRACASSADA", 640, 500, 1.1f, sessao.venceu() ? Cores.VERDE : Cores.VERMELHO);
        t.centro(mensagem, 640, 440, 0.6f, Cores.BRANCO);
        t.centro("Pontos: " + m.getPontuacaoFinal() + "    Movimentos: " + m.getMovimentosTotais() + "    Tempo: "
                + sessao.duracaoSegundos() + "s", 640, 385, 0.62f, Cores.BRANCO);
        t.centro((infinito ? "Setores concluídos: " + (m.getSetor() - 1) + "    " : "")
                + "Tripulantes resgatados: " + m.getResgatadosTotais(), 640, 345, 0.62f, Cores.CINZA);
        if (sessao.registrada() && sessao.bateuRecorde()) o.centro("NOVO RECORDE!", 640, 300, 0.75f, Cores.AMARELO);
        else if (sessao.registrada()) t.centro("Pontuação registrada no ranking", 640, 300, 0.55f, Cores.CINZA);
        if (!sessao.avisoDoRanking().isEmpty()) t.centro(sessao.avisoDoRanking(), 640, 268, 0.5f, Cores.VERMELHO);
        else if (!statusOnline.isEmpty()) t.centro(statusOnline, 640, 268, 0.5f, Cores.AZUL);
        t.centro("Jogar de novo", botaoNovamente.centroX(), botaoNovamente.centroY(), 0.7f, Cores.BRANCO);
        t.centro("Menu", botaoMenuFim.centroX(), botaoMenuFim.centroY(), 0.7f, Cores.BRANCO);
        game.batch().end();
    }
}
