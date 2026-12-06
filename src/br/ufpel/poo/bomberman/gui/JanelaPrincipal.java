package br.ufpel.poo.bomberman.gui;

import java.awt.Dimension;
import javax.swing.JFrame;

/**
 * Janela principal do jogo. Herda de JFrame (herança).
 * Por enquanto é só uma janela vazia; as telas serão colocadas dentro dela.
 */
public class JanelaPrincipal extends JFrame {

    public JanelaPrincipal() {
        super("Bomberman - POO UFPel");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        getContentPane().setPreferredSize(new Dimension(500, 400));
        pack();
        setLocationRelativeTo(null);
    }
}
