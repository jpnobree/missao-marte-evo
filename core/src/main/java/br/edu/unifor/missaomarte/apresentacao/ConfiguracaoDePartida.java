package br.edu.unifor.missaomarte.apresentacao;

import br.edu.unifor.missaomarte.model.Dificuldade;
import br.edu.unifor.missaomarte.model.ModoDeJogo;

/** Escolhas feitas no menu antes de começar: piloto, dificuldade, modo de jogo e tamanho do mapa. */
public final class ConfiguracaoDePartida {
    public static final int TAMANHO_MIN = 3;
    public static final int TAMANHO_MAX = 8;   // 17x17 células cabem na tela com sprites legíveis
    public static final int NOME_MAX = 12;
    public static final String PILOTO_PADRAO = "Piloto";

    private final StringBuilder piloto = new StringBuilder();
    private Dificuldade dificuldade = Dificuldade.MEDIO;
    private ModoDeJogo modo = ModoDeJogo.CLASSICO;
    private int tamanho = 5;

    public String piloto() { return piloto.toString(); }

    public String pilotoOuPadrao() {
        String nome = piloto.toString().trim();
        return nome.isEmpty() ? PILOTO_PADRAO : nome;
    }

    public void definirPiloto(String nome) {
        piloto.setLength(0);
        if (nome == null) return;
        for (int i = 0; i < nome.length(); i++) digitar(nome.charAt(i));
    }

    /** Aceita só caracteres imprimíveis e até {@link #NOME_MAX} letras. */
    public void digitar(char c) {
        if (c < 32 || c == 127 || piloto.length() >= NOME_MAX) return;
        piloto.append(c);
    }

    public void apagarUltimo() {
        if (piloto.length() > 0) piloto.setLength(piloto.length() - 1);
    }

    public Dificuldade dificuldade() { return dificuldade; }

    public void dificuldade(Dificuldade nova) { dificuldade = nova; }

    public ModoDeJogo modo() { return modo; }

    public void modo(ModoDeJogo novo) { modo = novo == null ? ModoDeJogo.CLASSICO : novo; }

    public int tamanho() { return tamanho; }

    public void aumentarTamanho() { tamanho = Math.min(TAMANHO_MAX, tamanho + 1); }

    public void diminuirTamanho() { tamanho = Math.max(TAMANHO_MIN, tamanho - 1); }
}