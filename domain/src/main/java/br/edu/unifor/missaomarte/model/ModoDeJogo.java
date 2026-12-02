package br.edu.unifor.missaomarte.model;

/**
 * Modos de partida disponíveis (evolução própria do projeto).
 * <ul>
 *   <li>{@link #CLASSICO}: regras originais, inimigo com patrulha aleatória.</li>
 *   <li>{@link #CACADA}: inimigo perseguidor que avança 1 casa em direção à nave a cada 2 turnos.</li>
 *   <li>{@link #INFINITO}: ao pousar, começa outro setor; a cada 2 setores entram mais asteroides e inimigos.</li>
 * </ul>
 */
public enum ModoDeJogo {
    CLASSICO("Clássico", "Regras originais e inimigo em patrulha aleatória"),
    CACADA("Caçada", "Inimigo persegue a nave a cada 2 turnos"),
    INFINITO("Infinito", "Setores em sequência; a cada 2 fica mais difícil");

    private final String rotulo;
    private final String descricao;

    ModoDeJogo(String rotulo, String descricao) {
        this.rotulo = rotulo;
        this.descricao = descricao;
    }

    public String getRotulo() {
        return rotulo;
    }

    public String getDescricao() {
        return descricao;
    }
}
