package br.ufpel.poo.bomberman.arquivos;

import br.ufpel.poo.bomberman.entidades.Inimigo;
import br.ufpel.poo.bomberman.entidades.InimigoComum;
import br.ufpel.poo.bomberman.entidades.InimigoRastreador;
import br.ufpel.poo.bomberman.entidades.InimigoSabotador;
import br.ufpel.poo.bomberman.entidades.Jogador;
import br.ufpel.poo.bomberman.excecoes.ArquivoInvalidoException;
import br.ufpel.poo.bomberman.modelo.Jogo;
import br.ufpel.poo.bomberman.modelo.Tabuleiro;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;

/**
 * Salva e carrega uma partida no arquivo texto "save.txt".
 *
 * O arquivo é simples e dá para ler num editor de texto:
 *   BOMBERMAN-SAVE
 *   nome=..., dificuldade=..., semente=..., vidas=..., bombas=..., raio=...,
 *   pontuacao=..., dicas=..., linha=..., coluna=...   (um valor por linha)
 *   mapa:
 *   (a matriz, uma linha de texto por linha do mapa; os símbolos estão na Celula)
 *   inimigos:
 *   TIPO linha coluna   (um inimigo por linha)
 */
public class ArquivoSave {

    private static final String ARQUIVO = "save.txt";
    private static final String CABECALHO = "BOMBERMAN-SAVE";

    /** Grava a partida no arquivo. */
    public static void salvar(Jogo jogo) throws IOException {
        PrintWriter escritor = new PrintWriter(new FileWriter(ARQUIVO));
        synchronized (jogo) {
            Jogador jogador = jogo.getJogador();
            escritor.println(CABECALHO);
            escritor.println("nome=" + jogador.getNome());
            escritor.println("dificuldade=" + jogo.getDificuldade());
            escritor.println("semente=" + jogo.getSemente());
            escritor.println("vidas=" + jogador.getVidas());
            escritor.println("bombas=" + jogador.getMaxBombas());
            escritor.println("raio=" + jogador.getRaio());
            escritor.println("pontuacao=" + jogo.getPontuacao());
            escritor.println("dicas=" + jogo.getDicasRestantes());
            escritor.println("linha=" + jogador.getLinha());
            escritor.println("coluna=" + jogador.getColuna());

            escritor.println("mapa:");
            Tabuleiro tabuleiro = jogo.getTabuleiro();
            for (int l = 0; l < tabuleiro.getTamanho(); l++) {
                String linha = "";
                for (int c = 0; c < tabuleiro.getTamanho(); c++) {
                    linha += tabuleiro.getCelula(l, c).getSimboloSave();
                }
                escritor.println(linha);
            }

            escritor.println("inimigos:");
            for (Inimigo inimigo : jogo.getInimigos()) {
                if (inimigo.isVivo()) {
                    escritor.println(inimigo.getTipo() + " " + inimigo.getLinha() + " " + inimigo.getColuna());
                }
            }
        }
        escritor.close();
    }

    /**
     * Lê o arquivo e monta a partida salva.
     * Lança IOException se o arquivo não existir ou não puder ser lido
     * (FileNotFoundException quando não existe), e ArquivoInvalidoException
     * se o conteúdo estiver corrompido.
     */
    public static Jogo carregar() throws IOException, ArquivoInvalidoException {
        // 1) Lê todas as linhas do arquivo
        ArrayList<String> linhas = new ArrayList<String>();
        BufferedReader leitor = new BufferedReader(new FileReader(ARQUIVO));
        String texto = leitor.readLine();
        while (texto != null) {
            linhas.add(texto);
            texto = leitor.readLine();
        }
        leitor.close();

        // 2) Interpreta as linhas. Qualquer número estragado gera NumberFormatException,
        //    que é transformada em ArquivoInvalidoException no catch lá embaixo.
        try {
            if (linhas.size() < 13 || !linhas.get(0).equals(CABECALHO)) {
                throw new ArquivoInvalidoException("O arquivo save.txt não é um jogo salvo válido.");
            }
            String nome = valor(linhas, 1, "nome");
            String dificuldade = valor(linhas, 2, "dificuldade");
            long semente = Long.parseLong(valor(linhas, 3, "semente"));
            int vidas = Integer.parseInt(valor(linhas, 4, "vidas"));
            int bombas = Integer.parseInt(valor(linhas, 5, "bombas"));
            int raio = Integer.parseInt(valor(linhas, 6, "raio"));
            int pontuacao = Integer.parseInt(valor(linhas, 7, "pontuacao"));
            int dicas = Integer.parseInt(valor(linhas, 8, "dicas"));
            int linhaJogador = Integer.parseInt(valor(linhas, 9, "linha"));
            int colunaJogador = Integer.parseInt(valor(linhas, 10, "coluna"));
            if (!dificuldade.equals("facil") && !dificuldade.equals("medio") && !dificuldade.equals("dificil")) {
                throw new ArquivoInvalidoException("Dificuldade desconhecida no save: " + dificuldade);
            }
            if (vidas < 1 || bombas < 1 || raio < 1 || dicas < 0 || pontuacao < 0) {
                throw new ArquivoInvalidoException("O arquivo save.txt tem valores inválidos para o jogador.");
            }
            if (!linhas.get(11).equals("mapa:")) {
                throw new ArquivoInvalidoException("O arquivo save.txt está corrompido: faltou \"mapa:\".");
            }

            // Recria a partida com a mesma dificuldade e semente (assim o
            // "Reiniciar Jogo" continua funcionando) e depois troca o estado
            // inicial pelo estado que estava salvo.
            Jogo jogo = new Jogo(nome, dificuldade, semente);
            Tabuleiro tabuleiro = jogo.getTabuleiro();
            int tamanho = tabuleiro.getTamanho();
            if (linhas.size() < 12 + tamanho + 1) {
                throw new ArquivoInvalidoException("O arquivo save.txt está incompleto.");
            }
            for (int l = 0; l < tamanho; l++) {
                String linhaMapa = linhas.get(12 + l);
                if (linhaMapa.length() != tamanho) {
                    throw new ArquivoInvalidoException("O mapa do save tem uma linha com tamanho errado.");
                }
                for (int c = 0; c < tamanho; c++) {
                    tabuleiro.getCelula(l, c).carregarSimbolo(linhaMapa.charAt(c));
                }
            }
            if (!tabuleiro.dentro(linhaJogador, colunaJogador)) {
                throw new ArquivoInvalidoException("A posição do jogador no save está fora do mapa.");
            }

            if (!linhas.get(12 + tamanho).equals("inimigos:")) {
                throw new ArquivoInvalidoException("O arquivo save.txt está corrompido: faltou \"inimigos:\".");
            }
            ArrayList<Inimigo> inimigos = new ArrayList<Inimigo>();
            for (int i = 12 + tamanho + 1; i < linhas.size(); i++) {
                String linhaInimigo = linhas.get(i).trim();
                if (linhaInimigo.isEmpty()) {
                    continue;
                }
                String[] partes = linhaInimigo.split(" ");
                if (partes.length != 3) {
                    throw new ArquivoInvalidoException("Linha de inimigo inválida no save: " + linhaInimigo);
                }
                int l = Integer.parseInt(partes[1]);
                int c = Integer.parseInt(partes[2]);
                if (!tabuleiro.dentro(l, c)) {
                    throw new ArquivoInvalidoException("Inimigo fora do mapa no save: " + linhaInimigo);
                }
                if (partes[0].equals("COMUM")) {
                    inimigos.add(new InimigoComum(jogo, l, c));
                } else if (partes[0].equals("RASTREADOR")) {
                    inimigos.add(new InimigoRastreador(jogo, l, c));
                } else if (partes[0].equals("SABOTADOR")) {
                    inimigos.add(new InimigoSabotador(jogo, l, c));
                } else {
                    throw new ArquivoInvalidoException("Tipo de inimigo desconhecido no save: " + partes[0]);
                }
            }

            Jogador jogador = jogo.getJogador();
            jogador.setVidas(vidas);
            jogador.setMaxBombas(bombas);
            jogador.setRaio(raio);
            jogador.setLinha(linhaJogador);
            jogador.setColuna(colunaJogador);
            jogo.carregarEstado(pontuacao, dicas, inimigos);
            return jogo;
        } catch (NumberFormatException e) {
            throw new ArquivoInvalidoException("O arquivo save.txt está corrompido: há um número inválido.");
        }
    }

    /** Lê o valor de uma linha "chave=valor", conferindo se a chave é a esperada. */
    private static String valor(ArrayList<String> linhas, int indice, String chave) throws ArquivoInvalidoException {
        String linha = linhas.get(indice);
        if (!linha.startsWith(chave + "=")) {
            throw new ArquivoInvalidoException("O arquivo save.txt está corrompido: faltou \"" + chave + "\".");
        }
        return linha.substring(chave.length() + 1);
    }
}
