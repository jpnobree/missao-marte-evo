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
 *   <li>passageiros e inimigo nascem em células sorteadas em todo o mapa; os passageiros sempre alcançáveis a partir
 *   da base e o inimigo a pelo menos 3 passos dela;</li>
 *   <li>colisão tira uma vida e empurra a nave de volta à casa de onde veio (não a leva para a base);</li>
 *   <li>asteroides nascem só em células livres (antes podiam cobrir um passageiro e tornar a missão impossível);</li>
 *   <li>a nave não sai do mapa: andar contra a borda vira um turno sem movimento;</li>
 *   <li>modo Infinito: cada pouso abre um setor novo ({@link #proximoSetor}), mais difícil a cada
 *   {@value #SETORES_POR_NIVEL} setores.</li>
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
        povoar(missao);
        return missao;
    }

    /** Setores concluídos no modo Infinito para subir um nível de dificuldade. */
    public static final int SETORES_POR_NIVEL = 2;

    /** Nível de dificuldade do setor (1, 1, 2, 2, 3, ...). */
    public static int nivelDoSetor(int setor) {
        return 1 + (setor - 1) / SETORES_POR_NIVEL;
    }

    /**
     * Modo Infinito: monta o setor seguinte a uma missão vencida. A nave volta à base com as vidas que tinha, o
     * combustível recomeça e a pontuação, os movimentos e o tempo continuam somando.
     */
    public Missao proximoSetor(Missao anterior) {
        if (anterior.getModo() != ModoDeJogo.INFINITO) {
            throw new IllegalStateException("Só o modo Infinito tem setor seguinte");
        }
        Dificuldade dif = anterior.getDificuldade();
        Missao missao = new Missao(anterior.getPiloto(), dif, ModoDeJogo.INFINITO,
                new Nave("A-1", dif.getCapacidadeNave(), anterior.getNave().getVidas()), anterior.getTamanhoMapa());
        missao.continuarDe(anterior);
        povoar(missao);
        return missao;
    }

    /**
     * Sorteia inimigos, passageiros e asteroides. A cada nível do Infinito entram +2 asteroides e, a cada 2 níveis,
     * +1 inimigo (nível 1 = regras normais).
     */
    private void povoar(Missao missao) {
        int tamanhoMapa = missao.getTamanhoMapa();
        int nivel = missao.getModo() == ModoDeJogo.INFINITO ? nivelDoSetor(missao.getSetor()) : 1;
        int qtdInimigos = 1 + (nivel - 1) / 2;
        int qtdAsteroides = missao.getDificuldade().getQtdAsteroides() + 2 * (nivel - 1);

        // Inimigos sorteados a pelo menos 3 passos da base, para não acertarem a nave logo no primeiro turno.
        List<int[]> longe = new ArrayList<>();
        for (int y = -tamanhoMapa; y <= tamanhoMapa; y++) {
            for (int x = -tamanhoMapa; x <= tamanhoMapa; x++) {
                if (Math.abs(x) + Math.abs(y) >= 3) longe.add(new int[]{x, y});
            }
        }
        Collections.shuffle(longe, random);
        for (int i = 0; i < Math.min(qtdInimigos, longe.size()); i++) {
            missao.adicionarInimigo(new Inimigo(longe.get(i)[0], longe.get(i)[1]));
        }

        List<int[]> livres = new ArrayList<>();
        for (int y = -tamanhoMapa; y <= tamanhoMapa; y++) {
            for (int x = -tamanhoMapa; x <= tamanhoMapa; x++) {
                if (!celulaOcupada(missao, x, y)) livres.add(new int[]{x, y});
            }
        }
        // No máximo metade das células que sobram vira asteroide: setores avançados num mapa pequeno ficam cheios,
        // mas ainda dá para sortear um arranjo em que todos os passageiros são alcançáveis.
        int quantidade = Math.min(qtdAsteroides, (livres.size() - 5) / 2);
        // Passageiros nas 5 primeiras células sorteadas, asteroides nas seguintes; sorteia de novo se algum
        // passageiro ficar cercado por asteroides.
        do {
            Collections.shuffle(livres, random);
        } while (!todosAlcancaveis(livres, quantidade, tamanhoMapa));

        missao.adicionarPassageiro(new Professor("Prof. Silva", livres.get(0)[0], livres.get(0)[1]));
        missao.adicionarPassageiro(new Engenheiro("Eng. Souza", livres.get(1)[0], livres.get(1)[1]));
        missao.adicionarPassageiro(new Astronauta("Astro. Yuri", livres.get(2)[0], livres.get(2)[1]));
        missao.adicionarPassageiro(new Engenheiro("Eng. Ana", livres.get(3)[0], livres.get(3)[1]));
        missao.adicionarPassageiro(new Astronauta("Astro. Bob", livres.get(4)[0], livres.get(4)[1]));
        for (int i = 5; i < 5 + quantidade; i++) {
            missao.adicionarAsteroide(new Asteroide(livres.get(i)[0], livres.get(i)[1]));
        }
    }

    /** Busca em largura a partir da base: os 5 passageiros precisam ser alcançáveis sem passar por asteroides. */
    private static boolean todosAlcancaveis(List<int[]> livres, int asteroides, int tamanho) {
        int lado = 2 * tamanho + 1;
        boolean[] bloqueada = new boolean[lado * lado];
        boolean[] visitada = new boolean[lado * lado];
        for (int i = 5; i < 5 + asteroides; i++) {
            bloqueada[(livres.get(i)[1] + tamanho) * lado + livres.get(i)[0] + tamanho] = true;
        }
        java.util.ArrayDeque<int[]> fila = new java.util.ArrayDeque<>();
        fila.add(new int[]{0, 0});
        visitada[tamanho * lado + tamanho] = true;
        while (!fila.isEmpty()) {
            int[] c = fila.poll();
            int[][] vizinhos = {{c[0] + 1, c[1]}, {c[0] - 1, c[1]}, {c[0], c[1] + 1}, {c[0], c[1] - 1}};
            for (int[] v : vizinhos) {
                if (Math.abs(v[0]) > tamanho || Math.abs(v[1]) > tamanho) continue;
                int k = (v[1] + tamanho) * lado + v[0] + tamanho;
                if (bloqueada[k] || visitada[k]) continue;
                visitada[k] = true;
                fila.add(v);
            }
        }
        for (int i = 0; i < 5; i++) {
            if (!visitada[(livres.get(i)[1] + tamanho) * lado + livres.get(i)[0] + tamanho]) return false;
        }
        return true;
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
        Nave nave = missao.getNave();
        int antesX = nave.getX(), antesY = nave.getY();
        List<int[]> inimigosAntes = new ArrayList<>();
        for (Inimigo i : missao.getInimigos()) inimigosAntes.add(new int[]{i.getX(), i.getY()});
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

        // Testa antes e depois de os inimigos andarem: senão nave e inimigo trocam de casa e se atravessam.
        boolean bateu = missao.naveColidiu();
        missao.moverInimigos(random);
        bateu = bateu || missao.naveColidiu();

        if (bateu) {
            nave.perderVida();
            if (nave.getVidas() == 0) return ResultadoTurno.NAVE_DESTRUIDA;
            // A nave é empurrada de volta para a casa onde estava no começo do turno (não para a base), e o
            // inimigo que entrou nessa casa recua, para a nave não levar outro dano parada no mesmo lugar.
            nave.mover(antesX - nave.getX(), antesY - nave.getY());
            for (int k = 0; k < missao.getInimigos().size(); k++) {
                Inimigo i = missao.getInimigos().get(k);
                if (i.mesmaPosicao(nave)) i.mover(inimigosAntes.get(k)[0] - i.getX(), inimigosAntes.get(k)[1] - i.getY());
            }
            missao.repelirCacador();
            return ResultadoTurno.COLISAO;
        }

        if (fasePouso) {
            return missao.getNave().estaEm(0, 0) ? ResultadoTurno.VITORIA : ResultadoTurno.CONTINUA;
        }
        boolean resgatou = missao.resgatarNaPosicaoDaNave();
        if (missao.todosResgatados()) return ResultadoTurno.TODOS_A_BORDO;
        return resgatou ? ResultadoTurno.RESGATE : ResultadoTurno.CONTINUA;
    }

    /** Recorde dentro do mesmo modo e dificuldade: cada combinação tem o seu ranking. */
    public boolean bateuRecorde(Missao missao) {
        List<RankingEntry> lista = top(1, missao.getModo(), missao.getDificuldade());
        return !lista.isEmpty() && missao.getPontuacaoFinal() > lista.get(0).getPontos();
    }

    public void registrar(Missao missao) {
        String dataHora = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        ranking.salvar(new RankingEntry(missao.getPiloto(), missao.getPontuacaoFinal(), dataHora,
                missao.getResgatadosTotais(), missao.getDificuldade().name(), missao.getDuracaoSegundos(),
                missao.getMovimentosTotais(), missao.getModo().name()));
    }

    /** Os {@code n} melhores de um modo e dificuldade. */
    public List<RankingEntry> top(int n, ModoDeJogo modo, Dificuldade dificuldade) {
        List<RankingEntry> lista = new ArrayList<>();
        for (RankingEntry e : ranking.listarOrdenado()) {
            if (e.getModo().equals(modo.name()) && e.getDificuldade().equals(dificuldade.name())) lista.add(e);
            if (lista.size() == n) break;
        }
        return lista;
    }

    public List<RankingEntry> top(int n) {
        List<RankingEntry> lista = ranking.listarOrdenado();
        return lista.subList(0, Math.min(n, lista.size()));
    }

    public boolean resetarRanking() {
        return ranking.resetar();
    }
}
