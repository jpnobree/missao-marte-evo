package br.edu.unifor.missaomarte.gdx;

import br.edu.unifor.missaomarte.model.Missao;
import br.edu.unifor.missaomarte.model.RankingEntry;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Net;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.net.HttpRequestBuilder;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Cliente HTTP assíncrono para o servidor Spring Boot.
 * Todas as requisições rodam fora da thread de renderização e retornam via {@code Gdx.app.postRunnable}.
 */
final class ClienteServidor {
    /** O plano gratuito do Render "dorme" sem uso e leva ~1 min para acordar; 15 s não bastavam na primeira chamada. */
    private static final int TEMPO_LIMITE_MS = 75_000;

    /**
     * Endereço inicial: o servidor rodando na mesma máquina. No emulador Android, 10.0.2.2 é o "localhost" do PC.
     * O jogador troca o endereço na tela de conta; o app não carrega nenhum segredo, só a URL.
     */
    static String urlPadrao() {
        return Gdx.app.getType() == Application.ApplicationType.Android ? "http://10.0.2.2:8080" : "http://localhost:8080";
    }

    private static final String PREFS = "missaomarte_online";
    private static final String CHAVE_URL = "servidor_url";
    private static final String CHAVE_USUARIO = "usuario";
    private static final String CHAVE_TOKEN = "token";

    private String urlBase;
    private String usuarioLogado;
    private String token;

    ClienteServidor() {
        Preferences p = Gdx.app.getPreferences(PREFS);
        this.urlBase = p.getString(CHAVE_URL, urlPadrao());
        this.usuarioLogado = p.getString(CHAVE_USUARIO, "");
        this.token = p.getString(CHAVE_TOKEN, "");
    }

    String urlBase() { return urlBase; }

    void definirUrlBase(String novaUrl) {
        if (novaUrl == null || novaUrl.trim().isEmpty()) return;
        String limpa = novaUrl.trim();
        while (limpa.endsWith("/")) limpa = limpa.substring(0, limpa.length() - 1);
        if (!limpa.startsWith("http://") && !limpa.startsWith("https://")) limpa = "http://" + limpa;
        if (limpa.equals(urlBase)) return;
        sair(); // o token só vale no servidor que o emitiu
        this.urlBase = limpa;
        Preferences p = Gdx.app.getPreferences(PREFS);
        p.putString(CHAVE_URL, limpa);
        p.flush();
    }

    boolean autenticado() {
        return token != null && !token.isEmpty() && usuarioLogado != null && !usuarioLogado.isEmpty();
    }

    String usuarioLogado() { return usuarioLogado; }

    void sair() {
        this.usuarioLogado = "";
        this.token = "";
        Preferences p = Gdx.app.getPreferences(PREFS);
        p.remove(CHAVE_USUARIO);
        p.remove(CHAVE_TOKEN);
        p.flush();
    }

    private void salvarSessao(String usuario, String novoToken) {
        this.usuarioLogado = usuario;
        this.token = novoToken;
        Preferences p = Gdx.app.getPreferences(PREFS);
        p.putString(CHAVE_USUARIO, usuario);
        p.putString(CHAVE_TOKEN, novoToken);
        p.flush();
    }

    void autenticar(boolean cadastro, String usuario, String senha, Runnable aoSucesso, Consumer<String> aoErro) {
        String rota = cadastro ? "/api/auth/cadastro" : "/api/auth/login";
        String body = "{\"usuario\":\"" + escapar(usuario) + "\",\"senha\":\"" + escapar(senha) + "\"}";

        Net.HttpRequest req = new HttpRequestBuilder()
                .newRequest()
                .method(Net.HttpMethods.POST)
                .url(urlBase + rota)
                .header("Content-Type", "application/json")
                .content(body)
                .timeout(TEMPO_LIMITE_MS)
                .build();

        Gdx.net.sendHttpRequest(req, new Net.HttpResponseListener() {
            @Override
            public void handleHttpResponse(Net.HttpResponse res) {
                int status = res.getStatus().getStatusCode();
                String resposta = res.getResultAsString();
                Gdx.app.postRunnable(() -> {
                    if (status >= 200 && status < 300) {
                        JsonValue json = new JsonReader().parse(resposta);
                        salvarSessao(json.getString("usuario", usuario), json.getString("token", ""));
                        aoSucesso.run();
                    } else {
                        aoErro.accept(extrairMensagemErro(resposta, "Falha HTTP " + status));
                    }
                });
            }

            @Override
            public void failed(Throwable t) {
                Gdx.app.postRunnable(() -> aoErro.accept("Servidor inacessível em " + urlBase));
            }

            @Override
            public void cancelled() {}
        });
    }

    void enviarPartidaSeLogado(Missao m, long duracaoSegundos, Consumer<String> feedback) {
        if (!autenticado()) return;
        String body = "{"
                + "\"pontos\":" + m.getPontuacaoFinal() + ","
                + "\"dificuldade\":\"" + m.getDificuldade().name() + "\","
                + "\"modo\":\"" + m.getModo().name() + "\","
                + "\"resgatados\":" + m.getResgatadosTotais() + ","
                + "\"movimentos\":" + m.getMovimentosTotais() + ","
                + "\"duracaoSegundos\":" + duracaoSegundos
                + "}";

        Net.HttpRequest req = new HttpRequestBuilder()
                .newRequest()
                .method(Net.HttpMethods.POST)
                .url(urlBase + "/api/partidas")
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + token)
                .content(body)
                .timeout(TEMPO_LIMITE_MS)
                .build();

        Gdx.net.sendHttpRequest(req, new Net.HttpResponseListener() {
            @Override
            public void handleHttpResponse(Net.HttpResponse res) {
                int status = res.getStatus().getStatusCode();
                String texto = res.getResultAsString();
                Gdx.app.postRunnable(() -> {
                    if (status >= 200 && status < 300) {
                        feedback.accept("Enviado ao ranking global!");
                    } else if (status == 401) {
                        sair();
                        feedback.accept("Sessão expirada; salvo só localmente.");
                    } else {
                        feedback.accept(extrairMensagemErro(texto, "Erro ao sincronizar (" + status + ")"));
                    }
                });
            }

            @Override
            public void failed(Throwable t) {
                Gdx.app.postRunnable(() -> feedback.accept("Offline: salvo apenas no ranking local."));
            }

            @Override
            public void cancelled() {}
        });
    }

    void buscarRankingGlobal(Consumer<List<RankingEntry>> aoCarregar, Consumer<String> aoErro) {
        buscarLista("/api/ranking", false, aoCarregar, aoErro);
    }

    void buscarMeuHistorico(Consumer<List<RankingEntry>> aoCarregar, Consumer<String> aoErro) {
        if (!autenticado()) {
            aoErro.accept("Entre na sua conta para ver seu histórico.");
            return;
        }
        buscarLista("/api/partidas/minhas", true, aoCarregar, aoErro);
    }

    private void buscarLista(String rota, boolean comToken, Consumer<List<RankingEntry>> aoCarregar, Consumer<String> aoErro) {
        HttpRequestBuilder builder = new HttpRequestBuilder()
                .newRequest()
                .method(Net.HttpMethods.GET)
                .url(urlBase + rota)
                .timeout(TEMPO_LIMITE_MS);
        if (comToken) builder.header("Authorization", "Bearer " + token);

        Gdx.net.sendHttpRequest(builder.build(), new Net.HttpResponseListener() {
            @Override
            public void handleHttpResponse(Net.HttpResponse res) {
                int status = res.getStatus().getStatusCode();
                String corpo = res.getResultAsString();
                Gdx.app.postRunnable(() -> {
                    if (status >= 200 && status < 300) {
                        List<RankingEntry> lista = new ArrayList<>();
                        JsonValue raiz = new JsonReader().parse(corpo);
                        for (JsonValue item : raiz) {
                            lista.add(new RankingEntry(
                                    item.getString("piloto", "Piloto"),
                                    item.getInt("pontos", 0),
                                    item.getString("registradaEm", ""),
                                    item.getInt("resgatados", 0),
                                    item.getString("dificuldade", "MEDIO"),
                                    item.getLong("duracaoSegundos", 0),
                                    item.getInt("movimentos", 0)
                            ));
                        }
                        aoCarregar.accept(lista);
                    } else {
                        aoErro.accept(extrairMensagemErro(corpo, "Erro HTTP " + status));
                    }
                });
            }

            @Override
            public void failed(Throwable t) {
                Gdx.app.postRunnable(() -> aoErro.accept("Sem conexão com o servidor."));
            }

            @Override
            public void cancelled() {}
        });
    }

    private static String extrairMensagemErro(String jsonStr, String padrao) {
        try {
            JsonValue v = new JsonReader().parse(jsonStr);
            if (v != null && v.has("erro")) return v.getString("erro");
        } catch (Exception ignored) {}
        return padrao;
    }

    private static String escapar(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}