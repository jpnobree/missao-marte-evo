package br.edu.unifor.missaomarte.apresentacao;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** O pacote "apresentacao" é a lógica de tela testável: não pode depender de libGDX nem de Android. */
class ApresentacaoSemLibgdxTest {

    @Test
    void pacoteApresentacaoNaoImportaLibgdxNemAndroid() throws IOException {
        Path raiz = Paths.get("src/main/java/br/edu/unifor/missaomarte/apresentacao");
        assertTrue(Files.isDirectory(raiz), "rode os testes a partir do módulo core");
        List<String> violacoes = new ArrayList<>();
        try (Stream<Path> arquivos = Files.walk(raiz)) {
            for (Path arquivo : arquivos.filter(p -> p.toString().endsWith(".java")).collect(Collectors.toList())) {
                for (String linha : Files.readAllLines(arquivo, StandardCharsets.UTF_8)) {
                    String l = linha.trim();
                    if (l.startsWith("import com.badlogic.") || l.startsWith("import android.")) {
                        violacoes.add(arquivo.getFileName() + " -> " + l);
                    }
                }
            }
        }
        assertTrue(violacoes.isEmpty(), "apresentacao depende de plataforma: " + violacoes);
    }

    @Test
    void tudoQueUsaLibgdxFicaNoPacoteGdx() throws IOException {
        Path raiz = Paths.get("src/main/java/br/edu/unifor/missaomarte");
        boolean achouFora = false;
        try (Stream<Path> arquivos = Files.walk(raiz)) {
            for (Path arquivo : arquivos.filter(p -> p.toString().endsWith(".java")).collect(Collectors.toList())) {
                if (arquivo.toString().replace('\\', '/').contains("/gdx/")) continue;
                for (String linha : Files.readAllLines(arquivo, StandardCharsets.UTF_8)) {
                    if (linha.trim().startsWith("import com.badlogic.")) achouFora = true;
                }
            }
        }
        assertFalse(achouFora, "libGDX só pode aparecer em ...missaomarte.gdx");
    }
}
