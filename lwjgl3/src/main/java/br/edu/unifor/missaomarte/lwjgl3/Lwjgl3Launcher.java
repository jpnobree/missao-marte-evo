package br.edu.unifor.missaomarte.lwjgl3;

import br.edu.unifor.missaomarte.gdx.GdxRankingRepository;
import br.edu.unifor.missaomarte.gdx.MissaoMarteGame;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;

/** Lançador desktop: cria a janela e entrega o jogo compartilhado a ela. No macOS use -XstartOnFirstThread. */
public class Lwjgl3Launcher {
    public static void main(String[] args) {
        new Lwjgl3Application(new MissaoMarteGame(new GdxRankingRepository("ranking.json")), configuracao());
    }

    private static Lwjgl3ApplicationConfiguration configuracao() {
        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setTitle("Missão Marte");
        config.useVsync(true);
        config.setForegroundFPS(60);
        config.setWindowedMode(1280, 720);
        config.setWindowSizeLimits(640, 360, -1, -1);
        return config;
    }
}
