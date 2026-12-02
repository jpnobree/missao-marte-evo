package br.edu.unifor.missaomarte.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Missao {
    private final String piloto;
    private final Dificuldade dificuldade;
    private final ModoDeJogo modo;
    private final Nave nave;
    private final int tamanhoMapa;
    private final List<Passageiro> passageiros = new ArrayList<>();
    private final List<Asteroide> asteroides = new ArrayList<>();
    private final List<Inimigo> inimigos = new ArrayList<>();
    private long inicio = System.currentTimeMillis();
    private int pontos;
    private int movimentos;
    private int turnosDosInimigos;
    private int resgatados;
    private Passageiro ultimoResgatado;
    // Modo Infinito: número do setor e o que já foi somado nos setores concluídos antes deste.
    private int setor = 1;
    private int pontosAnteriores;
    private int movimentosAnteriores;
    private int resgatadosAnteriores;

    public Missao(String piloto, Dificuldade dificuldade, Nave nave, int tamanhoMapa) {
        this(piloto, dificuldade, ModoDeJogo.CLASSICO, nave, tamanhoMapa);
    }

    public Missao(String piloto, Dificuldade dificuldade, ModoDeJogo modo, Nave nave, int tamanhoMapa) {
        this.piloto = piloto;
        this.dificuldade = dificuldade;
        this.modo = modo == null ? ModoDeJogo.CLASSICO : modo;
        this.nave = nave;
        this.tamanhoMapa = tamanhoMapa;
        this.pontos = dificuldade.getPontosIniciais();
    }

    /** Este setor continua a campanha de {@code anterior} (concluída): soma os totais e mantém o relógio. */
    public void continuarDe(Missao anterior) {
        setor = anterior.setor + 1;
        pontosAnteriores = anterior.pontosAnteriores + anterior.pontos;
        movimentosAnteriores = anterior.getMovimentosTotais();
        resgatadosAnteriores = anterior.getResgatadosTotais();
        inicio = anterior.inicio;
    }

    public int getSetor() { return setor; }

    /**
     * Pontuação que vai para o ranking. No Infinito é a soma dos setores concluídos (o setor em que a nave caiu não
     * conta); nos outros modos é o combustível que sobrou no pouso.
     */
    public int getPontuacaoFinal() { return modo == ModoDeJogo.INFINITO ? pontosAnteriores : pontos; }
    public int getMovimentosTotais() { return movimentosAnteriores + movimentos; }
    public int getResgatadosTotais() { return resgatadosAnteriores + resgatados; }

    public String getPiloto() { return piloto; }
    public Dificuldade getDificuldade() { return dificuldade; }
    public ModoDeJogo getModo() { return modo; }
    public Nave getNave() { return nave; }
    public int getTamanhoMapa() { return tamanhoMapa; }
    public List<Passageiro> getPassageiros() { return passageiros; }
    public List<Asteroide> getAsteroides() { return asteroides; }
    public List<Inimigo> getInimigos() { return inimigos; }
    public int getPontos() { return pontos; }
    public int getMovimentos() { return movimentos; }
    public int getResgatados() { return resgatados; }
    public Passageiro getUltimoResgatado() { return ultimoResgatado; }
    public long getDuracaoSegundos() { return (System.currentTimeMillis() - inicio) / 1000; }

    public void adicionarPassageiro(Passageiro p) { passageiros.add(p); }
    public void adicionarAsteroide(Asteroide a) { asteroides.add(a); }
    public void adicionarInimigo(Inimigo i) { inimigos.add(i); }

    public boolean todosResgatados() { return passageiros.isEmpty(); }

    /** O mapa vai de -tamanho a +tamanho nos dois eixos. */
    public boolean dentroDoMapa(int x, int y) {
        return Math.abs(x) <= tamanhoMapa && Math.abs(y) <= tamanhoMapa;
    }

    public void moverNave(int dx, int dy) {
        nave.mover(dx, dy);
        movimentos++;
    }

    public void consumirCombustivel() { pontos--; }

    public void consumirCombustivel(int quantidade) { pontos -= quantidade; }

    /** Na Caçada o perseguidor anda a cada {@value #PASSO_DO_CACADOR} turnos: a nave é mais rápida e consegue fugir. */
    public static final int PASSO_DO_CACADOR = 2;

    /**
     * Na Caçada, o caçador que acabou de bater na nave é repelido para o canto do mapa mais longe dela. Sem isso ele
     * voltava para a casa de onde veio, muitas vezes a de um tripulante, e ficava ali de guarda para sempre.
     */
    public void repelirCacador() {
        if (modo != ModoDeJogo.CACADA) return;
        int cx = nave.getX() > 0 ? -tamanhoMapa : tamanhoMapa;
        int cy = nave.getY() > 0 ? -tamanhoMapa : tamanhoMapa;
        for (Inimigo i : inimigos) {
            if (Math.abs(i.getX() - nave.getX()) + Math.abs(i.getY() - nave.getY()) <= 1) {
                i.mover(cx - i.getX(), cy - i.getY());
            }
        }
    }

    public void moverInimigos(Random r) {
        turnosDosInimigos++;
        for (Inimigo i : inimigos) {
            if (modo == ModoDeJogo.CACADA) {
                if (turnosDosInimigos % PASSO_DO_CACADOR == 0) i.perseguir(nave.getX(), nave.getY(), tamanhoMapa);
            } else {
                i.moverAleatorio(r, tamanhoMapa);
            }
        }
    }

    public boolean naveColidiu() {
        return asteroides.stream().anyMatch(nave::mesmaPosicao) || inimigos.stream().anyMatch(nave::mesmaPosicao);
    }

    public boolean resgatarNaPosicaoDaNave() {
        for (Passageiro p : passageiros) {
            if (nave.mesmaPosicao(p) && nave.embarcar(p)) {
                passageiros.remove(p);
                pontos += p.getPontuacao();
                resgatados++;
                ultimoResgatado = p;
                return true;
            }
        }
        return false;
    }
}