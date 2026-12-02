package br.edu.unifor.missaomarte.apresentacao;

/**
 * Campo de texto da tela de conta (usuário, senha, endereço do servidor), sem libGDX: guarda o texto, recusa o que
 * não cabe ou não é permitido e, se for senha, só mostra asteriscos.
 */
public final class CampoDeTexto {
    private final StringBuilder texto = new StringBuilder();
    private final int maximo;
    private final String permitidos; // null = qualquer caractere imprimível sem espaço
    private final boolean senha;

    public CampoDeTexto(int maximo, String permitidos, boolean senha) {
        this.maximo = maximo;
        this.permitidos = permitidos;
        this.senha = senha;
    }

    public void digitar(char c) {
        if (c <= 32 || c == 127 || texto.length() >= maximo) return;
        if (permitidos != null && permitidos.indexOf(c) < 0) return;
        texto.append(c);
    }

    public void apagarUltimo() {
        if (texto.length() > 0) texto.setLength(texto.length() - 1);
    }

    public void definir(String novo) {
        texto.setLength(0);
        if (novo != null) for (int i = 0; i < novo.length(); i++) digitar(novo.charAt(i));
    }

    public String texto() { return texto.toString(); }

    /** O que aparece na tela: a senha nunca é desenhada. */
    public String exibicao() {
        if (!senha) return texto.toString();
        StringBuilder s = new StringBuilder();
        for (int i = 0; i < texto.length(); i++) s.append('*');
        return s.toString();
    }

    public boolean vazio() { return texto.length() == 0; }

    /** Letras, números, _ e - (mesma regra do servidor para nomes de usuário). */
    public static final String USUARIO = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789_-";
}
