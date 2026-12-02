package br.edu.unifor.missaomarte.server.service;

import br.edu.unifor.missaomarte.server.dto.AuthRequest;
import br.edu.unifor.missaomarte.server.dto.AuthResponse;
import br.edu.unifor.missaomarte.server.entity.JogadorEntity;
import br.edu.unifor.missaomarte.server.repository.JogadorRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.security.SecureRandom;
import java.util.Base64;

@Service
public class AuthService {
    private final JogadorRepository jogadores;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    private final SecureRandom secureRandom = new SecureRandom();

    public AuthService(JogadorRepository jogadores) {
        this.jogadores = jogadores;
    }

    @Transactional
    public AuthResponse cadastrar(AuthRequest req) {
        String nome = req.usuario().trim();
        if (jogadores.existsByUsuarioIgnoreCase(nome)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Piloto já cadastrado");
        }
        JogadorEntity novo = new JogadorEntity(nome, encoder.encode(req.senha()));
        novo.setTokenAtual(gerarToken());
        jogadores.save(novo);
        return new AuthResponse(novo.getUsuario(), novo.getTokenAtual());
    }

    @Transactional
    public AuthResponse login(AuthRequest req) {
        JogadorEntity jogador = jogadores.findByUsuarioIgnoreCase(req.usuario().trim())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuário ou senha inválidos"));
        if (!encoder.matches(req.senha(), jogador.getSenhaHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuário ou senha inválidos");
        }
        jogador.setTokenAtual(gerarToken());
        jogadores.save(jogador);
        return new AuthResponse(jogador.getUsuario(), jogador.getTokenAtual());
    }

    @Transactional(readOnly = true)
    public JogadorEntity exigirAutenticado(String authorizationHeader) {
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token ausente");
        }
        String token = authorizationHeader.substring(7).trim();
        if (token.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token inválido");
        }
        return jogadores.findByTokenAtual(token)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sessão expirada ou inválida"));
    }

    private String gerarToken() {
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}