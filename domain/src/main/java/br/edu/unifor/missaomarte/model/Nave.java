package br.edu.unifor.missaomarte.model;

import java.util.ArrayList;
import java.util.List;

public class Nave extends EntidadeMapa implements Movel {
    private final String nome;
    private final int capacidade;
    private int vidas;
    private final List<Passageiro> embarcados = new ArrayList<>();

    public Nave(String nome, int capacidade) {
        this(nome, capacidade, 3);
    }

    /** Nave que já chega com {@code vidas} (no modo Infinito as vidas passam de um setor para o outro). */
    public Nave(String nome, int capacidade, int vidas) {
        super(0, 0);
        this.nome = nome;
        this.capacidade = capacidade;
        this.vidas = vidas;
    }

    public String getNome() { return nome; }
    public int getCapacidade() { return capacidade; }
    public int getVidas() { return vidas; }
    public List<Passageiro> getEmbarcados() { return embarcados; }

    @Override
    public void mover(int dx, int dy) {
        x += dx;
        y += dy;
    }

    public void perderVida() {
        if (vidas > 0) vidas--;
    }

    public boolean embarcar(Passageiro p) {
        if (embarcados.size() >= capacidade) return false;
        embarcados.add(p);
        return true;
    }
}
