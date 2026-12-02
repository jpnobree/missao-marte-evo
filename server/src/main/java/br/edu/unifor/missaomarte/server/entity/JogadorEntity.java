package br.edu.unifor.missaomarte.server.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "jogadores")
public class JogadorEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String usuario;

    @Column(nullable = false, length = 100)
    private String senhaHash;

    @Column(length = 80, unique = true)
    private String tokenAtual;

    @Column(nullable = false)
    private Instant criadoEm = Instant.now();

    public JogadorEntity() {}

    public JogadorEntity(String usuario, String senhaHash) {
        this.usuario = usuario;
        this.senhaHash = senhaHash;
    }

    public Long getId() { return id; }
    public String getUsuario() { return usuario; }
    public String getSenhaHash() { return senhaHash; }
    public String getTokenAtual() { return tokenAtual; }
    public void setTokenAtual(String tokenAtual) { this.tokenAtual = tokenAtual; }
    public Instant getCriadoEm() { return criadoEm; }
}