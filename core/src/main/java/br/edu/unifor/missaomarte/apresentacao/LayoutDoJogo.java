package br.edu.unifor.missaomarte.apresentacao;

import java.util.Optional;

/**
 * Geometria da tela de jogo em um mundo virtual de 1280x720 (paisagem, pensado para celular): barra de status no
 * topo, mapa quadrado ocupando o resto da altura no centro e D-pad translúcido à esquerda do mapa. Não usa libGDX, então dá para testar sem abrir janela.
 */
public final class LayoutDoJogo {
    public static final float LARGURA = 1280f;
    public static final float ALTURA = 720f;
    public static final float CELULA_MAXIMA = 96f;

    public static final float ALTURA_BARRA = 56f;
    private static final float AREA_MAPA_LADO = ALTURA - ALTURA_BARRA - 16f;
    private static final float AREA_MAPA_X = (LARGURA - AREA_MAPA_LADO) / 2f;
    private static final float AREA_MAPA_Y = 8f;

    private final int tamanhoMapa;
    private final float celula;
    private final float mapaX;
    private final float mapaY;

    public final Retangulo barra = new Retangulo(0f, ALTURA - ALTURA_BARRA, LARGURA, ALTURA_BARRA);
    public final Retangulo botaoCima;
    public final Retangulo botaoBaixo;
    public final Retangulo botaoEsquerda;
    public final Retangulo botaoDireita;
    public final Retangulo botaoEsperar;
    public final Retangulo botaoMenu = new Retangulo(1188f, 672f, 80f, 40f);
    public final Retangulo botaoSom = new Retangulo(1100f, 672f, 80f, 40f);

    public LayoutDoJogo(int tamanhoMapa) {
        if (tamanhoMapa < 1) throw new IllegalArgumentException("tamanhoMapa deve ser positivo");
        this.tamanhoMapa = tamanhoMapa;
        int celulas = 2 * tamanhoMapa + 1;
        this.celula = Math.min(CELULA_MAXIMA, (float) Math.floor(AREA_MAPA_LADO / celulas));
        float lado = celula * celulas;
        this.mapaX = AREA_MAPA_X + (AREA_MAPA_LADO - lado) / 2f;
        this.mapaY = AREA_MAPA_Y + (AREA_MAPA_LADO - lado) / 2f;

        float cx = 158f, cy = 160f, b = 96f, folga = 4f; // à esquerda do mapa, sob o polegar esquerdo
        botaoCima = new Retangulo(cx - b / 2, cy + b / 2 + folga, b, b);
        botaoBaixo = new Retangulo(cx - b / 2, cy - b / 2 - folga - b, b, b);
        botaoEsquerda = new Retangulo(cx - b / 2 - folga - b, cy - b / 2, b, b);
        botaoDireita = new Retangulo(cx + b / 2 + folga, cy - b / 2, b, b);
        botaoEsperar = new Retangulo(cx - b / 2, cy - b / 2, b, b);
    }

    public int tamanhoMapa() { return tamanhoMapa; }

    /** Lado de uma célula do mapa, em unidades do mundo virtual. */
    public float celula() { return celula; }

    public float mapaX() { return mapaX; }

    public float mapaY() { return mapaY; }

    public float mapaLado() { return celula * (2 * tamanhoMapa + 1); }

    /** Centro (mundo) da célula de coordenada de jogo {@code gx}. */
    public float centroX(int gx) { return mapaX + (gx + tamanhoMapa + 0.5f) * celula; }

    public float centroY(int gy) { return mapaY + (gy + tamanhoMapa + 0.5f) * celula; }

    /** Botão do D-pad sob o toque, se houver. */
    public Optional<Comando> comandoDoPainel(float wx, float wy) {
        if (botaoCima.contem(wx, wy)) return Optional.of(Comando.CIMA);
        if (botaoBaixo.contem(wx, wy)) return Optional.of(Comando.BAIXO);
        if (botaoEsquerda.contem(wx, wy)) return Optional.of(Comando.ESQUERDA);
        if (botaoDireita.contem(wx, wy)) return Optional.of(Comando.DIREITA);
        if (botaoEsperar.contem(wx, wy)) return Optional.of(Comando.ESPERAR);
        return Optional.empty();
    }

    /**
     * Toque no mapa: a nave anda na direção do ponto tocado (eixo mais distante vence); tocar na própria nave
     * espera um turno. Toque fora do mapa não faz nada.
     */
    public Optional<Comando> comandoDoToqueNoMapa(float wx, float wy, int naveX, int naveY) {
        float lado = mapaLado();
        if (wx < mapaX || wx >= mapaX + lado || wy < mapaY || wy >= mapaY + lado) return Optional.empty();
        int gx = (int) Math.floor((wx - mapaX) / celula) - tamanhoMapa;
        int gy = (int) Math.floor((wy - mapaY) / celula) - tamanhoMapa;
        int dx = gx - naveX;
        int dy = gy - naveY;
        if (dx == 0 && dy == 0) return Optional.of(Comando.ESPERAR);
        if (Math.abs(dx) >= Math.abs(dy)) return Optional.of(dx > 0 ? Comando.DIREITA : Comando.ESQUERDA);
        return Optional.of(dy > 0 ? Comando.CIMA : Comando.BAIXO);
    }
}
