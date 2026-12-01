package br.edu.unifor.missaomarte.apresentacao;

/** Clarão vermelho que some sozinho depois de uma colisão. */
public final class FlashDeColisao {
    private final float duracao;
    private float restante;

    public FlashDeColisao(float duracao) {
        this.duracao = duracao;
    }

    public void disparar() { restante = duracao; }

    public void atualizar(float delta) { restante = Math.max(0f, restante - delta); }

    /** Opacidade atual (1 no disparo, 0 quando acaba). */
    public float alfa() { return duracao <= 0 ? 0f : restante / duracao; }

    public boolean ativo() { return restante > 0f; }
}
