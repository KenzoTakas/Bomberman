package br.ufpel.poo.bomberman.modelo;

import br.ufpel.poo.bomberman.arquivos.LeitorMapa;
import br.ufpel.poo.bomberman.entidades.Jogador;
import br.ufpel.poo.bomberman.excecoes.ArquivoInvalidoException;
import br.ufpel.poo.bomberman.excecoes.MovimentoInvalidoException;
import java.io.IOException;
import java.util.Random;

/**
 * Classe central com as regras do jogo (separada da interface gráfica).
 * Usa composição: o jogo "tem" um tabuleiro e um jogador.
 *
 * O mapa é montado assim: as paredes vêm do arquivo da dificuldade e o resto
 * é sorteado com um Random criado a partir da SEMENTE. Guardando a semente,
 * dá para recriar exatamente o mesmo mapa no "Reiniciar Jogo".
 *
 * Vários métodos são "synchronized": o teclado (thread da interface), os
 * inimigos e as bombas (cada um na sua thread) mexem no mesmo tabuleiro, e o
 * synchronized garante que só uma thread por vez entra nesses métodos.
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
    private Jogador jogador;
    private volatile int estado = JOGANDO;
    private volatile String mensagem = ""; // aviso mostrado embaixo do mapa

    /**
     * Cria uma partida nova. Lê o arquivo do mapa, então pode lançar exceção
     * se o arquivo não existir (IOException) ou estiver errado (ArquivoInvalidoException).
     */
    public Jogo(String nomeJogador, String dificuldade, long semente) throws IOException, ArquivoInvalidoException {
        this.dificuldade = dificuldade;
        this.semente = semente;
        this.layout = LeitorMapa.ler(dificuldade);
        this.jogador = new Jogador(nomeJogador, 0, 0);
        montarFase();
    }

    /**
     * Monta a fase do zero usando sempre a mesma semente:
     * mesma semente = mesmos caixotes e mesmas posições iniciais.
     */
    private void montarFase() {
        Random sorteio = new Random(semente);
        tabuleiro = new Tabuleiro(layout);
        jogador.voltarAoInicio(tabuleiro.getLinhaInicial(), tabuleiro.getColunaInicial());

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

    /**
     * Move o jogador uma célula na direção (deltaLinha, deltaColuna).
     * Só existem 4 direções: (-1,0) cima, (1,0) baixo, (0,-1) esquerda, (0,1) direita.
     * Lança MovimentoInvalidoException se o destino estiver fora do mapa ou bloqueado.
     */
    public synchronized void moverJogador(int deltaLinha, int deltaColuna) throws MovimentoInvalidoException {
        if (estado != JOGANDO) {
            return;
        }
        int novaLinha = jogador.getLinha() + deltaLinha;
        int novaColuna = jogador.getColuna() + deltaColuna;

        if (!tabuleiro.dentro(novaLinha, novaColuna)) {
            throw new MovimentoInvalidoException("Não dá para sair do mapa!");
        }
        Celula destino = tabuleiro.getCelula(novaLinha, novaColuna);
        if (destino.temParede()) {
            throw new MovimentoInvalidoException("Tem uma parede no caminho!");
        }
        if (destino.temCaixote()) {
            throw new MovimentoInvalidoException("Tem um caixote no caminho!");
        }

        jogador.setLinha(novaLinha);
        jogador.setColuna(novaColuna);
        mensagem = "";
    }

    public Tabuleiro getTabuleiro() {
        return tabuleiro;
    }

    public Jogador getJogador() {
        return jogador;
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

    public String getMensagem() {
        return mensagem;
    }

    public void setMensagem(String mensagem) {
        this.mensagem = mensagem;
    }
}
