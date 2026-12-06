package br.ufpel.poo.bomberman.modelo;

import br.ufpel.poo.bomberman.arquivos.LeitorMapa;
import br.ufpel.poo.bomberman.excecoes.ArquivoInvalidoException;
import java.io.IOException;
import java.util.Random;

/**
 * Classe central com as regras do jogo (separada da interface gráfica).
 * Usa composição: o jogo "tem" um tabuleiro.
 *
 * O mapa é montado assim: as paredes vêm do arquivo da dificuldade e o resto
 * é sorteado com um Random criado a partir da SEMENTE. Guardando a semente,
 * dá para recriar exatamente o mesmo mapa no "Reiniciar Jogo".
 */
public class Jogo {

    // Estados possíveis da partida
    public static final int JOGANDO = 0;
    public static final int VITORIA = 1;
    public static final int DERROTA = 2;

    private String dificuldade;  // "facil", "medio" ou "dificil"
    private long semente;        // semente do sorteio do mapa
    private char[][] layout;     // paredes lidas do arquivo
    private Tabuleiro tabuleiro;
    private int estado = JOGANDO;

    /**
     * Cria uma partida nova. Lê o arquivo do mapa, então pode lançar exceção
     * se o arquivo não existir (IOException) ou estiver errado (ArquivoInvalidoException).
     */
    public Jogo(String dificuldade, long semente) throws IOException, ArquivoInvalidoException {
        this.dificuldade = dificuldade;
        this.semente = semente;
        this.layout = LeitorMapa.ler(dificuldade);
        montarFase();
    }

    /**
     * Monta a fase do zero usando sempre a mesma semente:
     * mesma semente = mesmos caixotes e mesmas posições iniciais.
     */
    private void montarFase() {
        Random sorteio = new Random(semente);
        tabuleiro = new Tabuleiro(layout);

        // A quantidade de caixotes depende da dificuldade
        int caixotes;
        if (dificuldade.equals("facil")) {
            caixotes = 35;
        } else if (dificuldade.equals("medio")) {
            caixotes = 45;
        } else {
            caixotes = 55;
        }
        tabuleiro.sortearCaixotes(sorteio, caixotes);
    }

    public Tabuleiro getTabuleiro() {
        return tabuleiro;
    }

    public String getDificuldade() {
        return dificuldade;
    }

    public long getSemente() {
        return semente;
    }

    public int getEstado() {
        return estado;
    }
}
