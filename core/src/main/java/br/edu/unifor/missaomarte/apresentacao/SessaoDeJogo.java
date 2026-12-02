package br.edu.unifor.missaomarte.apresentacao;

import br.edu.unifor.missaomarte.model.Missao;
import br.edu.unifor.missaomarte.model.ModoDeJogo;
import br.edu.unifor.missaomarte.service.PartidaService;
import br.edu.unifor.missaomarte.service.ResultadoTurno;

/**
 * Uma partida em andamento do ponto de vista da tela: recebe {@link Comando}s, chama a regra
 * ({@link PartidaService}) e devolve o que mostrar. Ao vencer, registra no ranking. Sem libGDX.
 */
public final class SessaoDeJogo {
    private final PartidaService servico;
    private Missao missao; // no modo Infinito é trocada pelo setor seguinte a cada pouso
    private boolean encerrada;
    private boolean venceu;
    private boolean recorde;
    private boolean registrada;
    private String avisoDoRanking = "";
    private long duracaoFinal = -1;

    public SessaoDeJogo(PartidaService servico, ConfiguracaoDePartida config) {
        this.servico = servico;
        this.missao = servico.novaMissao(config.pilotoOuPadrao(), config.dificuldade(), config.modo(), config.tamanho());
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

    /** A partida foi gravada no ranking (vitória, ou campanha do Infinito com pelo menos um setor concluído). */
    public boolean registrada() { return registrada; }

    /** A partida vale pontuação (vitória, ou Infinito com setor concluído), mesmo que o ranking local tenha falhado. */
    public boolean pontuou() { return registrada || !avisoDoRanking.isEmpty(); }

    public Apresentacao executar(Comando comando) {
        if (encerrada) return Apresentacao.NADA;
        int antesX = missao.getNave().getX();
        int antesY = missao.getNave().getY();
        ResultadoTurno resultado = servico.jogarTurno(missao, comando.dx(), comando.dy());
        boolean moveu = missao.getNave().getX() != antesX || missao.getNave().getY() != antesY;
        boolean infinito = missao.getModo() == ModoDeJogo.INFINITO;

        if (resultado == ResultadoTurno.VITORIA && infinito) {
            int concluido = missao.getSetor();
            missao = servico.proximoSetor(missao);
            return new Apresentacao("Setor " + concluido + " concluído! Setor " + missao.getSetor() + " · nível "
                    + PartidaService.nivelDoSetor(missao.getSetor()), Efeito.VITORIA);
        }
        if (resultado.encerraMissao()) {
            encerrada = true;
            duracaoFinal = missao.getDuracaoSegundos();
            venceu = resultado == ResultadoTurno.VITORIA;
            // No Infinito a campanha sempre acaba em queda; conta o que foi concluído até ali.
            if (venceu || (infinito && missao.getSetor() > 1)) registrar();
        }
        return ApresentadorDeTurno.apresentar(resultado, missao, moveu);
    }

    private void registrar() {
        try {
            recorde = servico.bateuRecorde(missao);
            servico.registrar(missao);
            registrada = true;
        } catch (RuntimeException e) {
            avisoDoRanking = "Não foi possível salvar o ranking: " + e.getMessage();
        }
    }
}
