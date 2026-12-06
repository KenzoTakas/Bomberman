package br.ufpel.poo.bomberman.arquivos;

import br.ufpel.poo.bomberman.excecoes.ArquivoInvalidoException;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;

/**
 * Lê o layout fixo das paredes de um arquivo de texto da pasta "mapas".
 * Cada dificuldade tem o seu arquivo: mapas/facil.txt, mapas/medio.txt, mapas/dificil.txt.
 *
 * Formato: uma linha de texto por linha da matriz.
 *   '#' = parede de concreto, '.' = chão livre, 'J' = posição inicial do jogador.
 */
public class LeitorMapa {

    /**
     * Lê o arquivo e devolve a matriz de caracteres.
     * Lança IOException se o arquivo não existir ou não puder ser lido, e
     * ArquivoInvalidoException se o conteúdo estiver errado.
     */
    public static char[][] ler(String dificuldade) throws IOException, ArquivoInvalidoException {
        String caminho = "mapas/" + dificuldade + ".txt";

        // 1) Lê todas as linhas do arquivo para uma lista (ignorando linhas vazias)
        ArrayList<String> linhas = new ArrayList<String>();
        BufferedReader leitor = new BufferedReader(new FileReader(caminho));
        String linha = leitor.readLine();
        while (linha != null) {
            linha = linha.trim();
            if (!linha.isEmpty()) {
                linhas.add(linha);
            }
            linha = leitor.readLine();
        }
        leitor.close();

        // 2) Confere se o mapa é quadrado e só tem caracteres conhecidos
        int n = linhas.size();
        if (n < 5) {
            throw new ArquivoInvalidoException("O mapa " + caminho + " é pequeno demais ou está vazio.");
        }
        char[][] mapa = new char[n][n];
        int quantidadeDeInicios = 0;
        for (int l = 0; l < n; l++) {
            String texto = linhas.get(l);
            if (texto.length() != n) {
                throw new ArquivoInvalidoException("O mapa " + caminho + " não é quadrado (linha " + (l + 1) + ").");
            }
            for (int c = 0; c < n; c++) {
                char ch = texto.charAt(c);
                if (ch != '#' && ch != '.' && ch != 'J') {
                    throw new ArquivoInvalidoException("Caractere inválido '" + ch + "' no mapa " + caminho + ".");
                }
                if (ch == 'J') {
                    quantidadeDeInicios++;
                }
                mapa[l][c] = ch;
            }
        }
        if (quantidadeDeInicios != 1) {
            throw new ArquivoInvalidoException("O mapa " + caminho + " precisa ter exatamente um 'J' (início do jogador).");
        }
        return mapa;
    }
}
