package br.ufpel.poo.bomberman.arquivos;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;

/**
 * Lê e grava o ranking no arquivo texto "ranking.txt".
 * Cada linha do arquivo tem o formato:  nome;pontos
 * O arquivo guarda só os 10 melhores, do maior para o menor.
 */
public class Ranking {

    private static final String ARQUIVO = "ranking.txt";
    private static final int MAXIMO = 10;

    /** Lê o ranking do arquivo. Se o arquivo ainda não existe, devolve uma lista vazia. */
    public static ArrayList<RegistroRanking> ler() throws IOException {
        ArrayList<RegistroRanking> lista = new ArrayList<RegistroRanking>();
        BufferedReader leitor;
        try {
            leitor = new BufferedReader(new FileReader(ARQUIVO));
        } catch (FileNotFoundException e) {
            return lista; // ninguém jogou ainda
        }
        String linha = leitor.readLine();
        while (linha != null) {
            String[] partes = linha.split(";");
            if (partes.length == 2) {
                try {
                    int pontos = Integer.parseInt(partes[1].trim());
                    inserirOrdenado(lista, new RegistroRanking(partes[0], pontos));
                } catch (NumberFormatException e) {
                    // linha com a pontuação estragada: é ignorada
                }
            }
            linha = leitor.readLine();
        }
        leitor.close();
        return lista;
    }

    /** Adiciona uma pontuação e regrava o arquivo com os 10 melhores. */
    public static void adicionar(String nome, int pontos) throws IOException {
        ArrayList<RegistroRanking> lista = ler();
        // o ';' separa nome e pontos no arquivo, então não pode aparecer no nome
        inserirOrdenado(lista, new RegistroRanking(nome.replace(";", " "), pontos));

        PrintWriter escritor = new PrintWriter(new FileWriter(ARQUIVO));
        for (RegistroRanking registro : lista) {
            escritor.println(registro.getNome() + ";" + registro.getPontos());
        }
        escritor.close();
    }

    /**
     * Coloca o registro na posição certa para a lista continuar em ordem
     * decrescente de pontos, e corta a lista em 10 registros.
     */
    private static void inserirOrdenado(ArrayList<RegistroRanking> lista, RegistroRanking novo) {
        int posicao = 0;
        while (posicao < lista.size() && lista.get(posicao).getPontos() >= novo.getPontos()) {
            posicao++;
        }
        lista.add(posicao, novo);
        if (lista.size() > MAXIMO) {
            lista.remove(lista.size() - 1); // tira o último (o pior)
        }
    }
}
