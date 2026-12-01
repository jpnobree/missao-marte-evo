package br.edu.unifor.missaomarte.apresentacao;

/** Como mostrar o resultado de um turno: texto curto e efeito. */
public final class Apresentacao {
    public static final Apresentacao NADA = new Apresentacao("", Efeito.NENHUM);

    private final String mensagem;
    private final Efeito efeito;

    public Apresentacao(String mensagem, Efeito efeito) {
        this.mensagem = mensagem;
        this.efeito = efeito;
    }

    public String mensagem() { return mensagem; }

    public Efeito efeito() { return efeito; }
}
