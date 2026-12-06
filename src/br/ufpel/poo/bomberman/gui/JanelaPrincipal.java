package br.ufpel.poo.bomberman.gui;

import br.ufpel.poo.bomberman.arquivos.ArquivoSave;
import br.ufpel.poo.bomberman.arquivos.Ranking;
import br.ufpel.poo.bomberman.arquivos.RegistroRanking;
import br.ufpel.poo.bomberman.excecoes.ArquivoInvalidoException;
import br.ufpel.poo.bomberman.modelo.Jogo;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

/**
 * Janela principal do jogo. Herda de JFrame (herança).
 * Ela troca o painel que está sendo mostrado (boas-vindas, novo jogo, partida)
 * e concentra as ações de navegação entre as telas.
 */
public class JanelaPrincipal extends JFrame {

    private TelaJogo telaJogo;       // tela da partida atual (ou null)
    private Jogo jogoEmAndamento;    // partida deixada com "Novo Jogo": pode ser salva no Sair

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
        trocarTela(new TelaBoasVindas(this, jogoEmAndamento != null));
    }

    public void mostrarNovoJogo() {
        trocarTela(new TelaNovoJogo(this));
    }

    /** Mostra os 10 melhores jogadores, do maior para o menor número de pontos. */
    public void mostrarRanking() {
        try {
            ArrayList<RegistroRanking> lista = Ranking.ler();
            String texto;
            if (lista.isEmpty()) {
                texto = "Ninguém jogou ainda.";
            } else {
                texto = "";
                for (int i = 0; i < lista.size(); i++) {
                    RegistroRanking registro = lista.get(i);
                    texto += (i + 1) + "º  " + registro.getNome() + "  -  " + registro.getPontos() + " pontos\n";
                }
            }
            JOptionPane.showMessageDialog(this, texto, "Ranking - Top 10", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Não foi possível ler o ranking:\n" + e.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * "Novo Jogo": volta para a tela inicial. Se a partida não terminou, ela
     * fica guardada para poder ser salva no botão Sair da tela inicial.
     */
    public void voltarParaInicio(Jogo jogoInterrompido) {
        jogoEmAndamento = jogoInterrompido;
        mostrarBoasVindas();
    }

    /** Botão "Carregar jogo salvo": lê o save.txt e continua a partida. */
    public void carregarJogoSalvo() {
        try {
            Jogo jogo = ArquivoSave.carregar();
            abrirJogo(jogo);
        } catch (FileNotFoundException e) {
            JOptionPane.showMessageDialog(this, "Nenhum jogo salvo foi encontrado (save.txt).",
                    "Carregar jogo", JOptionPane.WARNING_MESSAGE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Não foi possível ler o jogo salvo:\n" + e.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        } catch (ArquivoInvalidoException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Jogo salvo inválido", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Cria uma partida nova com uma semente nova (mapa novo). */
    public void comecarJogo(String nome, String dificuldade) {
        criarJogo(nome, dificuldade, System.currentTimeMillis());
    }

    /**
     * "Reiniciar Jogo": cria a partida de novo com a mesma dificuldade e a
     * mesma semente, então o mapa e as posições iniciais são os mesmos.
     */
    public void reiniciarJogo(Jogo jogoAnterior) {
        criarJogo(jogoAnterior.getJogador().getNome(), jogoAnterior.getDificuldade(), jogoAnterior.getSemente());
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
        jogoEmAndamento = null; // começou outra partida: a anterior é descartada
        telaJogo = new TelaJogo(this, jogo);
        trocarTela(telaJogo);
        jogo.iniciarThreads();
        telaJogo.iniciar();
    }

    /**
     * Botão Sair da tela inicial: oferece salvar a partida em andamento ou
     * encerrar sem salvar. Se der erro ao salvar, avisa e não fecha.
     */
    public void sair() {
        String[] opcoes = {"Salvar e sair", "Sair sem salvar", "Cancelar"};
        int escolha = JOptionPane.showOptionDialog(this, "Deseja salvar o jogo antes de sair?", "Sair",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, opcoes, opcoes[0]);
        if (escolha == 0) {
            if (jogoEmAndamento == null) {
                JOptionPane.showMessageDialog(this, "Não há jogo em andamento para salvar.\n"
                        + "Durante uma partida, use Sair > Novo Jogo e depois Sair aqui.");
                return;
            }
            try {
                ArquivoSave.salvar(jogoEmAndamento);
                JOptionPane.showMessageDialog(this, "Jogo salvo em save.txt. Até a próxima!");
                System.exit(0);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "Não foi possível salvar o jogo:\n" + e.getMessage(),
                        "Erro", JOptionPane.ERROR_MESSAGE);
            }
        } else if (escolha == 1) {
            System.exit(0);
        }
    }
}
