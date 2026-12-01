package br.edu.unifor.missaomarte.model;

/**
 * Modos de partida disponíveis (evolução própria do projeto).
 * <ul>
 *   <li>{@link #CLASSICO}: regras originais, inimigo com patrulha aleatória.</li>
 *   <li>{@link #CACADA}: inimigo perseguidor que avança em direção à nave a cada turno.</li>
 *   <li>{@link #RELAMPAGO}: combustível inicial reduzido pela metade e asteroides extras.</li>
 * </ul>
 */
public enum ModoDeJogo {
    CLASSICO("Clássico", "Regras originais e inimigo em patrulha aleatória"),
    CACADA("Caçada", "Inimigo perseguidor rastreia a nave a cada turno"),
    RELAMPAGO("Relâmpago", "Combustível reduzido e +2 asteroides no setor");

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