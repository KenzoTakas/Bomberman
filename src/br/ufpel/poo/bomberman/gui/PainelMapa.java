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
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JPanel;

/**
 * Painel que desenha o labirinto. Herda de JPanel e sobrescreve
 * paintComponent (polimorfismo). Tudo é desenhado com formas e letras.
 */
public class PainelMapa extends JPanel {

    public static final int TAMANHO_CELULA = 36;  // tamanho de cada quadradinho, em pixels
    public static final int MARGEM = 24;          // espaço para os números das linhas e colunas

    // Cores usadas no desenho
    private static final Color COR_CHAO_1 = new Color(96, 158, 88);   // o chão alterna duas cores
    private static final Color COR_CHAO_2 = new Color(90, 150, 82);   // (efeito de tabuleiro)
    private static final Color COR_PAREDE = new Color(72, 78, 90);
    private static final Color COR_PAREDE_TOPO = new Color(102, 110, 124);
    private static final Color COR_CAIXOTE = new Color(196, 138, 76);
    private static final Color COR_CAIXOTE_LINHA = new Color(150, 100, 52);
    private static final Color COR_JOGADOR = new Color(52, 120, 246);
    private static final Color COR_COMUM = new Color(220, 60, 60);
    private static final Color COR_RASTREADOR = new Color(245, 140, 30);
    private static final Color COR_SABOTADOR = new Color(150, 70, 200);
    private static final Color COR_PORTA = new Color(60, 40, 100);
    private static final Color COR_POWERUP_RAIO = new Color(230, 70, 70);
    private static final Color COR_POWERUP_BOMBA = new Color(40, 120, 220);
    private static final Color COR_FOGO = new Color(255, 140, 0);
    private static final Color COR_FOGO_MEIO = new Color(255, 230, 90);

    private Jogo jogo;
    private boolean debug = false; // DEBUG: mostra o que está embaixo dos caixotes

    public PainelMapa(Jogo jogo) {
        this.jogo = jogo;
        int lado = MARGEM + jogo.getTabuleiro().getTamanho() * TAMANHO_CELULA + 8;
        setPreferredSize(new Dimension(lado, lado));
        setBackground(Estilo.FUNDO);
        setFocusable(true); // o painel recebe as teclas do jogador
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        // Deixa as letras mais suaves (antisserrilhado só no texto: nas formas
        // ele deixava o desenho lento demais em algumas telas e travava o teclado)
        ((Graphics2D) g).setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // synchronized: enquanto desenha, as threads dos inimigos e das bombas
        // não podem mexer no tabuleiro (evita desenhar um estado "pela metade")
        synchronized (jogo) {
            Tabuleiro tabuleiro = jogo.getTabuleiro();
            int lado = tabuleiro.getTamanho() * TAMANHO_CELULA;
            desenharNumeros(g, tabuleiro.getTamanho());
            for (int l = 0; l < tabuleiro.getTamanho(); l++) {
                for (int c = 0; c < tabuleiro.getTamanho(); c++) {
                    desenharCelula(g, tabuleiro.getCelula(l, c), l, c);
                }
            }
            for (Inimigo inimigo : jogo.getInimigos()) {
                desenharInimigo(g, inimigo);
            }

            Jogador jogador = jogo.getJogador();
            desenharPersonagem(g, jogador.getLinha(), jogador.getColuna(), COR_JOGADOR, "J");

            if (jogo.isPausado()) {
                desenharAviso(g, "PAUSADO", new Color(0, 0, 0, 140), lado);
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

    /** Cobre o mapa inteiro com uma cor transparente e escreve um texto grande no meio. */
    private void desenharAviso(Graphics g, String texto, Color cor, int lado) {
        g.setColor(cor);
        g.fillRect(MARGEM, MARGEM, lado, lado);
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 36));
        escreverCentralizado(g, texto, MARGEM, MARGEM, lado, lado);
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

    /** Personagens são círculos coloridos, com contorno escuro e uma letra no meio. */
    private void desenharPersonagem(Graphics g, int linha, int coluna, Color cor, String letra) {
        int t = TAMANHO_CELULA;
        int x = x(coluna);
        int y = y(linha);
        g.setColor(cor);
        g.fillOval(x + 5, y + 5, t - 10, t - 10);
        g.setColor(cor.darker());
        g.drawOval(x + 5, y + 5, t - 10, t - 10);
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 13));
        escreverCentralizado(g, letra, x, y, t, t);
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
        g.setColor(Estilo.TEXTO_SECUNDARIO);
        g.setFont(new Font("SansSerif", Font.PLAIN, 10));
        for (int i = 0; i < tamanho; i++) {
            escreverCentralizado(g, String.valueOf(i), x(i), 0, TAMANHO_CELULA, MARGEM);
            escreverCentralizado(g, String.valueOf(i), 0, y(i), MARGEM, TAMANHO_CELULA);
        }
    }

    private void desenharCelula(Graphics g, Celula celula, int linha, int coluna) {
        int t = TAMANHO_CELULA;
        int x = x(coluna);
        int y = y(linha);

        // Chão: alterna duas cores parecidas, como um tabuleiro de xadrez
        g.setColor((linha + coluna) % 2 == 0 ? COR_CHAO_1 : COR_CHAO_2);
        g.fillRect(x, y, t, t);

        if (celula.temParede()) {
            // Parede: bloco cinza com uma faixa mais clara em cima (dá ideia de relevo)
            g.setColor(COR_PAREDE);
            g.fillRect(x, y, t, t);
            g.setColor(COR_PAREDE_TOPO);
            g.fillRect(x, y, t, 5);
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
            // Fogo da explosão: quadrado laranja arredondado com o meio amarelo
            g.setColor(COR_FOGO);
            g.fillRoundRect(x + 2, y + 2, t - 4, t - 4, 12, 12);
            g.setColor(COR_FOGO_MEIO);
            g.fillRoundRect(x + 9, y + 9, t - 18, t - 18, 8, 8);
        }

        Bomba bomba = celula.getBomba();
        if (bomba != null && bomba.isArmadilha()) {
            desenharCaixote(g, x, y); // armadilha camuflada: igual a um caixote
            if (debug) {
                desenharMarcaDebug(g, "!", Color.BLACK, x, y);
            }
        } else if (bomba != null) {
            // Bomba: círculo preto com um pavio e os segundos que faltam para explodir
            g.setColor(new Color(30, 30, 35));
            g.fillOval(x + 7, y + 8, t - 14, t - 14);
            g.setColor(COR_FOGO);
            g.drawLine(x + t / 2 + 4, y + 9, x + t / 2 + 8, y + 4);
            g.setColor(Color.WHITE);
            g.setFont(new Font("SansSerif", Font.BOLD, 12));
            escreverCentralizado(g, String.valueOf(bomba.getSegundosRestantes()), x, y + 1, t, t);
        }
    }

    /** Caixote: quadrado de madeira com duas tábuas na horizontal. */
    private void desenharCaixote(Graphics g, int x, int y) {
        int t = TAMANHO_CELULA;
        g.setColor(COR_CAIXOTE);
        g.fillRect(x + 2, y + 2, t - 4, t - 4);
        g.setColor(COR_CAIXOTE_LINHA);
        g.drawRect(x + 2, y + 2, t - 5, t - 5);
        g.drawLine(x + 2, y + t / 3, x + t - 3, y + t / 3);
        g.drawLine(x + 2, y + 2 * t / 3, x + t - 3, y + 2 * t / 3);
    }

    /** Marca do DEBUG: quadradinho colorido com uma letra, no meio do caixote. */
    private void desenharMarcaDebug(Graphics g, String letra, Color cor, int x, int y) {
        int t = TAMANHO_CELULA;
        g.setColor(cor);
        g.fillRoundRect(x + 10, y + 10, t - 20, t - 20, 6, 6);
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 11));
        escreverCentralizado(g, letra, x, y, t, t);
    }

    /** Porta de saída: retângulo arredondado escuro com a letra S. */
    private void desenharPorta(Graphics g, int x, int y) {
        int t = TAMANHO_CELULA;
        g.setColor(COR_PORTA);
        g.fillRoundRect(x + 7, y + 4, t - 14, t - 8, 10, 10);
        g.setColor(Estilo.DESTAQUE);
        g.setFont(new Font("SansSerif", Font.BOLD, 15));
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
        g.fillRoundRect(x + 8, y + 8, t - 16, t - 16, 8, 8);
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 13));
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
