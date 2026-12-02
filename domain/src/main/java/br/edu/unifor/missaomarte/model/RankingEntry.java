package br.edu.unifor.missaomarte.model;

public class RankingEntry implements Comparable<RankingEntry> {
    private final String nomeJogador;
    private final int pontos;
    private final String dataHora;
    private final int passageirosColetados;
    private final String dificuldade;
    private final long duracaoSegundos;
    private final int movimentos;
    private final String modo;

    /** Registros antigos (sem modo) eram todos do modo Clássico. */
    public RankingEntry(String nomeJogador, int pontos, String dataHora, int passageirosColetados, String dificuldade, long duracaoSegundos, int movimentos) {
        this(nomeJogador, pontos, dataHora, passageirosColetados, dificuldade, duracaoSegundos, movimentos, ModoDeJogo.CLASSICO.name());
    }

    public RankingEntry(String nomeJogador, int pontos, String dataHora, int passageirosColetados, String dificuldade, long duracaoSegundos, int movimentos, String modo) {
        this.modo = modo;
        this.nomeJogador = nomeJogador;
        this.pontos = pontos;
        this.dataHora = dataHora;
        this.passageirosColetados = passageirosColetados;
        this.dificuldade = dificuldade;
        this.duracaoSegundos = duracaoSegundos;
        this.movimentos = movimentos;
    }

    public String getNomeJogador() { return nomeJogador; }
    public int getPontos() { return pontos; }
    public String getDataHora() { return dataHora; }
    public int getPassageirosColetados() { return passageirosColetados; }
    public String getDificuldade() { return dificuldade; }
    public long getDuracaoSegundos() { return duracaoSegundos; }
    public int getMovimentos() { return movimentos; }
    public String getModo() { return modo; }

    @Override
    public int compareTo(RankingEntry o) {
        return Integer.compare(o.pontos, pontos);
    }
}
