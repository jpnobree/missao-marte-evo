package br.edu.unifor.missaomarte.gdx;

import br.edu.unifor.missaomarte.apresentacao.ConfiguracaoDePartida;
import br.edu.unifor.missaomarte.repository.RankingRepository;
import br.edu.unifor.missaomarte.service.PartidaService;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

import java.util.Random;

/**
 * Ponto de entrada compartilhado por desktop e Android. Cada plataforma só injeta o {@link RankingRepository}
 * que sabe usar (os lançadores ficam nos módulos {@code lwjgl3} e {@code android}).
 *
 * <p>Ciclo de vida: {@link #create()} carrega os recursos e abre o menu; {@link #render()} (herdado) chama a tela
 * atual a cada quadro; {@link #resize} repassa o novo tamanho; {@link #pause()}/{@link #resume()} acompanham o app
 * saindo/voltando ao primeiro plano; {@link #dispose()} libera tudo.
 */
public class MissaoMarteGame extends Game {
    private static final String PREFERENCIAS = "missaomarte";
    private static final String CHAVE_SOM = "som";

    private final RankingRepository ranking;
    private final ConfiguracaoDePartida configuracao = new ConfiguracaoDePartida();
    private Recursos recursos;
    private SpriteBatch batch;
    private ShapeRenderer formas;
    private Pincel pincel;
    private PartidaService servico;

    public MissaoMarteGame(RankingRepository ranking) {
        this.ranking = ranking;
    }

    @Override
    public void create() {
        Gdx.input.setCatchKey(Input.Keys.BACK, true); // o botão Voltar do Android volta ao menu, em vez de fechar o app
        recursos = new Recursos();
        recursos.carregar();
        recursos.somLigado(Gdx.app.getPreferences(PREFERENCIAS).getBoolean(CHAVE_SOM, true));
        batch = new SpriteBatch();
        formas = new ShapeRenderer();
        pincel = new Pincel(batch, recursos.fonte());
        servico = new PartidaService(ranking, new Random());
        setScreen(new MenuScreen(this));
    }

    /** Troca de tela e descarta a anterior. */
    void trocarTela(Screen nova) {
        Screen anterior = getScreen();
        setScreen(nova);
        if (anterior != null) anterior.dispose();
    }

    void alternarSom() {
        boolean ligado = !recursos.somLigado();
        recursos.somLigado(ligado);
        Preferences prefs = Gdx.app.getPreferences(PREFERENCIAS);
        prefs.putBoolean(CHAVE_SOM, ligado);
        prefs.flush();
    }

    Recursos recursos() { return recursos; }

    SpriteBatch batch() { return batch; }

    ShapeRenderer formas() { return formas; }

    Pincel pincel() { return pincel; }

    PartidaService servico() { return servico; }

    ConfiguracaoDePartida configuracao() { return configuracao; }

    @Override
    public void dispose() {
        super.dispose();
        Screen atual = getScreen();
        if (atual != null) atual.dispose();
        formas.dispose();
        batch.dispose();
        recursos.dispose();
    }
}
