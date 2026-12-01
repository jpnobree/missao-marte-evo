package br.edu.unifor.missaomarte.apresentacao;

/** O que o jogador pode pedir em um turno, qualquer que seja o controle (teclado, D-pad na tela, toque no mapa). */
public enum Comando {
    CIMA(0, 1), BAIXO(0, -1), ESQUERDA(-1, 0), DIREITA(1, 0), ESPERAR(0, 0);

    private final int dx;
    private final int dy;

    Comando(int dx, int dy) {
        this.dx = dx;
        this.dy = dy;
    }

    /** Deslocamento em x; o eixo y do jogo cresce para cima, como o do libGDX. */
    public int dx() { return dx; }

    public int dy() { return dy; }
}
