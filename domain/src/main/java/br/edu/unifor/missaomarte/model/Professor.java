package br.edu.unifor.missaomarte.model;

public class Professor extends Passageiro {
    public Professor(String nome, int x, int y) {
        super(nome, x, y);
    }

    @Override
    public int getPontuacao() {
        return 10;
    }
}
