package br.edu.unifor.missaomarte.console;

import br.edu.unifor.missaomarte.repository.ArquivoRankingRepository;
import br.edu.unifor.missaomarte.service.PartidaService;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Random;
import java.util.Scanner;

/** Ponto de entrada da versão de terminal. A versão gráfica fica nos módulos {@code core}, {@code lwjgl3} e {@code android}. */
public class Main {
    public static void main(String[] args) throws Exception {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8.name()));
        PartidaService service = new PartidaService(new ArquivoRankingRepository("ranking.json"), new Random());
        new JogoConsole(new Scanner(System.in, StandardCharsets.UTF_8.name()), service, new MapaRenderer()).iniciar();
    }
}
