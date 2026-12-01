package br.edu.unifor.missaomarte.model;

public interface Posicionavel {
    int getX();
    int getY();

    default boolean estaEm(int x, int y) {
        return getX() == x && getY() == y;
    }

    default boolean mesmaPosicao(Posicionavel outro) {
        return estaEm(outro.getX(), outro.getY());
    }
}
