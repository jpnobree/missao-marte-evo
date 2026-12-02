package br.edu.unifor.missaomarte.server.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "partidas")
public class PartidaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "jogador_id")
    private JogadorEntity jogador;

    @Column(nullable = false)
    private int pontos;

    @Column(nullable = false, length = 20)
    private String dificuldade;

    @Column(nullable = false, length = 20)
    private String modo;

    @Column(nullable = false)
    private int resgatados;

    @Column(nullable = false)
    private int movimentos;

    @Column(nullable = false)
    private long duracaoSegundos;

    @Column(nullable = false)
    private Instant registradaEm = Instant.now();

    public PartidaEntity() {}

    public PartidaEntity(JogadorEntity jogador, int pontos, String dificuldade, String modo,
                         int resgatados, int movimentos, long duracaoSegundos) {
        this.jogador = jogador;
        this.pontos = pontos;
        this.dificuldade = dificuldade;
        this.modo = modo;
        this.resgatados = resgatados;
        this.movimentos = movimentos;
        this.duracaoSegundos = duracaoSegundos;
    }

    public Long getId() { return id; }
    public JogadorEntity getJogador() { return jogador; }
    public int getPontos() { return pontos; }
    public String getDificuldade() { return dificuldade; }
    public String getModo() { return modo; }
    public int getResgatados() { return resgatados; }
    public int getMovimentos() { return movimentos; }
    public long getDuracaoSegundos() { return duracaoSegundos; }
    public Instant getRegistradaEm() { return registradaEm; }
}