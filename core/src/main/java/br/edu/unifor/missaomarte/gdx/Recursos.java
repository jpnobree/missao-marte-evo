package br.edu.unifor.missaomarte.gdx;

import br.edu.unifor.missaomarte.model.Astronauta;
import br.edu.unifor.missaomarte.model.Engenheiro;
import br.edu.unifor.missaomarte.model.Passageiro;

import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.assets.loaders.BitmapFontLoader;
import com.badlogic.gdx.assets.loaders.TextureLoader;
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
            "nave", "asteroide", "inimigo", "professor", "engenheiro", "astronauta", "plataforma", "setor", "fundo",
            "brilho", "planeta", "coracao"};
    private static final String FONTE = "fonts/fonte.fnt";      // Exo 2 (textos)
    private static final String TITULO = "fonts/titulo.fnt";    // Orbitron (títulos e números)

    private final AssetManager assets = new AssetManager();
    private boolean somLigado = true;

    public void carregar() {
        // Os sprites têm 256 px e aparecem bem menores: mipmaps evitam serrilhado ao reduzir.
        TextureLoader.TextureParameter mip = new TextureLoader.TextureParameter();
        mip.genMipMaps = true;
        mip.minFilter = Texture.TextureFilter.MipMapLinearLinear;
        mip.magFilter = Texture.TextureFilter.Linear;
        for (String nome : IMAGENS) assets.load(caminho(nome), Texture.class, mip);
        BitmapFontLoader.BitmapFontParameter filtro = new BitmapFontLoader.BitmapFontParameter();
        filtro.genMipMaps = true;
        filtro.minFilter = Texture.TextureFilter.MipMapLinearLinear;
        filtro.magFilter = Texture.TextureFilter.Linear;
        assets.load(FONTE, BitmapFont.class, filtro);
        assets.load(TITULO, BitmapFont.class, filtro);
        for (Som som : Som.values()) assets.load(som.arquivo, Sound.class);
        assets.finishLoading();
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

    public BitmapFont fonteTitulo() {
        return assets.get(TITULO, BitmapFont.class);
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
