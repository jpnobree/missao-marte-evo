package br.edu.unifor.missaomarte.service;

import br.edu.unifor.missaomarte.model.*;
import br.edu.unifor.missaomarte.repository.RankingRepository;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Regras de uma partida, independentes de tela (console, libGDX) e de plataforma (desktop, Android).
 *
 * <p>Diferenças em relação a {@code solidexercicio10.service.PartidaService} (todas corrigem defeitos medidos no
 * código original; ver {@code docs/diferencas-em-relacao-a-versao-solid.md}):
 * <ul>
 *   <li>o mapa tem tamanho mínimo {@value #TAMANHO_MINIMO}, pois os passageiros e o inimigo nascem em posições fixas;</li>
 *   <li>asteroides nascem só em células livres (antes podiam cobrir um passageiro e tornar a missão impossível);</li>
 *   <li>a nave não sai do mapa: andar contra a borda vira um turno sem movimento.</li>
 * </ul>
 */
public class PartidaService {
    public static final int TAMANHO_MINIMO = 3;
    public static final int TAMANHO_MAXIMO = 50;

    private final RankingRepository ranking;
    private final Random random;

    public PartidaService(RankingRepository ranking, Random random) {
        this.ranking = ranking;
        this.random = random;
    }

    public Missao novaMissao(String piloto, Dificuldade dif, int tamanhoMapa) {
        return novaMissao(piloto, dif, ModoDeJogo.CLASSICO, tamanhoMapa);
    }

    public Missao novaMissao(String piloto, Dificuldade dif, ModoDeJogo modo, int tamanhoMapa) {
        if (tamanhoMapa < TAMANHO_MINIMO || tamanhoMapa > TAMANHO_MAXIMO) {
            throw new IllegalArgumentException("O tamanho do mapa deve ficar entre " + TAMANHO_MINIMO
                    + " e " + TAMANHO_MAXIMO + ", mas foi " + tamanhoMapa);
        }
        ModoDeJogo modoEfetivo = modo == null ? ModoDeJogo.CLASSICO : modo;
        Missao missao = new Missao(piloto, dif, modoEfetivo, new Nave("A-1", dif.getCapacidadeNave()), tamanhoMapa);
        missao.adicionarPassageiro(new Professor("Prof. Silva", 2, 2));
        missao.adicionarPassageiro(new Engenheiro("Eng. Souza", -2, 1));
        missao.adicionarPassageiro(new Astronauta("Astro. Yuri", 1, -2));
        missao.adicionarPassageiro(new Engenheiro("Eng. Ana", -1, -2));
        missao.adicionarPassageiro(new Astronauta("Astro. Bob", 2, -1));
        missao.adicionarInimigo(new Inimigo(3, -1));

        List<int[]> livres = new ArrayList<>();
        for (int y = -tamanhoMapa; y <= tamanhoMapa; y++) {
            for (int x = -tamanhoMapa; x <= tamanhoMapa; x++) {
                if (!celulaOcupada(missao, x, y)) livres.add(new int[]{x, y});
            }
        }
        Collections.shuffle(livres, random);
        int extras = (modoEfetivo == ModoDeJogo.RELAMPAGO) ? 2 : 0;
        int quantidade = Math.min(dif.getQtdAsteroides() + extras, livres.size());
        for (int i = 0; i < quantidade; i++) {
            missao.adicionarAsteroide(new Asteroide(livres.get(i)[0], livres.get(i)[1]));
        }
        return missao;
    }

    /** A plataforma de pouso, os passageiros e o inimigo inicial têm lugar reservado. */
    private static boolean celulaOcupada(Missao missao, int x, int y) {
        if (x == 0 && y == 0) return true;
        for (Passageiro p : missao.getPassageiros()) if (p.estaEm(x, y)) return true;
        for (Inimigo i : missao.getInimigos()) if (i.estaEm(x, y)) return true;
        return false;
    }

    public ResultadoTurno jogarTurno(Missao missao, int dx, int dy) {
        boolean fasePouso = missao.todosResgatados();
        if ((dx != 0 || dy != 0) && !missao.dentroDoMapa(missao.getNave().getX() + dx, missao.getNave().getY() + dy)) {
            dx = 0;
            dy = 0;
        }
        if (dx != 0 || dy != 0) {
            missao.moverNave(dx, dy);
            if (fasePouso) {
                missao.consumirCombustivel();
                if (missao.getPontos() <= 0) return ResultadoTurno.SEM_COMBUSTIVEL;
            }
        }

        missao.moverInimigos(random);

        if (missao.naveColidiu()) {
            missao.getNave().perderVida();
            if (missao.getNave().getVidas() == 0) return ResultadoTurno.NAVE_DESTRUIDA;
            missao.getNave().voltarParaBase();
            return ResultadoTurno.COLISAO;
        }

        if (fasePouso) {
            return missao.getNave().estaEm(0, 0) ? ResultadoTurno.VITORIA : ResultadoTurno.CONTINUA;
        }
        boolean resgatou = missao.resgatarNaPosicaoDaNave();
        if (missao.todosResgatados()) return ResultadoTurno.TODOS_A_BORDO;
        return resgatou ? ResultadoTurno.RESGATE : ResultadoTurno.CONTINUA;
    }

    public boolean bateuRecorde(Missao missao) {
        List<RankingEntry> lista = ranking.listarOrdenado();
        return !lista.isEmpty() && missao.getPontos() > lista.get(0).getPontos();
    }

    public void registrar(Missao missao) {
        String dataHora = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        ranking.salvar(new RankingEntry(missao.getPiloto(), missao.getPontos(), dataHora, missao.getResgatados(),
                missao.getDificuldade().name(), missao.getDuracaoSegundos(), missao.getMovimentos()));
    }

    public List<RankingEntry> top(int n) {
        List<RankingEntry> lista = ranking.listarOrdenado();
        return lista.subList(0, Math.min(n, lista.size()));
    }

    public boolean resetarRanking() {
        return ranking.resetar();
    }
}
