package br.edu.unifor.missaomarte.gdx;

import br.edu.unifor.missaomarte.model.RankingEntry;
import br.edu.unifor.missaomarte.repository.RankingJson;
import br.edu.unifor.missaomarte.repository.RankingRepository;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;

import java.util.ArrayList;
import java.util.List;

/**
 * Ranking local usando o armazenamento "local" do libGDX: o diretório de trabalho no desktop e a pasta privada do
 * app no Android (onde um caminho relativo comum não seria gravável). O formato das linhas é o de {@link RankingJson}.
 * O {@link FileHandle} só é pedido quando o ranking é usado, depois que o libGDX já está inicializado.
 */
public class GdxRankingRepository implements RankingRepository {
    private final String nomeDoArquivo;

    public GdxRankingRepository(String nomeDoArquivo) {
        this.nomeDoArquivo = nomeDoArquivo;
    }

    private FileHandle arquivo() {
        return Gdx.files.local(nomeDoArquivo);
    }

    @Override
    public void salvar(RankingEntry entrada) {
        arquivo().writeString(RankingJson.formatar(entrada) + "\n", true, "UTF-8");
    }

    @Override
    public List<RankingEntry> listarOrdenado() {
        FileHandle f = arquivo();
        if (!f.exists()) return new ArrayList<>();
        return RankingJson.lerTodas(f.readString("UTF-8"));
    }

    @Override
    public boolean resetar() {
        FileHandle f = arquivo();
        return f.exists() && f.delete();
    }
}
