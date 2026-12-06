package br.ufpel.poo.bomberman.gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Tela de boas-vindas, com os botões Jogar, Ranking e Sair. Herda de JPanel.
 * Cada botão só chama um método da JanelaPrincipal, que faz o trabalho.
 */
public class TelaBoasVindas extends JPanel {

    public TelaBoasVindas(JanelaPrincipal janela, boolean temJogoParaSalvar) {
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(500, 400));

        // Título
        JPanel topo = new JPanel(new GridLayout(0, 1));
        topo.setBorder(BorderFactory.createEmptyBorder(40, 10, 10, 10));
        JLabel titulo = new JLabel("BOMBERMAN", SwingConstants.CENTER);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 40));
        topo.add(titulo);
        topo.add(new JLabel("Bem-vindo! Escolha uma opção:", SwingConstants.CENTER));
        add(topo, BorderLayout.NORTH);

        // Botões
        JPanel botoes = new JPanel(new GridLayout(0, 1, 10, 10));
        botoes.setBorder(BorderFactory.createEmptyBorder(20, 130, 50, 130));
        JButton botaoJogar = new JButton("Jogar");
        JButton botaoRanking = new JButton("Ranking");
        JButton botaoSair = new JButton("Sair");
        botaoJogar.addActionListener(e -> janela.mostrarNovoJogo());
        botaoRanking.addActionListener(e -> janela.mostrarRanking());
        botaoSair.addActionListener(e -> janela.sair());
        botoes.add(botaoJogar);
        botoes.add(botaoRanking);
        botoes.add(botaoSair);
        add(botoes, BorderLayout.CENTER);

        if (temJogoParaSalvar) {
            JLabel aviso = new JLabel("Há uma partida em andamento: use Sair para salvá-la.", SwingConstants.CENTER);
            aviso.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
            add(aviso, BorderLayout.SOUTH);
        }
    }
}
