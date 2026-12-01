package br.edu.unifor.missaomarte;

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

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * As regras do jogo precisam rodar em qualquer plataforma (console, desktop, Android). Este teste lê o código-fonte
 * do módulo e falha se alguma classe importar libGDX, Android ou um framework de servidor/janela.
 */
class DominioIndependenteDeFrameworkTest {

    private static final String[] PROIBIDOS = {"com.badlogic.", "android.", "androidx.", "org.springframework.", "javax.swing.", "java.awt."};

    @Test
    void nenhumaClasseDoDominioImportaFramework() throws IOException {
        Path raiz = Paths.get("src/main/java");
        List<String> violacoes = new ArrayList<>();
        try (Stream<Path> arquivos = Files.walk(raiz)) {
            for (Path arquivo : arquivos.filter(p -> p.toString().endsWith(".java")).collect(Collectors.toList())) {
                for (String linha : Files.readAllLines(arquivo, StandardCharsets.UTF_8)) {
                    String l = linha.trim();
                    if (!l.startsWith("import ")) continue;
                    for (String proibido : PROIBIDOS) {
                        if (l.startsWith("import " + proibido) || l.startsWith("import static " + proibido)) {
                            violacoes.add(arquivo.getFileName() + " -> " + l);
                        }
                    }
                }
            }
        }
        assertTrue(violacoes.isEmpty(), "domínio importa framework: " + violacoes);
    }
}
