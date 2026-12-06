package br.ufpel.poo.bomberman.gui;

import br.ufpel.poo.bomberman.excecoes.ArquivoInvalidoException;
import br.ufpel.poo.bomberman.modelo.Jogo;
import java.io.IOException;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

/**
 * Janela principal do jogo. Herda de JFrame (herança).
 * Ela troca o painel que está sendo mostrado (boas-vindas, novo jogo, partida)
 * e concentra as ações de navegação entre as telas.
 */
public class JanelaPrincipal extends JFrame {

    private TelaJogo telaJogo; // tela da partida atual (ou null)

    public JanelaPrincipal() {
        super("Bomberman - POO UFPel");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        mostrarBoasVindas();
    }

    /** Troca o conteúdo da janela pela tela recebida. */
    private void trocarTela(JPanel tela) {
        setContentPane(tela);
        pack();
        setLocationRelativeTo(null);
    }

    public void mostrarBoasVindas() {
        trocarTela(new TelaBoasVindas(this));
    }

    public void mostrarNovoJogo() {
        trocarTela(new TelaNovoJogo(this));
    }

    /** Cria uma partida nova com uma semente nova (mapa novo). */
    public void comecarJogo(String nome, String dificuldade) {
        criarJogo(nome, dificuldade, System.currentTimeMillis());
    }

    /**
     * Cria o jogo e abre a tela da partida. Se o arquivo do mapa não existir ou
     * estiver errado, mostra uma mensagem e o programa continua aberto.
     */
    private void criarJogo(String nome, String dificuldade, long semente) {
        try {
            Jogo jogo = new Jogo(nome, dificuldade, semente);
            abrirJogo(jogo);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Não foi possível ler o arquivo do mapa:\n" + e.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
            mostrarBoasVindas();
        } catch (ArquivoInvalidoException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Mapa inválido", JOptionPane.ERROR_MESSAGE);
            mostrarBoasVindas();
        }
    }

    /** Mostra a tela da partida e liga as threads (inimigos e atualização da tela). */
    private void abrirJogo(Jogo jogo) {
        telaJogo = new TelaJogo(this, jogo);
        trocarTela(telaJogo);
        jogo.iniciarThreads();
        telaJogo.iniciar();
    }

    /** Botão Sair da tela inicial. */
    public void sair() {
        System.exit(0);
    }
}
