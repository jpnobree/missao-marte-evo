package br.edu.unifor.missaomarte.apresentacao;

import br.edu.unifor.missaomarte.model.Missao;
import br.edu.unifor.missaomarte.service.PartidaService;
import br.edu.unifor.missaomarte.service.ResultadoTurno;

/**
 * Uma partida em andamento do ponto de vista da tela: recebe {@link Comando}s, chama a regra
 * ({@link PartidaService}) e devolve o que mostrar. Ao vencer, registra no ranking. Sem libGDX.
 */
public final class SessaoDeJogo {
    private final PartidaService servico;
    private final Missao missao;
    private boolean encerrada;
    private boolean venceu;
    private boolean recorde;
    private String avisoDoRanking = "";
    private long duracaoFinal = -1;

    public SessaoDeJogo(PartidaService servico, ConfiguracaoDePartida config) {
        this.servico = servico;
        this.missao = servico.novaMissao(config.pilotoOuPadrao(), config.dificuldade(), config.tamanho());
    }

    public Missao missao() { return missao; }

    public boolean encerrada() { return encerrada; }

    /** Segundos de partida; para de contar quando a missão termina (a tela de resultado não deve ver o tempo andar). */
    public long duracaoSegundos() {
        return duracaoFinal >= 0 ? duracaoFinal : missao.getDuracaoSegundos();
    }

    public boolean venceu() { return venceu; }

    /** A pontuação final superou o melhor registro anterior. */
    public boolean bateuRecorde() { return recorde; }

    /** Texto de problema ao gravar o ranking; vazio se deu certo. */
    public String avisoDoRanking() { return avisoDoRanking; }

    public Apresentacao executar(Comando comando) {
        if (encerrada) return Apresentacao.NADA;
        int antesX = missao.getNave().getX();
        int antesY = missao.getNave().getY();
        ResultadoTurno resultado = servico.jogarTurno(missao, comando.dx(), comando.dy());
        boolean moveu = missao.getNave().getX() != antesX || missao.getNave().getY() != antesY;
        if (resultado.encerraMissao()) {
            encerrada = true;
            duracaoFinal = missao.getDuracaoSegundos();
            if (resultado == ResultadoTurno.VITORIA) {
                venceu = true;
                registrarVitoria();
            }
        }
        return ApresentadorDeTurno.apresentar(resultado, missao, moveu);
    }

    private void registrarVitoria() {
        try {
            recorde = servico.bateuRecorde(missao);
            servico.registrar(missao);
        } catch (RuntimeException e) {
            avisoDoRanking = "Não foi possível salvar o ranking: " + e.getMessage();
        }
    }
}
