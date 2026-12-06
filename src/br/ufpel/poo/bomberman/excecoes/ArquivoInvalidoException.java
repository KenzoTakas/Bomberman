package br.ufpel.poo.bomberman.excecoes;

/**
 * Exceção personalizada lançada quando um arquivo do jogo (mapa ou save)
 * existe, mas está com o conteúdo errado (corrompido ou mal formado).
 * Herda de Exception, então quem chama é obrigado a tratar com try/catch.
 */
public class ArquivoInvalidoException extends Exception {

    public ArquivoInvalidoException(String mensagem) {
        super(mensagem);
    }
}
