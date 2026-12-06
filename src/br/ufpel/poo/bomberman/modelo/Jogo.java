package br.ufpel.poo.bomberman.modelo;

import br.ufpel.poo.bomberman.arquivos.LeitorMapa;
import br.ufpel.poo.bomberman.entidades.Jogador;
import br.ufpel.poo.bomberman.excecoes.ArquivoInvalidoException;
import br.ufpel.poo.bomberman.excecoes.LimiteDeBombasAtingidoException;
import br.ufpel.poo.bomberman.excecoes.MovimentoInvalidoException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Random;

/**
 * Classe central com as regras do jogo (separada da interface gráfica).
 * Usa composição: o jogo "tem" um tabuleiro, um jogador e uma lista de bombas.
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
    private ArrayList<Bomba> bombas = new ArrayList<Bomba>();
    private volatile int estado = JOGANDO;
    private volatile boolean pausado = false;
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
        bombas = new ArrayList<Bomba>();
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
        if (estado != JOGANDO || pausado) {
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
        if (destino.getBomba() != null) {
            throw new MovimentoInvalidoException("Tem uma bomba no caminho!");
        }

        jogador.setLinha(novaLinha);
        jogador.setColuna(novaColuna);
        mensagem = "";
    }

    /**
     * Planta uma bomba na posição do jogador.
     * Lança LimiteDeBombasAtingidoException se ele já tiver o máximo de bombas armadas.
     */
    public synchronized void plantarBomba() throws LimiteDeBombasAtingidoException {
        if (estado != JOGANDO || pausado) {
            return;
        }
        Celula celula = tabuleiro.getCelula(jogador.getLinha(), jogador.getColuna());
        if (celula.getBomba() != null) {
            return; // já existe uma bomba aqui
        }
        if (contarBombasArmadas() >= jogador.getMaxBombas()) {
            throw new LimiteDeBombasAtingidoException("Limite de " + jogador.getMaxBombas()
                    + " bomba(s) ao mesmo tempo atingido!");
        }
        Bomba bomba = new Bomba(this, jogador.getLinha(), jogador.getColuna(), jogador.getRaio());
        celula.setBomba(bomba);
        bombas.add(bomba);
        bomba.iniciar(); // começa a thread do cronômetro
    }

    /** Quantas bombas do jogador ainda estão com o cronômetro correndo. */
    public synchronized int contarBombasArmadas() {
        return bombas.size();
    }

    /** Chamado pela thread da bomba quando o tempo acaba. */
    public synchronized void explodir(Bomba bomba) {
        if (bomba.isExplodiu() || estado != JOGANDO) {
            return;
        }
        bomba.marcarExplodiu();
        tabuleiro.getCelula(bomba.getLinha(), bomba.getColuna()).setBomba(null);
        bombas.remove(bomba);
    }

    /** Pausa: as threads continuam vivas, mas os inimigos não andam e as bombas não contam tempo. */
    public void pausar() {
        pausado = true;
    }

    public void continuar() {
        pausado = false;
    }

    public boolean isPausado() {
        return pausado;
    }

    /**
     * Encerra todas as threads do jogo (bombas e inimigos) mudando a flag
     * "ativo" de cada uma. Cada thread percebe a flag e termina o seu laço.
     */
    public synchronized void encerrarThreads() {
        for (Bomba bomba : bombas) {
            bomba.parar();
        }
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
