package br.edu.unifor.missaomarte.apresentacao;

/** Faz um sprite deslizar até a posição alvo em velocidade constante (só desenho; a regra já andou na hora). */
public final class AnimadorDePosicao {
    private float x;
    private float y;
    private float alvoX;
    private float alvoY;
    private final float velocidade;

    public AnimadorDePosicao(float x, float y, float velocidade) {
        this.x = x;
        this.y = y;
        this.alvoX = x;
        this.alvoY = y;
        this.velocidade = velocidade;
    }

    public float x() { return x; }

    public float y() { return y; }

    public void irPara(float novoX, float novoY) {
        alvoX = novoX;
        alvoY = novoY;
    }

    /** Vai direto, sem deslizar (ex.: nave empurrada de volta depois de uma colisão). */
    public void teleportar(float novoX, float novoY) {
        x = alvoX = novoX;
        y = alvoY = novoY;
    }

    public boolean chegou() { return x == alvoX && y == alvoY; }

    public void atualizar(float delta) {
        float dx = alvoX - x;
        float dy = alvoY - y;
        float distancia = (float) Math.sqrt(dx * dx + dy * dy);
        float passo = velocidade * delta;
        if (distancia <= passo) {
            x = alvoX;
            y = alvoY;
        } else {
            x += dx / distancia * passo;
            y += dy / distancia * passo;
        }
    }
}
