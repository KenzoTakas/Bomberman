package br.ufpel.poo.bomberman.gui;

import br.ufpel.poo.bomberman.entidades.Inimigo;
import br.ufpel.poo.bomberman.entidades.Jogador;
import br.ufpel.poo.bomberman.modelo.Bomba;
import br.ufpel.poo.bomberman.modelo.Celula;
import br.ufpel.poo.bomberman.modelo.Jogo;
import br.ufpel.poo.bomberman.modelo.Tabuleiro;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import javax.swing.JPanel;

/**
 * Painel que desenha o labirinto. Herda de JPanel e sobrescreve
 * paintComponent (polimorfismo). Tudo é desenhado com formas e letras.
 */
public class PainelMapa extends JPanel {

    public static final int TAMANHO_CELULA = 36;  // tamanho de cada quadradinho, em pixels
    public static final int MARGEM = 24;          // espaço para os números das linhas e colunas

    // Cores usadas no desenho
    private static final Color COR_CHAO = new Color(200, 200, 170);
    private static final Color COR_PAREDE = new Color(90, 90, 90);
    private static final Color COR_CAIXOTE = new Color(160, 105, 50);
    private static final Color COR_JOGADOR = new Color(30, 80, 220);
    private static final Color COR_COMUM = new Color(200, 30, 30);
    private static final Color COR_RASTREADOR = new Color(230, 120, 0);
    private static final Color COR_SABOTADOR = new Color(130, 30, 160);
    private static final Color COR_PORTA = new Color(70, 40, 120);
    private static final Color COR_POWERUP_RAIO = new Color(220, 40, 40);
    private static final Color COR_POWERUP_BOMBA = new Color(20, 140, 60);

    private Jogo jogo;
    private boolean debug = false; // DEBUG: mostra o que está embaixo dos caixotes

    public PainelMapa(Jogo jogo) {
        this.jogo = jogo;
        int lado = MARGEM + jogo.getTabuleiro().getTamanho() * TAMANHO_CELULA;
        setPreferredSize(new Dimension(lado, lado));
        setBackground(Color.WHITE);
        setFocusable(true); // o painel recebe as teclas do jogador
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        // synchronized: enquanto desenha, as threads dos inimigos e das bombas
        // não podem mexer no tabuleiro (evita desenhar um estado "pela metade")
        synchronized (jogo) {
            Tabuleiro tabuleiro = jogo.getTabuleiro();
            desenharNumeros(g, tabuleiro.getTamanho());
            for (int l = 0; l < tabuleiro.getTamanho(); l++) {
                for (int c = 0; c < tabuleiro.getTamanho(); c++) {
                    desenharCelula(g, tabuleiro.getCelula(l, c), x(c), y(l));
                }
            }
            for (Inimigo inimigo : jogo.getInimigos()) {
                desenharInimigo(g, inimigo);
            }
            Jogador jogador = jogo.getJogador();
            desenharPersonagem(g, jogador.getLinha(), jogador.getColuna(), COR_JOGADOR, "J");

            if (jogo.isPausado()) {
                // Faixa escura com o texto PAUSADO por cima do mapa
                int lado = tabuleiro.getTamanho() * TAMANHO_CELULA;
                g.setColor(new Color(0, 0, 0, 150));
                g.fillRect(MARGEM, MARGEM + lado / 2 - 30, lado, 60);
                g.setColor(Color.WHITE);
                g.setFont(new Font("SansSerif", Font.BOLD, 28));
                escreverCentralizado(g, "PAUSADO", MARGEM, MARGEM + lado / 2 - 30, lado, 60);
            }
        }
    }

    public boolean isDebug() {
        return debug;
    }

    public void setDebug(boolean debug) {
        this.debug = debug;
        repaint();
    }

    /** Cada tipo de inimigo tem uma cor e uma letra (C, R ou S). */
    private void desenharInimigo(Graphics g, Inimigo inimigo) {
        String tipo = inimigo.getTipo();
        Color cor;
        if (tipo.equals("COMUM")) {
            cor = COR_COMUM;
        } else if (tipo.equals("RASTREADOR")) {
            cor = COR_RASTREADOR;
        } else {
            cor = COR_SABOTADOR;
        }
        desenharPersonagem(g, inimigo.getLinha(), inimigo.getColuna(), cor, tipo.substring(0, 1));
    }

    /** Personagens são círculos coloridos com uma letra no meio. */
    private void desenharPersonagem(Graphics g, int linha, int coluna, Color cor, String letra) {
        int t = TAMANHO_CELULA;
        g.setColor(cor);
        g.fillOval(x(coluna) + 4, y(linha) + 4, t - 8, t - 8);
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 14));
        escreverCentralizado(g, letra, x(coluna), y(linha), t, t);
    }

    /** Coordenada x (em pixels) da coluna c. */
    private int x(int coluna) {
        return MARGEM + coluna * TAMANHO_CELULA;
    }

    /** Coordenada y (em pixels) da linha l. */
    private int y(int linha) {
        return MARGEM + linha * TAMANHO_CELULA;
    }

    /** Números das linhas (à esquerda) e das colunas (em cima), usados na Dica. */
    private void desenharNumeros(Graphics g, int tamanho) {
        g.setColor(Color.DARK_GRAY);
        g.setFont(new Font("SansSerif", Font.PLAIN, 11));
        for (int i = 0; i < tamanho; i++) {
            escreverCentralizado(g, String.valueOf(i), x(i), 0, TAMANHO_CELULA, MARGEM);
            escreverCentralizado(g, String.valueOf(i), 0, y(i), MARGEM, TAMANHO_CELULA);
        }
    }

    private void desenharCelula(Graphics g, Celula celula, int x, int y) {
        int t = TAMANHO_CELULA;
        // Chão
        g.setColor(COR_CHAO);
        g.fillRect(x, y, t, t);

        if (celula.temParede()) {
            g.setColor(COR_PAREDE);
            g.fillRect(x, y, t, t);
            g.setColor(Color.GRAY);
            g.drawRect(x + 2, y + 2, t - 5, t - 5);
        } else if (celula.temCaixote()) {
            desenharCaixote(g, x, y);
            if (debug) {
                // DEBUG: mostra o que está escondido embaixo do caixote
                if (celula.isPorta()) {
                    desenharMarcaDebug(g, "S", COR_PORTA, x, y);
                } else if (celula.getPowerUp() != null) {
                    char simbolo = celula.getPowerUp().getSimbolo();
                    Color cor = (simbolo == 'R') ? COR_POWERUP_RAIO : COR_POWERUP_BOMBA;
                    desenharMarcaDebug(g, String.valueOf(simbolo), cor, x, y);
                }
            }
        } else {
            // Sem caixote em cima: a porta e o power-up ficam visíveis
            if (celula.isPorta()) {
                desenharPorta(g, x, y);
            }
            if (celula.getPowerUp() != null) {
                desenharPowerUp(g, celula.getPowerUp().getSimbolo(), x, y);
            }
        }

        if (celula.temFogo()) {
            // Fogo da explosão: quadrado laranja com o meio amarelo
            g.setColor(Color.ORANGE);
            g.fillRect(x + 2, y + 2, t - 4, t - 4);
            g.setColor(Color.YELLOW);
            g.fillRect(x + 9, y + 9, t - 18, t - 18);
        }

        Bomba bomba = celula.getBomba();
        if (bomba != null && bomba.isArmadilha()) {
            desenharCaixote(g, x, y); // armadilha camuflada: igual a um caixote
            if (debug) {
                desenharMarcaDebug(g, "!", Color.BLACK, x, y);
            }
        } else if (bomba != null) {
            // Bomba: círculo preto com os segundos que faltam para explodir
            g.setColor(Color.BLACK);
            g.fillOval(x + 5, y + 5, t - 10, t - 10);
            g.setColor(Color.WHITE);
            g.setFont(new Font("SansSerif", Font.BOLD, 13));
            escreverCentralizado(g, String.valueOf(bomba.getSegundosRestantes()), x, y, t, t);
        }
    }

    /** Caixote: quadrado marrom com um "X" de tábuas. */
    private void desenharCaixote(Graphics g, int x, int y) {
        int t = TAMANHO_CELULA;
        g.setColor(COR_CAIXOTE);
        g.fillRect(x + 1, y + 1, t - 2, t - 2);
        g.setColor(COR_CAIXOTE.darker());
        g.drawRect(x + 3, y + 3, t - 7, t - 7);
        g.drawLine(x + 3, y + 3, x + t - 4, y + t - 4);
        g.drawLine(x + t - 4, y + 3, x + 3, y + t - 4);
    }

    /** Marca do DEBUG: quadradinho colorido com uma letra, no meio do caixote. */
    private void desenharMarcaDebug(Graphics g, String letra, Color cor, int x, int y) {
        int t = TAMANHO_CELULA;
        g.setColor(cor);
        g.fillRect(x + 10, y + 10, t - 20, t - 20);
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 12));
        escreverCentralizado(g, letra, x, y, t, t);
    }

    /** Porta de saída: retângulo roxo com a letra S. */
    private void desenharPorta(Graphics g, int x, int y) {
        int t = TAMANHO_CELULA;
        g.setColor(COR_PORTA);
        g.fillRect(x + 6, y + 3, t - 12, t - 6);
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 16));
        escreverCentralizado(g, "S", x, y, t, t);
    }

    /** Power-up: quadrado arredondado com a letra R (raio) ou B (bomba). */
    private void desenharPowerUp(Graphics g, char simbolo, int x, int y) {
        int t = TAMANHO_CELULA;
        if (simbolo == 'R') {
            g.setColor(COR_POWERUP_RAIO);
        } else {
            g.setColor(COR_POWERUP_BOMBA);
        }
        g.fillRoundRect(x + 7, y + 7, t - 14, t - 14, 8, 8);
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 14));
        escreverCentralizado(g, String.valueOf(simbolo), x, y, t, t);
    }

    /** Escreve um texto centralizado dentro do retângulo (x, y, largura, altura). */
    private void escreverCentralizado(Graphics g, String texto, int x, int y, int largura, int altura) {
        FontMetrics medidas = g.getFontMetrics();
        int tx = x + (largura - medidas.stringWidth(texto)) / 2;
        int ty = y + (altura - medidas.getHeight()) / 2 + medidas.getAscent();
        g.drawString(texto, tx, ty);
    }
}
