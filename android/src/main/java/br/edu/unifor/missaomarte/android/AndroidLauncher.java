package br.edu.unifor.missaomarte.android;

import android.os.Bundle;

import br.edu.unifor.missaomarte.gdx.GdxRankingRepository;
import br.edu.unifor.missaomarte.gdx.MissaoMarteGame;

import com.badlogic.gdx.backends.android.AndroidApplication;
import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration;

/**
 * Lançador Android: o mesmo {@link MissaoMarteGame} do desktop. O que muda é só a plataforma: o ranking usa o
 * armazenamento privado do app (via libGDX) e o jogo é controlado por toque.
 */
public class AndroidLauncher extends AndroidApplication {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AndroidApplicationConfiguration config = new AndroidApplicationConfiguration();
        config.useImmersiveMode = true;
        config.useAccelerometer = false;
        config.useCompass = false;
        initialize(new MissaoMarteGame(new GdxRankingRepository("ranking.json")), config);
    }
}
