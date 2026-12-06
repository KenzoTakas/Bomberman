package br.ufpel.poo.bomberman;

import br.ufpel.poo.bomberman.gui.JanelaPrincipal;
import javax.swing.SwingUtilities;

/**
 * Classe principal do programa: só abre a janela do jogo.
 * A janela é criada dentro do SwingUtilities.invokeLater, que é o jeito
 * recomendado de iniciar uma interface Swing (ela roda na thread da interface).
 */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new JanelaPrincipal().setVisible(true));
    }
}
