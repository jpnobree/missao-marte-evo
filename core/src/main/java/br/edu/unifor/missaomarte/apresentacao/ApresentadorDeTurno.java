package br.edu.unifor.missaomarte.apresentacao;

import br.edu.unifor.missaomarte.model.Missao;
import br.edu.unifor.missaomarte.model.Passageiro;
import br.edu.unifor.missaomarte.service.ResultadoTurno;

/** Traduz o {@link ResultadoTurno} da regra do jogo em mensagem e efeito para a tela gráfica. */
public final class ApresentadorDeTurno {

    private ApresentadorDeTurno() {
    }

    public static Apresentacao apresentar(ResultadoTurno resultado, Missao missao, boolean moveu) {
        switch (resultado) {
            case RESGATE: {
                Passageiro p = missao.getUltimoResgatado();
                return new Apresentacao("Resgatou " + p.getNome() + "!  +" + p.getPontuacao() + " pts", Efeito.RESGATE);
            }
            case TODOS_A_BORDO: {
                Passageiro p = missao.getUltimoResgatado();
                return new Apresentacao("Resgatou " + p.getNome() + "!  Todos a bordo: volte à plataforma L (0,0)",
                        Efeito.TODOS_A_BORDO);
            }
            case COLISAO:
                return new Apresentacao("Colisão! Vidas restantes: " + missao.getNave().getVidas(), Efeito.COLISAO);
            case NAVE_DESTRUIDA:
                return new Apresentacao("Sua nave foi destruída.", Efeito.DERROTA);
            case SEM_COMBUSTIVEL:
                return new Apresentacao("Faltou combustível! A nave ficou à deriva.", Efeito.DERROTA);
            case VITORIA:
                return new Apresentacao("Pouso concluído com sucesso!", Efeito.VITORIA);
            case CONTINUA:
            default:
                return moveu ? new Apresentacao("", Efeito.PASSO) : Apresentacao.NADA;
        }
    }
}
