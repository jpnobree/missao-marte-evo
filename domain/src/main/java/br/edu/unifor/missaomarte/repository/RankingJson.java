package br.edu.unifor.missaomarte.repository;

import br.edu.unifor.missaomarte.model.RankingEntry;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Formato de uma linha do {@code ranking.json} (um objeto JSON por linha, como já gravava o jogo):
 * <pre>{"nome":"Ana","pontos":45,"dataHora":"2026-08-26 14:30:00","passageiros":5,"dificuldade":"MEDIO","duracao":42,"movimentos":28,"modo":"CLASSICO"}</pre>
 * Linhas novas também têm {@code "modo"}; sem ele, o registro é do Clássico (versões antigas).
 * Compartilhado pelo repositório de arquivo (console) e pelo de armazenamento libGDX (desktop/Android),
 * para que o formato exista em um lugar só. Aceita linhas antigas sem {@code duracao}/{@code movimentos}.
 */
public final class RankingJson {

    private RankingJson() {
    }

    public static String formatar(RankingEntry e) {
        return "{\"nome\":" + texto(e.getNomeJogador())
                + ",\"pontos\":" + e.getPontos()
                + ",\"dataHora\":" + texto(e.getDataHora())
                + ",\"passageiros\":" + e.getPassageirosColetados()
                + ",\"dificuldade\":" + texto(e.getDificuldade())
                + ",\"duracao\":" + e.getDuracaoSegundos()
                + ",\"movimentos\":" + e.getMovimentos()
                + ",\"modo\":" + texto(e.getModo()) + "}";
    }

    /** Lê todas as linhas válidas de um arquivo e devolve do maior para o menor placar (empates: ordem do arquivo). */
    public static List<RankingEntry> lerTodas(String conteudo) {
        List<RankingEntry> lista = new ArrayList<>();
        for (String linha : conteudo.split("\\R")) {
            RankingEntry e = ler(linha);
            if (e != null) lista.add(e);
        }
        Collections.sort(lista);
        return lista;
    }

    /**
     * Lê uma linha. Procura o primeiro objeto que tenha {@code nome} e {@code pontos}: assim o arquivo antigo do
     * repositório, que tem uma linha com dois objetos colados, continua legível. {@code null} se a linha não servir.
     */
    public static RankingEntry ler(String linha) {
        int pos = 0;
        while (true) {
            int inicio = linha.indexOf('{', pos);
            if (inicio < 0) return null;
            Map<String, String> campos = objeto(linha, inicio);
            if (campos != null && campos.containsKey("nome") && campos.containsKey("pontos")) {
                try {
                    return new RankingEntry(
                            campos.get("nome"),
                            Integer.parseInt(campos.get("pontos")),
                            campos.getOrDefault("dataHora", ""),
                            inteiro(campos.get("passageiros")),
                            campos.getOrDefault("dificuldade", ""),
                            longo(campos.get("duracao")),
                            inteiro(campos.get("movimentos")),
                            campos.getOrDefault("modo", "CLASSICO")); // linhas antigas: Clássico
                } catch (NumberFormatException ignorada) {
                    // pontos ilegível: tenta o próximo objeto da linha
                }
            }
            pos = inicio + 1;
        }
    }

    private static int inteiro(String v) {
        try { return v == null ? 0 : Integer.parseInt(v); } catch (NumberFormatException e) { return 0; }
    }

    private static long longo(String v) {
        try { return v == null ? 0 : Long.parseLong(v); } catch (NumberFormatException e) { return 0; }
    }

    private static String texto(String valor) {
        StringBuilder sb = new StringBuilder("\"");
        for (int i = 0; i < valor.length(); i++) {
            char c = valor.charAt(i);
            switch (c) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (c < 0x20) sb.append(String.format("\\u%04x", (int) c)); else sb.append(c);
            }
        }
        return sb.append('"').toString();
    }

    /** Lê um objeto plano ({"chave":valor,...}) a partir de {@code inicio}; {@code null} se malformado. */
    private static Map<String, String> objeto(String s, int inicio) {
        Map<String, String> campos = new LinkedHashMap<>();
        int[] i = {inicio + 1};
        while (true) {
            pular(s, i);
            if (i[0] >= s.length()) return null;
            if (s.charAt(i[0]) == '}') return campos;
            if (!campos.isEmpty()) {
                if (s.charAt(i[0]) != ',') return null;
                i[0]++;
                pular(s, i);
            }
            String chave = string(s, i);
            if (chave == null) return null;
            pular(s, i);
            if (i[0] >= s.length() || s.charAt(i[0]) != ':') return null;
            i[0]++;
            pular(s, i);
            if (i[0] >= s.length()) return null;
            String valor;
            if (s.charAt(i[0]) == '"') {
                valor = string(s, i);
                if (valor == null) return null;
            } else {
                int ini = i[0];
                while (i[0] < s.length() && ",} \t".indexOf(s.charAt(i[0])) < 0) i[0]++;
                if (i[0] == ini) return null;
                valor = s.substring(ini, i[0]);
            }
            campos.put(chave, valor);
        }
    }

    private static void pular(String s, int[] i) {
        while (i[0] < s.length() && Character.isWhitespace(s.charAt(i[0]))) i[0]++;
    }

    private static String string(String s, int[] i) {
        if (i[0] >= s.length() || s.charAt(i[0]) != '"') return null;
        i[0]++;
        StringBuilder sb = new StringBuilder();
        while (i[0] < s.length()) {
            char c = s.charAt(i[0]++);
            if (c == '"') return sb.toString();
            if (c != '\\') { sb.append(c); continue; }
            if (i[0] >= s.length()) return null;
            char e = s.charAt(i[0]++);
            switch (e) {
                case 'n': sb.append('\n'); break;
                case 'r': sb.append('\r'); break;
                case 't': sb.append('\t'); break;
                case 'u':
                    if (i[0] + 4 > s.length()) return null;
                    try { sb.append((char) Integer.parseInt(s.substring(i[0], i[0] + 4), 16)); }
                    catch (NumberFormatException ex) { return null; }
                    i[0] += 4;
                    break;
                default: sb.append(e);
            }
        }
        return null;
    }
}
