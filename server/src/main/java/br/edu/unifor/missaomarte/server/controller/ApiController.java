package br.edu.unifor.missaomarte.server.controller;

import br.edu.unifor.missaomarte.server.dto.*;
import br.edu.unifor.missaomarte.server.entity.JogadorEntity;
import br.edu.unifor.missaomarte.server.entity.PartidaEntity;
import br.edu.unifor.missaomarte.server.repository.PartidaRepository;
import br.edu.unifor.missaomarte.server.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class ApiController {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").withZone(ZoneOffset.UTC);

    private final AuthService auth;
    private final PartidaRepository partidas;

    public ApiController(AuthService auth, PartidaRepository partidas) {
        this.auth = auth;
        this.partidas = partidas;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "ok");
    }

    @PostMapping("/auth/cadastro")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse cadastrar(@Valid @RequestBody AuthRequest request) {
        return auth.cadastrar(request);
    }

    @PostMapping("/auth/login")
    public AuthResponse login(@Valid @RequestBody AuthRequest request) {
        return auth.login(request);
    }

    @PostMapping("/partidas")
    @ResponseStatus(HttpStatus.CREATED)
    public PartidaResponse registrarPartida(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @Valid @RequestBody PartidaRequest request) {
        JogadorEntity jogador = auth.exigirAutenticado(authorization);
        PartidaEntity salva = partidas.save(new PartidaEntity(
                jogador,
                request.pontos(),
                request.dificuldade(),
                request.modo(),
                request.resgatados(),
                request.movimentos(),
                request.duracaoSegundos()
        ));
        return paraDto(salva);
    }

    @GetMapping("/partidas/minhas")
    public List<PartidaResponse> minhasPartidas(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestParam(required = false) String modo,
            @RequestParam(required = false) String dificuldade) {
        JogadorEntity jogador = auth.exigirAutenticado(authorization);
        PageRequest pagina = PageRequest.of(0, 10);
        List<PartidaEntity> lista = modo != null && dificuldade != null
                ? partidas.listarHistorico(jogador, modo, dificuldade, pagina)
                : partidas.findByJogadorOrderByRegistradaEmDesc(jogador, pagina);
        return lista.stream().map(this::paraDto).toList();
    }

    @GetMapping("/ranking")
    public List<PartidaResponse> rankingGlobal(
            @RequestParam(required = false) String modo,
            @RequestParam(required = false) String dificuldade) {
        PageRequest pagina = PageRequest.of(0, 10);
        List<PartidaEntity> lista = modo != null && dificuldade != null
                ? partidas.listarRanking(modo, dificuldade, pagina)
                : partidas.listarRankingGlobal(pagina); // sem filtro: todos os modos (compatível com versões antigas)
        return lista.stream().map(this::paraDto).toList();
    }

    private PartidaResponse paraDto(PartidaEntity p) {
        return new PartidaResponse(
                p.getId(),
                p.getJogador().getUsuario(),
                p.getPontos(),
                p.getDificuldade(),
                p.getModo(),
                p.getResgatados(),
                p.getMovimentos(),
                p.getDuracaoSegundos(),
                FMT.format(p.getRegistradaEm())
        );
    }
}