package br.edu.unifor.missaomarte.gdx;

import br.edu.unifor.missaomarte.apresentacao.CampoDeTexto;
import br.edu.unifor.missaomarte.apresentacao.Retangulo;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Vector2;

/**
 * Login e cadastro no servidor, e o endereço dele. Tudo é opcional: "Voltar" segue como convidado (ranking local).
 * As requisições são assíncronas ({@link ClienteServidor}); enquanto esperam, a tela continua desenhando.
 */
final class ContaScreen extends TelaBase {
    // Pensado para celular deitado: campos na metade de cima (o teclado do sistema cobre a de baixo) e alvos grandes.
    private final Retangulo cartao = new Retangulo(140, 90, 1000, 500);
    private final Retangulo[] campos = {
            new Retangulo(180, 440, 450, 68), new Retangulo(650, 440, 450, 68), new Retangulo(180, 330, 920, 58)};
    private final String[] rotulos = {"USUÁRIO", "SENHA", "SERVIDOR"};
    private final CampoDeTexto usuario = new CampoDeTexto(12, CampoDeTexto.USUARIO, false);
    private final CampoDeTexto senha = new CampoDeTexto(64, null, true);
    private final CampoDeTexto servidor = new CampoDeTexto(80, null, false);
    private final CampoDeTexto[] textos = {usuario, senha, servidor};

    private final Retangulo entrar = new Retangulo(180, 190, 450, 76);
    private final Retangulo cadastrar = new Retangulo(650, 190, 450, 76);
    private final Retangulo sairDaConta = new Retangulo(390, 190, 500, 76);
    private final Retangulo voltar = new Retangulo(60, 622, 160, 60);

    private int ativo = 0;
    private boolean aguardando;
    private String status = "";
    private Color corStatus = Cores.CINZA;
    private float tempo;

    ContaScreen(MissaoMarteGame game) {
        super(game);
        servidor.definir(game.cliente().urlBase());
        if (!game.configuracao().piloto().isEmpty()) usuario.definir(game.configuracao().piloto());
    }

    private boolean logado() {
        return game.cliente().autenticado();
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
                if (!logado() && c >= 32) textos[ativo].digitar(c);
                return true;
            }

            @Override
            public boolean keyDown(int tecla) {
                if (tecla == Input.Keys.ESCAPE || tecla == Input.Keys.BACK) voltarAoMenu();
                else if (logado()) return true;
                else if (tecla == Input.Keys.BACKSPACE || tecla == Input.Keys.DEL) textos[ativo].apagarUltimo();
                else if (tecla == Input.Keys.TAB || tecla == Input.Keys.DOWN) ativo = (ativo + 1) % campos.length;
                else if (tecla == Input.Keys.UP) ativo = (ativo + campos.length - 1) % campos.length;
                else if (tecla == Input.Keys.ENTER) enviar(false);
                return true;
            }
        });
    }

    @Override
    public void hide() {
        Gdx.input.setOnscreenKeyboardVisible(false);
        super.hide();
    }

    private void tocar(float x, float y) {
        if (voltar.contem(x, y)) {
            voltarAoMenu();
            return;
        }
        if (logado()) {
            if (sairDaConta.contem(x, y)) {
                game.recursos().tocar(Recursos.Som.CLIQUE);
                game.cliente().sair();
                avisar("Você saiu. Jogando como convidado.", Cores.CINZA);
            }
            return;
        }
        for (int i = 0; i < campos.length; i++) {
            if (campos[i].contem(x, y)) {
                ativo = i;
                Gdx.input.setOnscreenKeyboardVisible(true);
                return;
            }
        }
        Gdx.input.setOnscreenKeyboardVisible(false);
        if (entrar.contem(x, y)) enviar(false);
        else if (cadastrar.contem(x, y)) enviar(true);
    }

    private void enviar(boolean cadastro) {
        if (aguardando) return;
        if (usuario.vazio() || senha.vazio()) {
            avisar("Preencha usuário e senha.", Cores.VERMELHO);
            return;
        }
        game.recursos().tocar(Recursos.Som.CLIQUE);
        game.cliente().definirUrlBase(servidor.texto());
        servidor.definir(game.cliente().urlBase());
        aguardando = true;
        avisar(cadastro ? "Criando conta..." : "Entrando...", Cores.AZUL);
        game.cliente().autenticar(cadastro, usuario.texto(), senha.texto(), () -> {
            aguardando = false;
            senha.definir("");
            game.configuracao().definirPiloto(game.cliente().usuarioLogado());
            avisar("Conectado como " + game.cliente().usuarioLogado() + ".", Cores.VERDE);
        }, erro -> {
            aguardando = false;
            avisar(erro, Cores.VERMELHO);
        });
    }

    private void avisar(String texto, Color cor) {
        status = texto;
        corStatus = cor;
    }

    private void voltarAoMenu() {
        game.recursos().tocar(Recursos.Som.CLIQUE);
        game.trocarTela(new MenuScreen(game));
    }

    @Override
    public void render(float delta) {
        tempo += delta;
        iniciarQuadro();
        game.batch().begin();
        desenharFundo();
        game.batch().end();

        abrirFormas();
        caixa(cartao, Cores.PAINEL, Cores.BORDA);
        if (logado()) {
            caixa(sairDaConta, Cores.BOTAO, Cores.BORDA);
        } else {
            for (int i = 0; i < campos.length; i++) {
                caixa(campos[i], i == ativo ? Cores.BOTAO_ATIVO : Cores.BOTAO, i == ativo ? Cores.AMARELO : Cores.BORDA);
            }
            caixa(entrar, aguardando ? Cores.BOTAO : Cores.BOTAO_ATIVO, Cores.AMARELO);
            caixa(cadastrar, Cores.BOTAO, Cores.BORDA);
        }
        caixa(voltar, Cores.BOTAO, Cores.BORDA);
        game.formas().end();

        Pincel t = game.pincel();
        Pincel o = game.titulo();
        game.batch().begin();
        o.esquerda("CONTA DE PILOTO", 250, 666, 0.8f, Cores.AMARELO);
        t.centro("Voltar", voltar.centroX(), voltar.centroY(), 0.65f, Cores.BRANCO);
        if (logado()) {
            t.centro("Conectado como", 640, 500, 0.6f, Cores.CINZA);
            o.centro(game.cliente().usuarioLogado(), 640, 440, 1.1f, Cores.VERDE);
            t.centro(game.cliente().urlBase(), 640, 360, 0.5f, Cores.CINZA);
            t.centro("Sair da conta", sairDaConta.centroX(), sairDaConta.centroY(), 0.75f, Cores.BRANCO);
        } else {
            boolean cursor = ((int) (tempo * 2.5f)) % 2 == 0;
            for (int i = 0; i < campos.length; i++) {
                Retangulo r = campos[i];
                o.esquerda(rotulos[i], r.x, r.y + r.altura + 26, 0.38f, Cores.CINZA);
                String visivel = textos[i].exibicao() + (i == ativo && cursor ? "|" : "");
                float escala = i == 2 ? 0.58f : 0.78f;
                t.esquerda(visivel, r.x + 18, r.centroY() + 11, escala, Cores.BRANCO);
            }
            t.centro(aguardando ? "Aguarde..." : "Entrar", entrar.centroX(), entrar.centroY(), 0.8f, Cores.BRANCO);
            t.centro("Cadastrar", cadastrar.centroX(), cadastrar.centroY(), 0.8f, Cores.BRANCO);
        }
        if (!status.isEmpty()) t.centro(status, 640, 140, 0.58f, corStatus);
        game.batch().end();
    }
}
