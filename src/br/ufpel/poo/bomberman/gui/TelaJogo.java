package br.ufpel.poo.bomberman.gui;

import br.ufpel.poo.bomberman.excecoes.LimiteDeBombasAtingidoException;
import br.ufpel.poo.bomberman.excecoes.MovimentoInvalidoException;
import br.ufpel.poo.bomberman.modelo.Jogo;
import java.awt.BorderLayout;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/**
 * Tela onde a partida acontece: mostra o mapa e recebe as teclas.
 * Implementa Runnable: tem uma thread própria que redesenha a tela
 * várias vezes por segundo (o mesmo esquema da corrida de cavalos vista em aula).
 */
public class TelaJogo extends JPanel implements Runnable {

    private JanelaPrincipal janela;
    private Jogo jogo;
    private PainelMapa painelMapa;
    private JLabel labelMensagem;
    private volatile boolean ativo; // quando fica false, a thread de atualização termina

    public TelaJogo(JanelaPrincipal janela, Jogo jogo) {
        this.janela = janela;
        this.jogo = jogo;
        setLayout(new BorderLayout());

        painelMapa = new PainelMapa(jogo);
        add(painelMapa, BorderLayout.CENTER);

        labelMensagem = new JLabel(" ");
        labelMensagem.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        add(labelMensagem, BorderLayout.SOUTH);

        // Teclado: classe anônima que herda de KeyAdapter e sobrescreve keyPressed
        painelMapa.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                tratarTecla(e.getKeyCode());
            }
        });
    }

    /**
     * Setas ou WASD movem o jogador e a barra de espaço planta uma bomba.
     * As exceções do jogo são tratadas aqui: a mensagem aparece embaixo do mapa.
     */
    private void tratarTecla(int codigo) {
        try {
            if (codigo == KeyEvent.VK_UP || codigo == KeyEvent.VK_W) {
                jogo.moverJogador(-1, 0);
            } else if (codigo == KeyEvent.VK_DOWN || codigo == KeyEvent.VK_S) {
                jogo.moverJogador(1, 0);
            } else if (codigo == KeyEvent.VK_LEFT || codigo == KeyEvent.VK_A) {
                jogo.moverJogador(0, -1);
            } else if (codigo == KeyEvent.VK_RIGHT || codigo == KeyEvent.VK_D) {
                jogo.moverJogador(0, 1);
            } else if (codigo == KeyEvent.VK_SPACE) {
                jogo.plantarBomba();
            }
        } catch (MovimentoInvalidoException e) {
            jogo.setMensagem(e.getMessage());
        } catch (LimiteDeBombasAtingidoException e) {
            jogo.setMensagem(e.getMessage());
        }
        atualizarTela();
    }

    /** Começa a thread que atualiza a tela. */
    public void iniciar() {
        ativo = true;
        new Thread(this).start();
        painelMapa.requestFocusInWindow();
    }

    /** Para a thread de atualização (usando a flag, nunca stop()). */
    public void parar() {
        ativo = false;
    }

    @Override
    public void run() {
        while (ativo) {
            try {
                Thread.sleep(50); // cerca de 20 atualizações por segundo
            } catch (InterruptedException e) {
                return;
            }
            // Mudanças na tela devem ser feitas na thread da interface (invokeLater)
            SwingUtilities.invokeLater(() -> atualizarTela());
        }
    }

    /** Atualiza os textos e redesenha o mapa. */
    private void atualizarTela() {
        String mensagem = jogo.getMensagem();
        labelMensagem.setText(mensagem.isEmpty() ? " " : mensagem);
        painelMapa.repaint();
    }
}
