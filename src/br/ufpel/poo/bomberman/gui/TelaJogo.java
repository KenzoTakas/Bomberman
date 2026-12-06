package br.ufpel.poo.bomberman.gui;

import br.ufpel.poo.bomberman.modelo.Jogo;
import java.awt.BorderLayout;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/**
 * Tela onde a partida acontece: mostra o mapa.
 * Implementa Runnable: tem uma thread própria que redesenha a tela
 * várias vezes por segundo (o mesmo esquema da corrida de cavalos vista em aula).
 */
public class TelaJogo extends JPanel implements Runnable {

    private JanelaPrincipal janela;
    private Jogo jogo;
    private PainelMapa painelMapa;
    private volatile boolean ativo; // quando fica false, a thread de atualização termina

    public TelaJogo(JanelaPrincipal janela, Jogo jogo) {
        this.janela = janela;
        this.jogo = jogo;
        setLayout(new BorderLayout());
        painelMapa = new PainelMapa(jogo);
        add(painelMapa, BorderLayout.CENTER);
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

    private void atualizarTela() {
        painelMapa.repaint();
    }
}
