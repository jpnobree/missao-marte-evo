package br.edu.unifor.missaomarte.gdx;

import br.edu.unifor.missaomarte.model.Astronauta;
import br.edu.unifor.missaomarte.model.Engenheiro;
import br.edu.unifor.missaomarte.model.Passageiro;

import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.assets.loaders.BitmapFontLoader;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.utils.Disposable;

/**
 * Dono de todas as imagens, da fonte e dos sons. Tudo é carregado uma vez pelo {@link AssetManager}, que também
 * recarrega as texturas se o Android perder o contexto OpenGL, e liberado em {@link #dispose()}. As telas só pedem
 * recursos emprestados e nunca os liberam.
 */
public final class Recursos implements Disposable {

    public enum Som {
        PASSO("passo"), CLIQUE("clique"), RESGATE("resgate"), TODOS("todos"),
        COLISAO("colisao"), VITORIA("vitoria"), DERROTA("derrota");

        private final String arquivo;

        Som(String nome) {
            this.arquivo = "audio/" + nome + ".wav";
        }
    }

    private static final String[] IMAGENS = {
            "nave", "asteroide", "inimigo", "professor", "engenheiro", "astronauta", "plataforma", "solo", "fundo"};
    private static final String FONTE = "fonts/fonte.fnt";

    private final AssetManager assets = new AssetManager();
    private boolean somLigado = true;

    public void carregar() {
        for (String nome : IMAGENS) assets.load(caminho(nome), Texture.class);
        BitmapFontLoader.BitmapFontParameter filtro = new BitmapFontLoader.BitmapFontParameter();
        filtro.minFilter = Texture.TextureFilter.Linear;
        filtro.magFilter = Texture.TextureFilter.Linear;
        assets.load(FONTE, BitmapFont.class, filtro);
        for (Som som : Som.values()) assets.load(som.arquivo, Sound.class);
        assets.finishLoading();
        for (String nome : IMAGENS) imagem(nome).setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
    }

    private static String caminho(String nome) {
        return "img/" + nome + ".png";
    }

    public Texture imagem(String nome) {
        return assets.get(caminho(nome), Texture.class);
    }

    /** Escolhe o sprite pelo tipo do passageiro; um tipo novo sem sprite próprio usa o do professor. */
    public Texture imagemDoPassageiro(Passageiro p) {
        if (p instanceof Astronauta) return imagem("astronauta");
        if (p instanceof Engenheiro) return imagem("engenheiro");
        return imagem("professor");
    }

    public BitmapFont fonte() {
        return assets.get(FONTE, BitmapFont.class);
    }

    public void tocar(Som som) {
        if (somLigado) assets.get(som.arquivo, Sound.class).play(0.7f);
    }

    public boolean somLigado() {
        return somLigado;
    }

    public void somLigado(boolean ligado) {
        somLigado = ligado;
    }

    @Override
    public void dispose() {
        assets.dispose();
    }
}
