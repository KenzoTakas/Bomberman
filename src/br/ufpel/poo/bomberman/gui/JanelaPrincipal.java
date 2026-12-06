package br.ufpel.poo.bomberman.gui;

import br.ufpel.poo.bomberman.excecoes.ArquivoInvalidoException;
import br.ufpel.poo.bomberman.modelo.Jogo;
import java.io.IOException;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

/**
 * Janela principal do jogo. Herda de JFrame (herança).
 * Ela troca o painel que está sendo mostrado (boas-vindas, novo jogo, jogo).
 */
public class JanelaPrincipal extends JFrame {

    private TelaJogo telaJogo; // tela da partida atual (ou null)

    public JanelaPrincipal() {
        super("Bomberman - POO UFPel");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        // Provisório: abre direto uma partida de teste
        comecarJogo("Teste", "medio");
    }

    /** Troca o conteúdo da janela pela tela recebida. */
    private void trocarTela(JPanel tela) {
        setContentPane(tela);
        pack();
        setLocationRelativeTo(null);
    }

    /** Cria uma partida nova com uma semente nova (mapa novo). */
    public void comecarJogo(String nome, String dificuldade) {
        try {
            Jogo jogo = new Jogo(nome, dificuldade, System.currentTimeMillis());
            abrirJogo(jogo);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Não foi possível ler o arquivo do mapa:\n" + e.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        } catch (ArquivoInvalidoException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Mapa inválido", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Mostra a tela da partida e liga as threads (inimigos e atualização da tela). */
    private void abrirJogo(Jogo jogo) {
        telaJogo = new TelaJogo(this, jogo);
        trocarTela(telaJogo);
        jogo.iniciarThreads();
        telaJogo.iniciar();
    }
}
