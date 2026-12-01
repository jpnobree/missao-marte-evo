package br.edu.unifor.missaomarte.apresentacao;

/** Retângulo em coordenadas do mundo virtual (origem embaixo à esquerda). */
public final class Retangulo {
    public final float x;
    public final float y;
    public final float largura;
    public final float altura;

    public Retangulo(float x, float y, float largura, float altura) {
        this.x = x;
        this.y = y;
        this.largura = largura;
        this.altura = altura;
    }

    public boolean contem(float px, float py) {
        return px >= x && px <= x + largura && py >= y && py <= y + altura;
    }

    public float centroX() { return x + largura / 2f; }

    public float centroY() { return y + altura / 2f; }
}
