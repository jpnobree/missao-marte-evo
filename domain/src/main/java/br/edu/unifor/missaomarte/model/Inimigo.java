package br.edu.unifor.missaomarte.model;

import java.util.Random;

public class Inimigo extends EntidadeMapa implements Movel {
    public Inimigo(int x, int y) {
        super(x, y);
    }

    @Override
    public void mover(int dx, int dy) {
        x += dx;
        y += dy;
    }

    public void moverAleatorio(Random r, int limite) {
        int dx = r.nextInt(3) - 1;
        int dy = r.nextInt(3) - 1;
        mover(Math.abs(x + dx) <= limite ? dx : 0, Math.abs(y + dy) <= limite ? dy : 0);
    }

    /**
     * Anda 1 casa em direção ao alvo, só na horizontal ou só na vertical (pelo eixo mais distante), como a nave.
     * Antes andava nos dois eixos ao mesmo tempo (diagonal) e alcançava a nave sempre: a Caçada era invencível.
     */
    public void perseguir(int alvoX, int alvoY, int limite) {
        int dx = alvoX - x, dy = alvoY - y;
        if (dx == 0 && dy == 0) return;
        if (Math.abs(dx) >= Math.abs(dy)) mover(Integer.signum(dx), 0);
        else mover(0, Integer.signum(dy)); // o alvo (a nave) está dentro do mapa, então o passo também fica
    }
}